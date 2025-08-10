package com.animeguess.service;

import com.animeguess.model.AnimeInfo;
import com.animeguess.model.Game;
import com.animeguess.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class GameService {
    
    private final GameRepository gameRepository;
    private final AnimeApiService animeApiService;
    
    public GameService(GameRepository gameRepository, AnimeApiService animeApiService) {
        this.gameRepository = gameRepository;
        this.animeApiService = animeApiService;
    }
    
    public Game startNewGame() {
        AnimeInfo animeInfo = animeApiService.getRandomAnimeImage();
        Game game = new Game(animeInfo.getImageUrl(), animeInfo.getTitle());
        return gameRepository.save(game);
    }
    
    public Game revealMoreImage(Long gameId) {
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (gameOpt.isPresent()) {
            Game game = gameOpt.get();
            if (game.getCompletedAt() == null && game.getRevealLevel() < 5) {
                game.setRevealLevel(game.getRevealLevel() + 1);
                // 每次揭示會減少分數
                game.setScore(Math.max(0, game.getScore() - 10));
                return gameRepository.save(game);
            }
        }
        return null;
    }
    
    public Game submitAnswer(Long gameId, String answer) {
        Optional<Game> gameOpt = gameRepository.findById(gameId);
        if (gameOpt.isPresent()) {
            Game game = gameOpt.get();
            if (game.getCompletedAt() == null) {
                game.setPlayerAnswer(answer);
                
                // 檢查答案是否正確
                boolean isCorrect = isAnswerCorrect(game.getCorrectAnswer(), answer);
                
                if (isCorrect) {
                    // 根據揭示程度計算分數
                    int baseScore = 100;
                    int penalty = (game.getRevealLevel() - 1) * 15;
                    game.setScore(Math.max(10, baseScore - penalty));
                } else {
                    game.setScore(0);
                }
                
                game.setCompletedAt(LocalDateTime.now());
                return gameRepository.save(game);
            }
        }
        return null;
    }
    
    private boolean isAnswerCorrect(String correctAnswer, String playerAnswer) {
        if (correctAnswer == null || playerAnswer == null) {
            return false;
        }
        
        String normalized1 = correctAnswer.toLowerCase().trim();
        String normalized2 = playerAnswer.toLowerCase().trim();
        
        // 完全匹配
        if (normalized1.equals(normalized2)) {
            return true;
        }
        
        // 部分匹配（含有關鍵詞）
        return normalized1.contains(normalized2) || normalized2.contains(normalized1);
    }
    
    public Game getGame(Long gameId) {
        return gameRepository.findById(gameId).orElse(null);
    }
}