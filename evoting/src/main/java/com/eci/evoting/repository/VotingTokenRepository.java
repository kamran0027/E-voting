package com.eci.evoting.repository;

import com.eci.evoting.model.VotingToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface VotingTokenRepository extends JpaRepository<VotingToken, Long> {
    Optional<VotingToken> findByTokenNumber(String tokenNumber);
    Optional<VotingToken> findByVoterIdAndElectionId(Long voterId, Long electionId);
    boolean existsByVoterIdAndElectionId(Long voterId, Long electionId);
    long countByElectionId(Long electionId);
    long countByElectionIdAndUsed(Long electionId, boolean used);
}
