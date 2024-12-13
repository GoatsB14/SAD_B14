package com.groom.manvsclass.service;

import com.groom.manvsclass.model.Challenge;
import com.groom.manvsclass.model.Team;
import com.groom.manvsclass.model.VictoryCondition;
import com.groom.manvsclass.model.VictoryConditionType;
import com.groom.manvsclass.model.repository.ChallengeRepository;
import com.groom.manvsclass.model.repository.ChallengeSearchImpl;
import com.groom.manvsclass.service.JwtService;
import com.groom.manvsclass.service.VictoryConditionChecker;
import com.groom.manvsclass.service.VictoryConditionCheckerHandler;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.util.Map; // Importa Map
import java.util.stream.Collectors;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List; // Se utilizzi anche List
import java.util.List;

@Service
public class ChallengeService {

    @Autowired
    private ChallengeRepository challengeRepository;

    @Autowired
    private ChallengeSearchImpl searchRepository;

    @Autowired
    private JwtService jwtService;

     @Autowired
    private RestTemplate restTemplate; // Per effettuare chiamate HTTP

    @Autowired
    private VictoryConditionCheckerHandler victoryConditionCheckerHandler;

        /**
     * Crea una nuova challenge.
     */
    public ResponseEntity<Challenge> createChallenge(Challenge challenge, String jwt) {
        // Verifica l'autenticità del JWT
        if (!jwtService.isJwtValid(jwt)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        // Controlla se la challenge esiste già
        if (challengeRepository.existsById(challenge.getChallengeName())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(null); // La challenge esiste già
        }

        // Verifica che l'oggetto VictoryCondition sia valido
        VictoryCondition victoryCondition = challenge.getVictoryCondition();
        if (victoryCondition == null || victoryCondition.getType() == null || victoryCondition.getValue() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null); // Parametri mancanti o incompleti
        }

        // Aggiunge la challenge al database
        searchRepository.addChallenge(challenge);
        return ResponseEntity.status(HttpStatus.CREATED).body(challenge);
    }


    /**
     * Recupera una challenge tramite il nome.
     */
    public ResponseEntity<Challenge> getChallengeByName(String challengeName, String jwt) {
        if (!jwtService.isJwtValid(jwt)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        Challenge challenge = searchRepository.findChallengeByName(challengeName);
        if (challenge != null) {
            return ResponseEntity.ok(challenge);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    /**
     * Recupera tutte le challenge associate a un team.
     */
    public ResponseEntity<List<Challenge>> getChallengesByTeam(String teamId, String jwt) {
        if (!jwtService.isJwtValid(jwt)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
        }

        List<Challenge> challenges = searchRepository.findChallengesByTeam(teamId);
        return ResponseEntity.ok(challenges);
    }

    /**
     * Aggiorna lo stato di una challenge.
     */
    public ResponseEntity<String> updateChallengeStatus(String challengeName, String newStatus, String jwt) {
        if (!jwtService.isJwtValid(jwt)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        try {
            searchRepository.updateChallengeStatus(challengeName, newStatus);
            return ResponseEntity.ok("Challenge status updated successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error updating challenge status: " + e.getMessage());
        }
    }

    /**
     * Elimina una challenge.
     */
    public ResponseEntity<String> deleteChallenge(String challengeName, String jwt) {
        if (!jwtService.isJwtValid(jwt)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unauthorized");
        }

        try {
            searchRepository.deleteChallenge(challengeName);
            return ResponseEntity.ok("Challenge deleted successfully.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error deleting challenge: " + e.getMessage());
        }
    }

    public ResponseEntity<List<Map<String, Object>>> getPlayerGames(int playerId, String jwt) {
        try {
            // Prepara l'entity con l'header JWT
            HttpEntity<Void> entity = jwtService.createJwtRequestEntity(jwt);
    
            // Costruisce l'URL per la richiesta REST
            String url = "http://t4-g18-app-1:3000/games/player/" + playerId;
    
            // Esegue la chiamata REST
            ResponseEntity<List<Map<String, Object>>> response = restTemplate.exchange(
                url,
                HttpMethod.GET,
                entity,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {}
            );
    
            // Restituisce i dati se la chiamata ha successo
            if (response.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.ok(response.getBody());
            } else {
                return ResponseEntity.status(response.getStatusCode()).body(null);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    

    /**
     * Verifica il completamento della challenge.
     */
    public boolean isChallengeCompleted(Challenge challenge, int playerId, String jwt) {
        return victoryConditionCheckerHandler.isChallengeCompleted(challenge, playerId, jwt);
    }
    



    //funzione di lista challenge:
    public ResponseEntity<String> getAllChallengesAsHtml(String jwt) {
            // Controlla se il JWT è valido
            if (!jwtService.isJwtValid(jwt)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Accesso non autorizzato");
            }
        
            // Recupera tutti i Challenge dal repository
            List<Challenge> challenges = challengeRepository.findAll();
        
            // Genera il contenuto HTML per il corpo della tabella
            StringBuilder htmlBuilder = new StringBuilder();
            for (Challenge challenge : challenges) {
                htmlBuilder.append("<tr>")
                    .append("<td>").append(challenge.getChallengeName()).append("</td>")
                    .append("<td>").append(challenge.getDescription()).append("</td>")
                    .append("<td>").append(challenge.getTeamId()).append("</td>")
                    .append("<td>").append(challenge.getStartDate()).append("</td>")
                    .append("<td>").append(challenge.getEndDate()).append("</td>")
                    .append("<td>").append(challenge.getVictoryCondition()).append("</td>")
                    .append("</tr>");
            }
            return ResponseEntity.ok(htmlBuilder.toString());
        }




    
}
