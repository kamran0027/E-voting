package com.eci.evoting.service;

import com.eci.evoting.model.Constituency;
import com.eci.evoting.model.Election;
import com.eci.evoting.repository.ConstituencyRepository;
import com.eci.evoting.repository.ElectionRepository;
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
public class ElectionService {

    private final ElectionRepository electionRepository;
    private final ConstituencyRepository constituencyRepository;

    @Transactional
    public Election createElection(Election election) {
        election.setStatus(Election.ElectionStatus.UPCOMING);
        election.setCreatedAt(LocalDateTime.now());
        return electionRepository.save(election);
    }

    public List<Election> getAllElections() {
        return electionRepository.findAllOrderByCreatedAtDesc();
    }

    public Optional<Election> findById(Long id) {
        return electionRepository.findById(id);
    }

    @Transactional
    public Election updateStatus(Long id, Election.ElectionStatus status) {
        Election election = electionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        election.setStatus(status);
        return electionRepository.save(election);
    }

    @Transactional
    public Constituency addConstituency(Long electionId, Constituency constituency) {
        Election election = electionRepository.findById(electionId)
                .orElseThrow(() -> new RuntimeException("Election not found"));
        constituency.setElection(election);
        return constituencyRepository.save(constituency);
    }

    public List<Constituency> getConstituenciesByElection(Long electionId) {
        return constituencyRepository.findByElectionId(electionId);
    }

    public Optional<Constituency> findConstituencyById(Long id) {
        return constituencyRepository.findById(id);
    }

    public List<Election> getActiveElections() {
        return electionRepository.findActiveElections(LocalDateTime.now());
    }

    public List<Election> getElectionsByStatus(Election.ElectionStatus status) {
        return electionRepository.findByStatus(status);
    }

    @Transactional
    public Election updateElection(Election election) {
        return electionRepository.save(election);
    }

    public List<Constituency> getAllConstituencies() {
        return constituencyRepository.findAll();
    }
}
