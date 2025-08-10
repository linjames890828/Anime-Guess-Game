package com.animeguess.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "games")
public class Game {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String imageUrl;
    
    @Column(nullable = false)
    private String correctAnswer;
    
    @Column
    private String playerAnswer;
    
    @Column(nullable = false)
    private Integer revealLevel = 1;
    
    @Column(nullable = false)
    private Integer score = 0;
    
    @Column
    private LocalDateTime createdAt;
    
    @Column
    private LocalDateTime completedAt;
    
    @PrePersist
    public void prePersist() {
        createdAt = LocalDateTime.now();
    }
    
    // Constructors
    public Game() {}
    
    public Game(String imageUrl, String correctAnswer) {
        this.imageUrl = imageUrl;
        this.correctAnswer = correctAnswer;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }
    
    public String getPlayerAnswer() { return playerAnswer; }
    public void setPlayerAnswer(String playerAnswer) { this.playerAnswer = playerAnswer; }
    
    public Integer getRevealLevel() { return revealLevel; }
    public void setRevealLevel(Integer revealLevel) { this.revealLevel = revealLevel; }
    
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}