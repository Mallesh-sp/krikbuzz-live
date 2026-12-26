package com.krikbuzz.live.service;

import com.krikbuzz.live.dto.MatchDtos.BatterSummaryDto;
import com.krikbuzz.live.dto.MatchDtos.BowlerSummaryDto;
import com.krikbuzz.live.dto.MatchDtos.InningsScorecardDto;
import com.krikbuzz.live.dto.MatchDtos.ScorecardDto;
import com.krikbuzz.live.model.Ball;
import com.krikbuzz.live.model.BallOutcome;
import com.krikbuzz.live.model.Innings;
import com.krikbuzz.live.model.MatchEntity;
import com.krikbuzz.live.model.Player;
import com.krikbuzz.live.repository.BallRepository;
import com.krikbuzz.live.repository.InningsRepository;
import com.krikbuzz.live.repository.PlayerRepository;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ScorecardService {

    private final InningsRepository inningsRepository;
    private final PlayerRepository playerRepository;
    private final BallRepository ballRepository;

    public ScorecardService(
            InningsRepository inningsRepository,
            PlayerRepository playerRepository,
            BallRepository ballRepository
    ) {
        this.inningsRepository = inningsRepository;
        this.playerRepository = playerRepository;
        this.ballRepository = ballRepository;
    }

    public ScorecardDto buildScorecard(MatchEntity match) {
        List<Innings> inningsList = inningsRepository.findByMatchIdOrderByInningsNumberAsc(match.getId());
        Map<Long, Player> playerMap = playerRepository.findByMatchIdOrderByTeamNameAscBattingOrderAsc(match.getId())
                .stream()
                .collect(Collectors.toMap(Player::getId, Function.identity()));

        List<InningsScorecardDto> cards = new ArrayList<>();
        for (Innings inn : inningsList) {
            List<Ball> balls = ballRepository.findByInningsIdOrderBySequenceNumberAsc(inn.getId());
            cards.add(buildInningsCard(inn, balls, playerMap));
        }

        return new ScorecardDto(
                match.getPublicId() != null ? match.getPublicId() : "demo",
                match.getId(),
                match.getTeamA(),
                match.getTeamB(),
                match.getStatus().name(),
                match.getResultText(),
                cards
        );
    }

    public InningsScorecardDto buildInningsCard(Innings inn, List<Ball> balls, Map<Long, Player> playerMap) {
        Map<Long, int[]> batStats = new LinkedHashMap<>(); // [runs, balls, 4s, 6s, dismissed]
        Map<Long, int[]> bowlStats = new LinkedHashMap<>(); // [legalBalls, runs, wickets]

        for (Ball b : balls) {
            int[] bs = batStats.computeIfAbsent(b.getBatterId(), k -> new int[5]);
            bs[0] += b.getRunsOffBat();
            if (b.getOutcome() != BallOutcome.WIDE) {
                bs[1] += 1;
            }
            if (b.getOutcome() == BallOutcome.FOUR) bs[2] += 1;
            if (b.getOutcome() == BallOutcome.SIX) bs[3] += 1;
            if (b.isWicket() && b.getWicketPlayerId() != null) {
                int[] outStats = batStats.computeIfAbsent(b.getWicketPlayerId(), k -> new int[5]);
                outStats[4] = 1;
            }

            int[] bws = bowlStats.computeIfAbsent(b.getBowlerId(), k -> new int[3]);
            if (b.isLegalDelivery()) bws[0] += 1;
            bws[1] += b.getTotalRuns();
            if (b.isWicket()) bws[2] += 1;
        }

        List<BatterSummaryDto> batters = new ArrayList<>();
        for (Map.Entry<Long, int[]> e : batStats.entrySet()) {
            Player p = playerMap.get(e.getKey());
            int[] s = e.getValue();
            double sr = s[1] > 0 ? round2((s[0] * 100.0) / s[1]) : 0.0;
            boolean onStrike = Objects.equals(inn.getStrikerPlayerId(), e.getKey());
            batters.add(new BatterSummaryDto(
                    e.getKey(),
                    p != null ? p.getName() : "Unknown",
                    s[0], s[1], s[2], s[3], sr, onStrike, s[4] == 1
            ));
        }

        List<BowlerSummaryDto> bowlers = new ArrayList<>();
        for (Map.Entry<Long, int[]> e : bowlStats.entrySet()) {
            Player p = playerMap.get(e.getKey());
            int[] s = e.getValue();
            String overs = (s[0] / 6) + "." + (s[0] % 6);
            double econ = s[0] > 0 ? round2(s[1] / (s[0] / 6.0)) : 0.0;
            bowlers.add(new BowlerSummaryDto(
                    e.getKey(),
                    p != null ? p.getName() : "Unknown",
                    overs, s[1], s[2], econ
            ));
        }

        return new InningsScorecardDto(
                inn.getInningsNumber(),
                inn.getBattingTeam(),
                inn.getBowlingTeam(),
                inn.getTotalRuns(),
                inn.getWickets(),
                inn.formatOvers(),
                inn.getExtrasWides(),
                inn.getExtrasNoballs(),
                batters,
                bowlers
        );
    }

    public List<BatterSummaryDto> buildCreaseBatters(Innings inn, List<Ball> balls, Map<Long, Player> playerMap) {
        List<BatterSummaryDto> result = new ArrayList<>();
        for (Long pid : Arrays.asList(inn.getStrikerPlayerId(), inn.getNonStrikerPlayerId())) {
            if (pid == null) continue;
            int runs = 0, faced = 0, fours = 0, sixes = 0;
            for (Ball b : balls) {
                if (Objects.equals(b.getBatterId(), pid)) {
                    runs += b.getRunsOffBat();
                    if (b.getOutcome() != BallOutcome.WIDE) faced++;
                    if (b.getOutcome() == BallOutcome.FOUR) fours++;
                    if (b.getOutcome() == BallOutcome.SIX) sixes++;
                }
            }
            Player p = playerMap.get(pid);
            double sr = faced > 0 ? round2((runs * 100.0) / faced) : 0.0;
            result.add(new BatterSummaryDto(
                    pid,
                    p != null ? p.getName() : "Unknown",
                    runs, faced, fours, sixes, sr,
                    Objects.equals(pid, inn.getStrikerPlayerId()),
                    false
            ));
        }
        return result;
    }

    public BowlerSummaryDto buildCurrentBowler(Innings inn, List<Ball> balls, Map<Long, Player> playerMap) {
        Long bowlerId = inn.getCurrentBowlerId();
        if (bowlerId == null) return null;
        int legal = 0, runs = 0, wickets = 0;
        for (Ball b : balls) {
            if (Objects.equals(b.getBowlerId(), bowlerId)) {
                if (b.isLegalDelivery()) legal++;
                runs += b.getTotalRuns();
                if (b.isWicket()) wickets++;
            }
        }
        Player p = playerMap.get(bowlerId);
        String overs = (legal / 6) + "." + (legal % 6);
        double econ = legal > 0 ? round2(runs / (legal / 6.0)) : 0.0;
        return new BowlerSummaryDto(bowlerId, p != null ? p.getName() : "Unknown", overs, runs, wickets, econ);
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
