package com.eci.evoting.repository;

import com.eci.evoting.model.Constituency;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConstituencyRepository extends JpaRepository<Constituency, Long> {
    List<Constituency> findByElectionId(Long electionId);
    List<Constituency> findByState(String state);
}
