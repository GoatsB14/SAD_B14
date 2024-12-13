package com.groom.manvsclass.service;

import com.groom.manvsclass.model.Challenge;

public interface VictoryConditionChecker {
    boolean isConditionMet(Challenge challenge, int playerId, String jwt);
}
