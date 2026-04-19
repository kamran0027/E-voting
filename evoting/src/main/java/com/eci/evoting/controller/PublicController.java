package com.eci.evoting.controller;

import com.eci.evoting.model.*;
import com.eci.evoting.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequiredArgsConstructor
public class PublicController {

    private final VoterRegistrationService voterRegistrationService;
    private final NominationService nominationService;
    private final ElectionService electionService;

    // ─── Voter Registration (public) ─────────────────────────────
    @GetMapping("/register")
    public String registrationForm(Model model) {
        model.addAttribute("registration", new VoterRegistration());
        model.addAttribute("constituencies", electionService.getAllConstituencies());
        return "auth/register";
    }

    @PostMapping("/register")
    public String submitRegistration(@ModelAttribute VoterRegistration registration,
                                      @RequestParam(required = false) Long constituencyId,
                                      RedirectAttributes ra) {
        try {
            if (constituencyId != null) {
                electionService.findConstituencyById(constituencyId).ifPresent(registration::setConstituency);
            }
            voterRegistrationService.submitRegistration(registration);
            ra.addFlashAttribute("successMsg",
                    "Registration submitted successfully! ECI will review and notify you via email.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/register";
        }
        return "redirect:/register?success=true";
    }

    // ─── Nomination Form (public) ─────────────────────────────────
    @GetMapping("/nominate")
    public String nominationForm(Model model) {
        model.addAttribute("nomination", new Nomination());
        List<Election> openElections = electionService.getElectionsByStatus(Election.ElectionStatus.NOMINATION_OPEN);
        model.addAttribute("elections", openElections);
        model.addAttribute("constituencies", electionService.getAllConstituencies());
        return "auth/nominate";
    }

    @PostMapping("/nominate")
    public String submitNomination(@ModelAttribute Nomination nomination,
                                    @RequestParam Long electionId,
                                    @RequestParam Long constituencyId,
                                    RedirectAttributes ra) {
        try {
            Election election = electionService.findById(electionId)
                    .orElseThrow(() -> new RuntimeException("Election not found"));
            Constituency constituency = electionService.findConstituencyById(constituencyId)
                    .orElseThrow(() -> new RuntimeException("Constituency not found"));

            if (!election.isNominationOpen()) {
                throw new RuntimeException("Nomination period is not open for this election.");
            }

            nomination.setElection(election);
            nomination.setConstituency(constituency);
            nominationService.submitNomination(nomination);
            ra.addFlashAttribute("successMsg",
                    "Nomination submitted successfully! ECI will review and notify you via email.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/nominate";
        }
        return "redirect:/nominate?success=true";
    }
}
