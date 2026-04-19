package com.eci.evoting.service;

import com.eci.evoting.model.Election;
import com.eci.evoting.model.Nomination;
import com.eci.evoting.repository.NominationRepository;
import com.eci.evoting.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class NominationService {

    private final NominationRepository nominationRepository;
    private final EmailService emailService;

    public Nomination submitNomination(Nomination nomination) {
        if (nominationRepository.existsByEmailAndElectionId(nomination.getEmail(), nomination.getElection().getId())) {
            throw new RuntimeException("You have already submitted a nomination for this election.");
        }
        nomination.setStatus(Nomination.NominationStatus.PENDING);
        nomination.setSubmittedAt(LocalDateTime.now());
        return nominationRepository.save(nomination);
    }

    public List<Nomination> getPendingNominations() {
        return nominationRepository.findByStatus(Nomination.NominationStatus.PENDING);
    }

    public List<Nomination> getAllNominations() {
        return nominationRepository.findAll();
    }

    public Optional<Nomination> findById(Long id) {
        return nominationRepository.findById(id);
    }

    @Transactional
    public Nomination approveNomination(Long id, String reviewedBy, String notes) {
        Nomination nom = nominationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nomination not found"));

        if (nom.getStatus() != Nomination.NominationStatus.PENDING) {
            throw new RuntimeException("Nomination already processed.");
        }

        String serial = IdGenerator.generateNominationSerial(nom.getElection().getId(), nom.getConstituency().getId());

        nom.setStatus(Nomination.NominationStatus.APPROVED);
        nom.setSerialNumber(serial);
        nom.setReviewedBy(reviewedBy);
        nom.setReviewNotes(notes);
        nom.setReviewedAt(LocalDateTime.now());
        Nomination saved = nominationRepository.save(nom);

        emailService.sendNominationApproval(
                nom.getEmail(), nom.getFullName(),
                nom.getElection().getElectionName(),
                nom.getConstituency().getName(),
                serial
        );
        return saved;
    }

    @Transactional
    public Nomination rejectNomination(Long id, String reviewedBy, String notes) {
        Nomination nom = nominationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Nomination not found"));

        nom.setStatus(Nomination.NominationStatus.REJECTED);
        nom.setReviewedBy(reviewedBy);
        nom.setReviewNotes(notes);
        nom.setReviewedAt(LocalDateTime.now());
        Nomination saved = nominationRepository.save(nom);

        emailService.sendNominationRejection(nom.getEmail(), nom.getFullName(), notes);
        return saved;
    }

    public List<Nomination> getApprovedCandidates(Long electionId, Long constituencyId) {
        return nominationRepository.findApprovedCandidates(electionId, constituencyId);
    }

    public List<Nomination> getNominationsByElectionAndConstituency(Long electionId, Long constituencyId) {
        return nominationRepository.findByElectionIdAndConstituencyIdAndStatus(electionId, constituencyId, Nomination.NominationStatus.APPROVED);
    }

    public long countPending() {
        return nominationRepository.countByStatus(Nomination.NominationStatus.PENDING);
    }
}
