package com.eci.evoting.repository;

import com.eci.evoting.model.Election;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ElectionRepository extends JpaRepository<Election, Long> {
    List<Election> findByStatus(Election.ElectionStatus status);
    List<Election> findByStatusIn(List<Election.ElectionStatus> statuses);

    @Query("SELECT e FROM Election e WHERE e.status = 'ACTIVE' AND e.startDateTime <= :now AND e.endDateTime >= :now")
    List<Election> findActiveElections(LocalDateTime now);

    @Query("SELECT e FROM Election e ORDER BY e.createdAt DESC")
    List<Election> findAllOrderByCreatedAtDesc();
}
