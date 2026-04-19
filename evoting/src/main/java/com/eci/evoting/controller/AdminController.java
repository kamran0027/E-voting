package com.eci.evoting.controller;

import com.eci.evoting.model.*;
import com.eci.evoting.repository.UserRepository;
import com.eci.evoting.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/admin")
@RequiredArgsConstructor
public class AdminController {

    private final VoterRegistrationService voterRegistrationService;
    private final ElectionService electionService;
    private final NominationService nominationService;
    private final VotingService votingService;
    private final ResultService resultService;
    private final UserRepository userRepository;

    // ─── Dashboard ───────────────────────────────────────────────
    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        model.addAttribute("adminName", principal.getName());
        model.addAttribute("pendingRegistrations", voterRegistrationService.countPending());
        model.addAttribute("approvedVoters", voterRegistrationService.countApproved());
        model.addAttribute("pendingNominations", nominationService.countPending());
        model.addAttribute("totalElections", electionService.getAllElections().size());
        model.addAttribute("recentElections", electionService.getAllElections().stream().limit(5).toList());
        return "admin/dashboard";
    }

    // ─── Voter Registrations ──────────────────────────────────────
    @GetMapping("/registrations")
    public String listRegistrations(@RequestParam(defaultValue = "ALL") String status, Model model) {
        List<VoterRegistration> list;
        if ("PENDING".equals(status)) list = voterRegistrationService.getPendingRegistrations();
        else list = voterRegistrationService.getAllRegistrations();
        model.addAttribute("registrations", list);
        model.addAttribute("selectedStatus", status);
        return "admin/registrations";
    }

    @GetMapping("/registrations/{id}")
    public String viewRegistration(@PathVariable Long id, Model model) {
        VoterRegistration reg = voterRegistrationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        model.addAttribute("registration", reg);
        return "admin/registration-detail";
    }

    @PostMapping("/registrations/{id}/approve")
    public String approveRegistration(@PathVariable Long id,
                                       @RequestParam(defaultValue = "") String notes,
                                       Principal principal,
                                       RedirectAttributes ra) {
        try {
            voterRegistrationService.approveRegistration(id, principal.getName(), notes);
            ra.addFlashAttribute("successMsg", "Voter registration approved and Voter ID issued via email.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    @PostMapping("/registrations/{id}/reject")
    public String rejectRegistration(@PathVariable Long id,
                                      @RequestParam String notes,
                                      Principal principal,
                                      RedirectAttributes ra) {
        try {
            voterRegistrationService.rejectRegistration(id, principal.getName(), notes);
            ra.addFlashAttribute("successMsg", "Voter registration rejected.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/registrations";
    }

    // ─── Elections ────────────────────────────────────────────────
    @GetMapping("/elections")
    public String listElections(Model model) {
        model.addAttribute("elections", electionService.getAllElections());
        return "admin/elections";
    }

    @GetMapping("/elections/new")
    public String newElectionForm(Model model) {
        model.addAttribute("election", new Election());
        return "admin/election-form";
    }

    @PostMapping("/elections/new")
    public String createElection(@ModelAttribute Election election, Principal principal, RedirectAttributes ra) {
        try {
            election.setCreatedBy(principal.getName());
            electionService.createElection(election);
            ra.addFlashAttribute("successMsg", "Election created successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/elections";
    }

    @GetMapping("/elections/{id}")
    public String viewElection(@PathVariable Long id, Model model) {
        Election election = electionService.findById(id)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        List<Constituency> constituencies = electionService.getConstituenciesByElection(id);
        model.addAttribute("election", election);
        model.addAttribute("constituencies", constituencies);
        model.addAttribute("newConstituency", new Constituency());
        model.addAttribute("tokenCount", votingService.countTokens(id));
        model.addAttribute("voteCount", votingService.countVotes(id));
        return "admin/election-detail";
    }

    @PostMapping("/elections/{id}/status")
    public String updateElectionStatus(@PathVariable Long id,
                                        @RequestParam String status,
                                        RedirectAttributes ra) {
        try {
            electionService.updateStatus(id, Election.ElectionStatus.valueOf(status));
            ra.addFlashAttribute("successMsg", "Election status updated to " + status);
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/elections/" + id;
    }

    @PostMapping("/elections/{id}/constituency")
    public String addConstituency(@PathVariable Long id,
                                   @ModelAttribute Constituency constituency,
                                   RedirectAttributes ra) {
        try {
            electionService.addConstituency(id, constituency);
            ra.addFlashAttribute("successMsg", "Constituency added successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/elections/" + id;
    }

    @PostMapping("/elections/{id}/issue-tokens")
    public String issueTokens(@PathVariable Long id, RedirectAttributes ra) {
        try {
            Election election = electionService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Election not found"));
            List<Constituency> constituencies = electionService.getConstituenciesByElection(id);
            int count = votingService.issueTokensForElection(election, constituencies);
            election.setTokensIssued(true);
            electionService.updateElection(election);
            ra.addFlashAttribute("successMsg", count + " voting tokens issued to eligible voters via email.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/elections/" + id;
    }

    // ─── Nominations ─────────────────────────────────────────────
    @GetMapping("/nominations")
    public String listNominations(@RequestParam(defaultValue = "ALL") String status, Model model) {
        List<Nomination> list;
        if ("PENDING".equals(status)) list = nominationService.getPendingNominations();
        else list = nominationService.getAllNominations();
        model.addAttribute("nominations", list);
        model.addAttribute("selectedStatus", status);
        return "admin/nominations";
    }

    @GetMapping("/nominations/{id}")
    public String viewNomination(@PathVariable Long id, Model model) {
        Nomination nom = nominationService.findById(id)
                .orElseThrow(() -> new RuntimeException("Not found"));
        model.addAttribute("nomination", nom);
        return "admin/nomination-detail";
    }

    @PostMapping("/nominations/{id}/approve")
    public String approveNomination(@PathVariable Long id,
                                     @RequestParam(defaultValue = "") String notes,
                                     Principal principal,
                                     RedirectAttributes ra) {
        try {
            nominationService.approveNomination(id, principal.getName(), notes);
            ra.addFlashAttribute("successMsg", "Nomination approved and email sent to candidate.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/nominations";
    }

    @PostMapping("/nominations/{id}/reject")
    public String rejectNomination(@PathVariable Long id,
                                    @RequestParam String notes,
                                    Principal principal,
                                    RedirectAttributes ra) {
        try {
            nominationService.rejectNomination(id, principal.getName(), notes);
            ra.addFlashAttribute("successMsg", "Nomination rejected.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/nominations";
    }

    // ─── Results ─────────────────────────────────────────────────
    @GetMapping("/results")
    public String electionResultsList(Model model) {
        model.addAttribute("elections", electionService.getAllElections());
        return "admin/results-list";
    }

    @GetMapping("/results/{electionId}")
    public String viewResults(@PathVariable Long electionId, Model model) {
        Election election = electionService.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        model.addAttribute("election", election);
        model.addAttribute("summary", resultService.getOverallSummary(electionId));
        model.addAttribute("partyResults", resultService.getPartyWiseResults(electionId));
        model.addAttribute("constituencyResults", resultService.getDetailedConstituencyResults(electionId));
        return "admin/results";
    }

    @PostMapping("/results/{electionId}/declare")
    public String declareResults(@PathVariable Long electionId, RedirectAttributes ra) {
        try {
            Election election = electionService.findById(electionId)
                    .orElseThrow(() -> new RuntimeException("Election not found"));
            election.setResultsDeclared(true);
            election.setStatus(Election.ElectionStatus.COMPLETED);
            electionService.updateElection(election);
            ra.addFlashAttribute("successMsg", "Results declared successfully!");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/admin/results/" + electionId;
    }
}
