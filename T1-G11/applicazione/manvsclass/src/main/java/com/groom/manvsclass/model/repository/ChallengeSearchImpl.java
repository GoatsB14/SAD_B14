package com.groom.manvsclass.model.repository;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.bson.conversions.Bson;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.convert.MongoConverter;
import org.springframework.stereotype.Component;


import com.groom.manvsclass.model.Challenge;
import com.groom.manvsclass.model.VictoryCondition;
import com.groom.manvsclass.model.VictoryConditionType;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;

@Component
public class ChallengeSearchImpl {

    @Autowired
    MongoClient client;

    @Autowired
    MongoConverter converter;

    public Challenge findChallengeByName(String challengeName) {
        MongoDatabase database = client.getDatabase("manvsclass");
        MongoCollection<Document> collection = database.getCollection("Challenge");

        Bson filter = Filters.eq("challengeName", challengeName); // Nome della challenge come filtro
        Document result = collection.find(filter).first();

        if (result == null) {
            return null;
        }

        Challenge challenge = converter.read(Challenge.class, result);

        // Leggi e assegna l'oggetto VictoryCondition
        Document victoryConditionDoc = result.get("victoryCondition", Document.class);
        if (victoryConditionDoc != null) {
            VictoryCondition victoryCondition = new VictoryCondition(
                VictoryConditionType.valueOf(victoryConditionDoc.getString("type")),
                victoryConditionDoc.getString("value")
            );
            challenge.setVictoryCondition(victoryCondition);
        }

        return challenge;
    }

    public List<Challenge> findChallengesByTeam(String teamId) {
        MongoDatabase database = client.getDatabase("manvsclass");
        MongoCollection<Document> collection = database.getCollection("Challenge");

        Bson filter = Filters.eq("teamId", teamId); // Filtra per teamId
        List<Challenge> challenges = new ArrayList<>();

        collection.find(filter).forEach(doc -> {
            Challenge challenge = converter.read(Challenge.class, doc);

            // Leggi e assegna l'oggetto VictoryCondition
            Document victoryConditionDoc = doc.get("victoryCondition", Document.class);
            if (victoryConditionDoc != null) {
                VictoryCondition victoryCondition = new VictoryCondition(
                    VictoryConditionType.valueOf(victoryConditionDoc.getString("type")),
                    victoryConditionDoc.getString("value")
                );
                challenge.setVictoryCondition(victoryCondition);
            }

            challenges.add(challenge);
        });
        return challenges;
    }

    public void addChallenge(Challenge challenge) {
        MongoDatabase database = client.getDatabase("manvsclass");
        MongoCollection<Document> collection = database.getCollection("Challenge");

        // Converti l'oggetto VictoryCondition in un documento MongoDB
        VictoryCondition victoryCondition = challenge.getVictoryCondition();
        Document victoryConditionDoc = null;
        if (victoryCondition != null) {
            victoryConditionDoc = new Document()
                .append("type", victoryCondition.getType().toString())
                .append("value", victoryCondition.getValue());
        }

        Document challengeDoc = new Document()
            .append("challengeName", challenge.getChallengeName())
            .append("description", challenge.getDescription())
            .append("teamId", challenge.getTeamId())
            .append("creatorId", challenge.getCreatorId())
            .append("startDate", challenge.getStartDate())
            .append("endDate", challenge.getEndDate())
            .append("status", challenge.getStatus())
            .append("victoryCondition", victoryConditionDoc); // Aggiungi il documento VictoryCondition

        collection.insertOne(challengeDoc);
    }

    public void updateChallengeStatus(String challengeName, String newStatus) {
        MongoDatabase database = client.getDatabase("manvsclass");
        MongoCollection<Document> collection = database.getCollection("Challenge");

        Bson filter = Filters.eq("challengeName", challengeName); // Filtra per nome della challenge
        Bson update = new Document("$set", new Document("status", newStatus));

        collection.updateOne(filter, update);
    }

    public void deleteChallenge(String challengeName) {
        MongoDatabase database = client.getDatabase("manvsclass");
        MongoCollection<Document> collection = database.getCollection("Challenge");

        Bson filter = Filters.eq("challengeName", challengeName); // Filtra per nome della challenge
        collection.deleteOne(filter);
    }
}
