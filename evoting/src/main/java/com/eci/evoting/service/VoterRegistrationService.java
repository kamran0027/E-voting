package com.eci.evoting.service;

import com.eci.evoting.model.User;
import com.eci.evoting.model.VoterRegistration;
import com.eci.evoting.repository.UserRepository;
import com.eci.evoting.repository.VoterRegistrationRepository;
import com.eci.evoting.util.IdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class VoterRegistrationService {

    private final VoterRegistrationRepository registrationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;
    private final PasswordEncoder passwordEncoder;

    public VoterRegistration submitRegistration(VoterRegistration registration) {
        if (registrationRepository.existsByEmail(registration.getEmail())) {
            throw new RuntimeException("Email already registered.");
        }
        if (registrationRepository.existsByAadhaarNumber(registration.getAadhaarNumber())) {
            throw new RuntimeException("Aadhaar number already registered.");
        }
        registration.setStatus(VoterRegistration.RegistrationStatus.PENDING);
        registration.setSubmittedAt(LocalDateTime.now());
        return registrationRepository.save(registration);
    }

    public List<VoterRegistration> getPendingRegistrations() {
        return registrationRepository.findByStatus(VoterRegistration.RegistrationStatus.PENDING);
    }

    public List<VoterRegistration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public Optional<VoterRegistration> findById(Long id) {
        return registrationRepository.findById(id);
    }

    @Transactional
    public VoterRegistration approveRegistration(Long id, String reviewedBy, String notes) {
        VoterRegistration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        if (reg.getStatus() != VoterRegistration.RegistrationStatus.PENDING) {
            throw new RuntimeException("Registration already processed.");
        }

        // Generate voter ID
        String voterId = IdGenerator.generateVoterId();
        while (registrationRepository.findByVoterId(voterId).isPresent()) {
            voterId = IdGenerator.generateVoterId();
        }

        // Generate temp password
        String tempPassword = IdGenerator.generateTempPassword();

        // Create user account
        String userId = IdGenerator.generateUserId("VTR");
        User voter = User.builder()
                .userId(userId)
                .fullName(reg.getFullName())
                .email(reg.getEmail())
                .phone(reg.getPhone())
                .password(passwordEncoder.encode(tempPassword))
                .role(User.Role.VOTER)
                .status(User.AccountStatus.ACTIVE)
                .build();
        userRepository.save(voter);

        // Update registration
        reg.setStatus(VoterRegistration.RegistrationStatus.APPROVED);
        reg.setVoterId(voterId);
        reg.setUser(voter);
        reg.setReviewedBy(reviewedBy);
        reg.setReviewNotes(notes);
        reg.setReviewedAt(LocalDateTime.now());
        VoterRegistration saved = registrationRepository.save(reg);

        // Send approval email with voter ID and login creds
        emailService.sendVoterRegistrationApproval(reg.getEmail(), reg.getFullName(),
                voterId, reg.getConstituency() != null ? reg.getConstituency().getName() : "N/A");
        emailService.sendLoginCredentials(reg.getEmail(), reg.getFullName(), userId, tempPassword);

        log.info("Voter registration approved: {} -> VoterId: {}", reg.getFullName(), voterId);
        return saved;
    }

    @Transactional
    public VoterRegistration rejectRegistration(Long id, String reviewedBy, String notes) {
        VoterRegistration reg = registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registration not found"));

        if (reg.getStatus() != VoterRegistration.RegistrationStatus.PENDING) {
            throw new RuntimeException("Registration already processed.");
        }

        reg.setStatus(VoterRegistration.RegistrationStatus.REJECTED);
        reg.setReviewedBy(reviewedBy);
        reg.setReviewNotes(notes);
        reg.setReviewedAt(LocalDateTime.now());
        VoterRegistration saved = registrationRepository.save(reg);

        emailService.sendVoterRegistrationRejection(reg.getEmail(), reg.getFullName(), notes);
        log.info("Voter registration rejected: {}", reg.getFullName());
        return saved;
    }

    public Optional<VoterRegistration> findByUser(User user) {
        return registrationRepository.findByUser(user);
    }

    public long countPending() {
        return registrationRepository.countByStatus(VoterRegistration.RegistrationStatus.PENDING);
    }

    public long countApproved() {
        return registrationRepository.countByStatus(VoterRegistration.RegistrationStatus.APPROVED);
    }
}
