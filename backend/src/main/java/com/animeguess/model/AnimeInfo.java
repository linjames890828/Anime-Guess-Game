package com.animeguess.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;
import java.util.ArrayList;

public class AnimeInfo {
    private String title;
    private String imageUrl;
    private String description;
    
    @JsonProperty("mal_id")
    private Integer malId;
    
    @JsonProperty("title_english")
    private String titleEnglish;
    
    @JsonProperty("title_japanese")
    private String titleJapanese;
    
    @JsonProperty("title_synonyms")
    private List<String> titleSynonyms = new ArrayList<>();
    
    private List<String> chineseTitles = new ArrayList<>();
    
    // Constructors
    public AnimeInfo() {}
    
    public AnimeInfo(String title, String imageUrl, String description) {
        this.title = title;
        this.imageUrl = imageUrl;
        this.description = description;
    }
    
    // Getters and Setters
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Integer getMalId() { return malId; }
    public void setMalId(Integer malId) { this.malId = malId; }
    
    public String getTitleEnglish() { return titleEnglish; }
    public void setTitleEnglish(String titleEnglish) { this.titleEnglish = titleEnglish; }
    
    public String getTitleJapanese() { return titleJapanese; }
    public void setTitleJapanese(String titleJapanese) { this.titleJapanese = titleJapanese; }
    
    public List<String> getTitleSynonyms() { return titleSynonyms; }
    public void setTitleSynonyms(List<String> titleSynonyms) { this.titleSynonyms = titleSynonyms; }
    
    public List<String> getChineseTitles() { return chineseTitles; }
    public void setChineseTitles(List<String> chineseTitles) { this.chineseTitles = chineseTitles; }
}