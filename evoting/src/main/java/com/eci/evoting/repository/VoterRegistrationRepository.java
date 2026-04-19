package com.eci.evoting.repository;

import com.eci.evoting.model.VoterRegistration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoterRegistrationRepository extends JpaRepository<VoterRegistration, Long> {
    List<VoterRegistration> findByStatus(VoterRegistration.RegistrationStatus status);
    Optional<VoterRegistration> findByEmail(String email);
    Optional<VoterRegistration> findByAadhaarNumber(String aadhaarNumber);
    Optional<VoterRegistration> findByVoterId(String voterId);
    Optional<VoterRegistration> findByUser(com.eci.evoting.model.User user);
    boolean existsByEmail(String email);
    boolean existsByAadhaarNumber(String aadhaarNumber);
    List<VoterRegistration> findByConstituencyId(Long constituencyId);
    long countByStatus(VoterRegistration.RegistrationStatus status);
}
