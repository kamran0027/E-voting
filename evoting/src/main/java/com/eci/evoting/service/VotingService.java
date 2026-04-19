package com.eci.evoting.service;

import com.eci.evoting.model.*;
import com.eci.evoting.repository.*;
import com.eci.evoting.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class VotingService {

    private final VotingTokenRepository tokenRepository;
    private final VoteRepository voteRepository;
    private final VoterRegistrationRepository voterRegistrationRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public int issueTokensForElection(Election election, List<Constituency> constituencies) {
        if (election.isTokensIssued()) {
            throw new RuntimeException("Tokens already issued for this election.");
        }
        int count = 0;
        for (Constituency constituency : constituencies) {
            List<VoterRegistration> eligibleVoters =
                voterRegistrationRepository.findByConstituencyId(constituency.getId())
                    .stream()
                    .filter(r -> r.getStatus() == VoterRegistration.RegistrationStatus.APPROVED)
                    .toList();

            for (VoterRegistration vr : eligibleVoters) {
                if (vr.getUser() == null) continue;
                if (tokenRepository.existsByVoterIdAndElectionId(vr.getUser().getId(), election.getId())) continue;

                String tokenNum = IdGenerator.generateTokenNumber();
                String rawPassword = IdGenerator.generateTempPassword();

                VotingToken token = VotingToken.builder()
                        .tokenNumber(tokenNum)
                        .tokenPassword(passwordEncoder.encode(rawPassword))
                        .voter(vr.getUser())
                        .election(election)
                        .constituency(constituency)
                        .issued(true)
                        .issuedAt(LocalDateTime.now())
                        .build();
                tokenRepository.save(token);

                emailService.sendVotingToken(vr.getEmail(), vr.getFullName(),
                        election.getElectionName(), tokenNum, rawPassword);
                count++;
            }
        }
        log.info("Issued {} tokens for election: {}", count, election.getElectionName());
        return count;
    }

    @Transactional
    public Vote castVote(User voter, Long electionId, Long nominationId, String tokenNumber, String tokenPassword) {
        // Check not already voted
        if (voteRepository.existsByVoterIdAndElectionId(voter.getId(), electionId)) {
            throw new RuntimeException("You have already voted in this election.");
        }

        // Find and validate token
        VotingToken token = tokenRepository.findByTokenNumber(tokenNumber)
                .orElseThrow(() -> new RuntimeException("Invalid token number."));

        if (token.isUsed()) {
            throw new RuntimeException("This token has already been used.");
        }
        if (!token.getVoter().getId().equals(voter.getId())) {
            throw new RuntimeException("This token does not belong to you.");
        }
        if (!token.getElection().getId().equals(electionId)) {
            throw new RuntimeException("Token is not valid for this election.");
        }
        if (!passwordEncoder.matches(tokenPassword, token.getTokenPassword())) {
            throw new RuntimeException("Invalid token password.");
        }

        // Verify election is active
        Election election = token.getElection();
        if (!election.isActive()) {
            throw new RuntimeException("Election is not currently active.");
        }

        // Get voter's constituency
        VoterRegistration voterReg = voterRegistrationRepository.findByUser(voter)
                .orElseThrow(() -> new RuntimeException("Voter profile not found."));

        if (voterReg.getConstituency() == null ||
            !voterReg.getConstituency().getId().equals(token.getConstituency().getId())) {
            throw new RuntimeException("You are not registered in this constituency.");
        }

        // Mark token used
        token.setUsed(true);
        token.setUsedAt(LocalDateTime.now());
        tokenRepository.save(token);

        // Build vote
        String receiptHash = UUID.randomUUID().toString().replace("-", "").toUpperCase();

        // We need the Nomination — build a proxy with ID only for FK
        Nomination candidate = new Nomination();
        candidate.setId(nominationId);

        Vote vote = Vote.builder()
                .voter(voter)
                .candidate(candidate)
                .election(election)
                .constituency(voterReg.getConstituency())
                .token(token)
                .votedAt(LocalDateTime.now())
                .receiptHash(receiptHash)
                .build();
        Vote saved = voteRepository.save(vote);

        // Reload full candidate for email
        Vote fullVote = voteRepository.findById(saved.getId()).orElse(saved);
        String candidateName = fullVote.getCandidate() != null ? fullVote.getCandidate().getFullName() : "N/A";

        emailService.sendVoteCastConfirmation(voter.getEmail(), voter.getFullName(),
                election.getElectionName(), candidateName,
                voterReg.getConstituency().getName(), receiptHash);

        return saved;
    }

    public boolean hasVoted(Long voterId, Long electionId) {
        return voteRepository.existsByVoterIdAndElectionId(voterId, electionId);
    }

    public Optional<VotingToken> getTokenForVoter(Long voterId, Long electionId) {
        return tokenRepository.findByVoterIdAndElectionId(voterId, electionId);
    }

    public long countTokens(Long electionId) {
        return tokenRepository.countByElectionId(electionId);
    }

    public long countUsedTokens(Long electionId) {
        return tokenRepository.countByElectionIdAndUsed(electionId, true);
    }

    public long countVotes(Long electionId) {
        return voteRepository.countByElectionId(electionId);
    }
}
