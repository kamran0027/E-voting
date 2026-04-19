package com.eci.evoting.repository;

import com.eci.evoting.model.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    boolean existsByVoterIdAndElectionId(Long voterId, Long electionId);
    Optional<Vote> findByVoterIdAndElectionId(Long voterId, Long electionId);

    @Query("SELECT v.candidate.id, v.candidate.fullName, v.candidate.partyName, COUNT(v) as voteCount " +
           "FROM Vote v WHERE v.election.id = :electionId AND v.constituency.id = :cid " +
           "GROUP BY v.candidate.id, v.candidate.fullName, v.candidate.partyName " +
           "ORDER BY COUNT(v) DESC")
    List<Object[]> findConstituencyResults(@Param("electionId") Long electionId, @Param("cid") Long constituencyId);

    @Query("SELECT v.constituency.id, v.constituency.name, v.candidate.id, v.candidate.fullName, v.candidate.partyName, COUNT(v) " +
           "FROM Vote v WHERE v.election.id = :electionId " +
           "GROUP BY v.constituency.id, v.constituency.name, v.candidate.id, v.candidate.fullName, v.candidate.partyName " +
           "ORDER BY v.constituency.id, COUNT(v) DESC")
    List<Object[]> findAllConstituencyResults(@Param("electionId") Long electionId);

    long countByElectionId(Long electionId);
    long countByElectionIdAndConstituencyId(Long electionId, Long constituencyId);
}
