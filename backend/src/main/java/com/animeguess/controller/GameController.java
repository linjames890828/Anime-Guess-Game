package com.animeguess.controller;

import com.animeguess.model.Game;
import com.animeguess.service.GameService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/games")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174"}) // Vue dev server ports
public class GameController {
    
    private final GameService gameService;
    
    public GameController(GameService gameService) {
        this.gameService = gameService;
    }
    
    @PostMapping("/start")
    public ResponseEntity<Game> startNewGame(
            @RequestParam(required = false) Integer startYear,
            @RequestParam(required = false) Integer endYear,
            @RequestParam(required = false) String difficulty) {
        Game game = gameService.startNewGameWithFilters(startYear, endYear, difficulty);
        return ResponseEntity.ok(game);
    }
    
    @GetMapping("/{gameId}")
    public ResponseEntity<Game> getGame(@PathVariable Long gameId) {
        Game game = gameService.getGame(gameId);
        if (game != null) {
            return ResponseEntity.ok(game);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/{gameId}/reveal")
    public ResponseEntity<Game> revealMoreImage(@PathVariable Long gameId) {
        Game game = gameService.revealMoreImage(gameId);
        if (game != null) {
            return ResponseEntity.ok(game);
        }
        return ResponseEntity.badRequest().build();
    }
    
    @PostMapping("/{gameId}/answer")
    public ResponseEntity<Game> submitAnswer(
            @PathVariable Long gameId, 
            @RequestBody AnswerRequest request) {
        Game game = gameService.submitAnswer(gameId, request.getAnswer());
        if (game != null) {
            return ResponseEntity.ok(game);
        }
        return ResponseEntity.badRequest().build();
    }
    
    public static class AnswerRequest {
        private String answer;
        
        public String getAnswer() { return answer; }
        public void setAnswer(String answer) { this.answer = answer; }
    }
}