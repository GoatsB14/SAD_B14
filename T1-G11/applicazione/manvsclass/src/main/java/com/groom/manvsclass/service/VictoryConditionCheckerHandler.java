package com.groom.manvsclass.service;

import com.groom.manvsclass.model.Challenge;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Component
public class VictoryConditionCheckerHandler {

    private final Map<String, VictoryConditionChecker> checkerMap = new HashMap<>();

    @Autowired
    private GamesPlayedConditionChecker gamesPlayedConditionChecker;

    public void registerChecker(String conditionType, VictoryConditionChecker checker) {
        checkerMap.put(conditionType, checker);
    }

    public boolean isChallengeCompleted(Challenge challenge, int playerId, String jwt) {
        String conditionType = challenge.getVictoryCondition().getType().toString();

        VictoryConditionChecker checker = checkerMap.get(conditionType);

        if (checker == null) {
            throw new UnsupportedOperationException("Tipo di condizione di vittoria non supportato: " + conditionType);
        }

        return checker.isConditionMet(challenge, playerId, jwt);
    }

    @PostConstruct
    public void init() {
        registerChecker("GAMES_PLAYED", gamesPlayedConditionChecker);
        // Puoi registrare altri checker qui
    }
}
