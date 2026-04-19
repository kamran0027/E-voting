package com.eci.evoting.controller;

import com.eci.evoting.model.*;
import com.eci.evoting.service.*;
import com.eci.evoting.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/voter")
@RequiredArgsConstructor
public class VoterController {

    private final ElectionService electionService;
    private final VoterRegistrationService registrationService;
    private final NominationService nominationService;
    private final VotingService votingService;
    private final ResultService resultService;
    private final UserRepository userRepository;

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User voter = userRepository.findByUserId(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("voter", voter);

        // Voter profile from registration
        registrationService.findByUser(voter).ifPresent(reg -> {
            model.addAttribute("voterProfile", reg);
        });

        // Active elections
        List<Election> activeElections = electionService.getElectionsByStatus(Election.ElectionStatus.ACTIVE);
        model.addAttribute("activeElections", activeElections);

        // Upcoming elections
        List<Election> upcomingElections = electionService.getElectionsByStatus(Election.ElectionStatus.UPCOMING);
        model.addAttribute("upcomingElections", upcomingElections);

        return "voter/dashboard";
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        User voter = userRepository.findByUserId(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
        model.addAttribute("voter", voter);
        registrationService.findByUser(voter).ifPresent(reg -> model.addAttribute("voterProfile", reg));
        return "voter/profile";
    }

    @GetMapping("/elections/{electionId}")
    public String viewElection(@PathVariable Long electionId, Principal principal, Model model) {
        User voter = userRepository.findByUserId(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Election election = electionService.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));

        VoterRegistration voterReg = registrationService.findByUser(voter)
                .orElse(null);

        model.addAttribute("election", election);
        model.addAttribute("voterProfile", voterReg);

        if (voterReg != null && voterReg.getConstituency() != null) {
            Long constituencyId = voterReg.getConstituency().getId();
            List<Nomination> candidates = nominationService.getApprovedCandidates(electionId, constituencyId);
            model.addAttribute("candidates", candidates);
            model.addAttribute("constituency", voterReg.getConstituency());
            model.addAttribute("hasVoted", votingService.hasVoted(voter.getId(), electionId));
        }

        return "voter/election-view1";
    }

    @GetMapping("/vote")
    public String votePage(@RequestParam Long electionId,
                       @RequestParam Long nominationId,
                       Model model){
        model.addAttribute("electionId", electionId);
        model.addAttribute("nominationId", nominationId);

        return "voter/vote-confirm";
    }

    @PostMapping("/vote")
    public String castVote(@RequestParam Long electionId,
                            @RequestParam Long nominationId,
                            @RequestParam String tokenNumber,
                            @RequestParam String tokenPassword,
                            Principal principal,
                            RedirectAttributes ra) {
        try {
            User voter = userRepository.findByUserId(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));
            votingService.castVote(voter, electionId, nominationId, tokenNumber, tokenPassword);
            ra.addFlashAttribute("successMsg", "✅ Your vote has been cast successfully! A confirmation email has been sent to you.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/voter/elections/" + electionId;
        }
        return "redirect:/voter/vote-success";
    }

    @GetMapping("/vote-success")
    public String voteSuccess() {
        return "voter/vote-success";
    }

    @GetMapping("/results")
    public String publicResults(Model model) {
        List<Election> completedElections = electionService.getElectionsByStatus(Election.ElectionStatus.COMPLETED);
        model.addAttribute("elections", completedElections);
        return "voter/results-list";
    }

    @GetMapping("/results/{electionId}")
    public String viewResults(@PathVariable Long electionId, Model model) {
        Election election = electionService.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        if (!election.isResultsDeclared()) {
            model.addAttribute("errorMsg", "Results have not been declared yet.");
            return "voter/results-list";
        }
        model.addAttribute("election", election);
        model.addAttribute("summary", resultService.getOverallSummary(electionId));
        model.addAttribute("partyResults", resultService.getPartyWiseResults(electionId));
        model.addAttribute("constituencyResults", resultService.getDetailedConstituencyResults(electionId));
        return "voter/results";
    }
}
