package com.animeguess.service;

import com.animeguess.model.AnimeInfo;
import com.animeguess.model.Game;
import com.animeguess.repository.GameRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class GameService {
    
    private final GameRepository gameRepository;
    private final AnimeApiService animeApiService;
    
    // 暫存動漫資訊用於答案比對
    private final java.util.Map<Long, AnimeInfo> animeInfoCache = new java.util.concurrent.ConcurrentHashMap<>();
    
    public GameService(GameRepository gameRepository, AnimeApiService animeApiService) {
        this.gameRepository = gameRepository;
        this.animeApiService = animeApiService;
    }
    
    public Game startNewGame() {
        return startNewGameWithFilters(null, null, null);
    }
    
    public Game startNewGameWithFilters(Integer startYear, Integer endYear, String difficulty) {
        AnimeInfo animeInfo = animeApiService.getRandomAnimeImageWithFilters(startYear, endYear, difficulty);
        Game game = new Game(animeInfo.getImageUrl(), animeInfo.getTitle());
        game = gameRepository.save(game);
        
        // 將動漫資訊存入快取以供答案比對使用
        animeInfoCache.put(game.getId(), animeInfo);
        
        return game;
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
                
                // 檢查答案是否正確（多語言比對）
                boolean isCorrect = isAnswerCorrectMultiLanguage(gameId, answer);
                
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
    
    /**
     * 多語言答案比對邏輯
     */
    private boolean isAnswerCorrectMultiLanguage(Long gameId, String playerAnswer) {
        if (playerAnswer == null || playerAnswer.trim().isEmpty()) {
            return false;
        }
        
        // 從快取獲取動漫資訊
        AnimeInfo animeInfo = animeInfoCache.get(gameId);
        if (animeInfo == null) {
            // 快取不存在，使用基本比對
            Optional<Game> gameOpt = gameRepository.findById(gameId);
            if (gameOpt.isPresent()) {
                return isAnswerCorrect(gameOpt.get().getCorrectAnswer(), playerAnswer);
            }
            return false;
        }
        
        // 收集所有可能的正確答案
        List<String> possibleAnswers = new ArrayList<>();
        
        // 主要標題
        if (animeInfo.getTitle() != null) {
            possibleAnswers.add(animeInfo.getTitle());
        }
        
        // 英文標題
        if (animeInfo.getTitleEnglish() != null && !animeInfo.getTitleEnglish().trim().isEmpty()) {
            possibleAnswers.add(animeInfo.getTitleEnglish());
        }
        
        // 日文標題
        if (animeInfo.getTitleJapanese() != null && !animeInfo.getTitleJapanese().trim().isEmpty()) {
            possibleAnswers.add(animeInfo.getTitleJapanese());
        }
        
        // 同義詞
        if (animeInfo.getTitleSynonyms() != null) {
            for (String synonym : animeInfo.getTitleSynonyms()) {
                if (synonym != null && !synonym.trim().isEmpty()) {
                    possibleAnswers.add(synonym);
                }
            }
        }
        
        // 中文標題（如果有）
        if (animeInfo.getChineseTitles() != null) {
            possibleAnswers.addAll(animeInfo.getChineseTitles());
        }
        
        // 對每個可能的答案進行比對
        String normalizedPlayerAnswer = normalizeString(playerAnswer);
        
        for (String possibleAnswer : possibleAnswers) {
            if (possibleAnswer == null) continue;
            
            String normalizedPossibleAnswer = normalizeString(possibleAnswer);
            
            // 完全匹配
            if (normalizedPossibleAnswer.equals(normalizedPlayerAnswer)) {
                System.out.println("Exact match found: " + possibleAnswer);
                return true;
            }
            
            // 部分匹配（玩家答案包含在正確答案中，或反之）
            if (normalizedPossibleAnswer.contains(normalizedPlayerAnswer) || 
                normalizedPlayerAnswer.contains(normalizedPossibleAnswer)) {
                System.out.println("Partial match found: " + possibleAnswer);
                return true;
            }
        }
        
        System.out.println("No match found for: " + playerAnswer + " among " + possibleAnswers.size() + " possible answers");
        return false;
    }
    
    /**
     * 字串正規化函數
     */
    private String normalizeString(String input) {
        if (input == null) return "";
        
        return input.toLowerCase()
                   .trim()
                   .replaceAll("[^a-zA-Z0-9\\u4e00-\\u9fff\\u3040-\\u309f\\u30a0-\\u30ff]", ""); // 保留英文、數字、中文、日文
    }
    
    /**
     * 基本答案比對（備用）
     */
    private boolean isAnswerCorrect(String correctAnswer, String playerAnswer) {
        if (correctAnswer == null || playerAnswer == null) {
            return false;
        }
        
        String normalized1 = normalizeString(correctAnswer);
        String normalized2 = normalizeString(playerAnswer);
        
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