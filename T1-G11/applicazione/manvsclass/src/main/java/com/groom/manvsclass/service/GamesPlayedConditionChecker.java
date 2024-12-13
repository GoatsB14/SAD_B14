package com.groom.manvsclass.service;

import com.groom.manvsclass.model.Challenge;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

import com.groom.manvsclass.service.ChallengeService;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Component
public class GamesPlayedConditionChecker implements VictoryConditionChecker {

    private final ChallengeService challengeService; // Per recuperare i dati relativi al giocatore
    
    @Autowired
    public GamesPlayedConditionChecker(ChallengeService challengeService) {
        this.challengeService = challengeService;
    }

    @Override
public boolean isConditionMet(Challenge challenge, int playerId, String jwt) {
    LocalDateTime startDate = LocalDateTime.parse(challenge.getStartDate(), DateTimeFormatter.ISO_DATE_TIME);
    LocalDateTime endDate = LocalDateTime.parse(challenge.getEndDate(), DateTimeFormatter.ISO_DATE_TIME);

    ResponseEntity<List<Map<String, Object>>> response = challengeService.getPlayerGames(playerId, jwt);

    if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
        List<Map<String, Object>> games = response.getBody();

        // Filtra le partite giocate entro il periodo della challenge
        List<Map<String, Object>> gamesInRange = games.stream()
            .filter(game -> {
                String startedAtStr = (String) game.get("startedAt");
                if (startedAtStr != null) {
                    LocalDateTime startedAt = LocalDateTime.parse(startedAtStr, DateTimeFormatter.ISO_DATE_TIME);
                    return !startedAt.isBefore(startDate) && !startedAt.isAfter(endDate);
                }
                return false;
            })
            .collect(Collectors.toList());

        int requiredGames = Integer.parseInt(challenge.getVictoryCondition().getValue());
        return gamesInRange.size() >= requiredGames;
    }

    return false;
    }

}

