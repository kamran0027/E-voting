package com.eci.evoting.service;

import com.eci.evoting.model.Constituency;
import com.eci.evoting.model.Election;
import com.eci.evoting.repository.NominationRepository;
import com.eci.evoting.repository.VoteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ResultService {

    private final VoteRepository voteRepository;
    private final NominationRepository nominationRepository;

    public List<Map<String, Object>> getConstituencyResults(Long electionId, Long constituencyId) {
        List<Object[]> raw = voteRepository.findConstituencyResults(electionId, constituencyId);
        List<Map<String, Object>> results = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("candidateId", row[0]);
            r.put("candidateName", row[1]);
            r.put("partyName", row[2]);
            r.put("voteCount", row[3]);
            results.add(r);
        }
        return results;
    }

    public List<Map<String, Object>> getAllConstituencyResults(Long electionId) {
        List<Object[]> raw = voteRepository.findAllConstituencyResults(electionId);
        // Group by constituency; pick winner (first row per constituency = most votes)
        Map<Long, Map<String, Object>> winners = new LinkedHashMap<>();
        Map<Long, List<Map<String, Object>>> allByConstituency = new LinkedHashMap<>();

        for (Object[] row : raw) {
            Long cid = ((Number) row[0]).longValue();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("constituencyId", cid);
            entry.put("constituencyName", row[1]);
            entry.put("candidateId", row[2]);
            entry.put("candidateName", row[3]);
            entry.put("partyName", row[4]);
            entry.put("voteCount", row[5]);

            allByConstituency.computeIfAbsent(cid, k -> new ArrayList<>()).add(entry);
            winners.putIfAbsent(cid, entry);
        }
        return new ArrayList<>(winners.values());
    }

    public List<Map<String, Object>> getPartyWiseResults(Long electionId) {
        List<Object[]> raw = nominationRepository.findPartyWiseResults(electionId);
        List<Map<String, Object>> results = new ArrayList<>();
        for (Object[] row : raw) {
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("partyName", row[0]);
            r.put("seats", row[1]);
            results.add(r);
        }
        return results;
    }

    public Map<String, Object> getOverallSummary(Long electionId) {
        Map<String, Object> summary = new LinkedHashMap<>();
        long totalVotes = voteRepository.countByElectionId(electionId);
        List<Map<String, Object>> partyResults = getPartyWiseResults(electionId);
        List<Map<String, Object>> constituencyResults = getAllConstituencyResults(electionId);

        summary.put("totalVotes", totalVotes);
        summary.put("partyResults", partyResults);
        summary.put("constituencyWinners", constituencyResults);
        summary.put("totalConstituencies", constituencyResults.size());

        // Leading party
        if (!partyResults.isEmpty()) {
            summary.put("leadingParty", partyResults.get(0).get("partyName"));
            summary.put("leadingSeats", partyResults.get(0).get("seats"));
        }
        return summary;
    }

    public List<Map<String, Object>> getDetailedConstituencyResults(Long electionId) {
        List<Object[]> raw = voteRepository.findAllConstituencyResults(electionId);
        Map<Long, List<Map<String, Object>>> grouped = new LinkedHashMap<>();
        for (Object[] row : raw) {
            Long cid = ((Number) row[0]).longValue();
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("constituencyId", cid);
            entry.put("constituencyName", row[1]);
            entry.put("candidateId", row[2]);
            entry.put("candidateName", row[3]);
            entry.put("partyName", row[4]);
            entry.put("voteCount", row[5]);
            grouped.computeIfAbsent(cid, k -> new ArrayList<>()).add(entry);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (Map.Entry<Long, List<Map<String, Object>>> e : grouped.entrySet()) {
            Map<String, Object> c = new LinkedHashMap<>();
            c.put("constituencyId", e.getKey());
            c.put("constituencyName", e.getValue().get(0).get("constituencyName"));
            c.put("candidates", e.getValue());
            c.put("winner", e.getValue().get(0));
            result.add(c);
        }
        return result;
    }
}
