package com.animeguess.service;

import com.animeguess.model.AnimeInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;
import java.util.List;
import java.util.ArrayList;

@Service
public class AnimeApiService {
    
    private final RestTemplate restTemplate;
    private final AniListChineseService aniListChineseService;
    private final Random random = new Random();
    
    @Value("${anime.api.jikan}")
    private String jikanApi;
    
    public AnimeApiService(RestTemplate restTemplate, AniListChineseService aniListChineseService) {
        this.restTemplate = restTemplate;
        this.aniListChineseService = aniListChineseService;
    }
    
    
    public AnimeInfo getRandomAnimeImage() {
        return getRandomAnimeImageWithFilters(null, null, null);
    }
    
    public AnimeInfo getRandomAnimeImageWithFilters(Integer startYear, Integer endYear, String difficulty) {
        try {
            String url;
            
            if (startYear != null || endYear != null || difficulty != null) {
                // 使用篩選查詢而不是隨機端點
                url = buildFilteredUrl(startYear, endYear, difficulty);
            } else {
                // 使用隨機動漫端點
                url = jikanApi + "/random/anime";
            }
            
            // 呼叫 API 並解析回應
            if (startYear != null || endYear != null || difficulty != null) {
                // 篩選查詢回傳列表
                JikanSearchResponse searchResponse = restTemplate.getForObject(url, JikanSearchResponse.class);
                if (searchResponse != null && searchResponse.getData() != null && !searchResponse.getData().isEmpty()) {
                    // 隨機選擇一個結果
                    java.util.List<JikanAnime> animeList = searchResponse.getData();
                    JikanAnime anime = animeList.get(random.nextInt(animeList.size()));
                    return buildAnimeInfo(anime);
                }
            } else {
                // 隨機端點回傳單一物件
                JikanResponse response = restTemplate.getForObject(url, JikanResponse.class);
                if (response != null && response.getData() != null) {
                    JikanAnime anime = response.getData();
                    return buildAnimeInfo(anime);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Failed to fetch anime from Jikan API: " + e.getMessage());
        }
        
        // 錯誤處理：返回預設值
        return getFallbackAnimeInfo();
    }
    
    /**
     * 建立篩選查詢 URL
     */
    private String buildFilteredUrl(Integer startYear, Integer endYear, String difficulty) {
        StringBuilder urlBuilder = new StringBuilder(jikanApi + "/anime");
        List<String> params = new ArrayList<>();
        
        // 年份篩選
        if (startYear != null) {
            params.add("start_date=" + startYear + "-01-01");
        }
        if (endYear != null) {
            params.add("end_date=" + endYear + "-12-31");
        }
        
        // 難度篩選（基於評分和受歡迎程度）
        if ("easy".equals(difficulty)) {
            // 簡單：高評分且熱門的動漫
            params.add("order_by=popularity");
            params.add("sort=asc");
            params.add("min_score=7.5");
            params.add("limit=25"); // Jikan API 最大限制
        } else if ("medium".equals(difficulty)) {
            // 中等：中等評分的動漫
            params.add("order_by=score");
            params.add("sort=desc");
            params.add("min_score=6.0");
            params.add("limit=25");
        } else if ("hard".equals(difficulty)) {
            // 困難：較不知名的動漫
            params.add("order_by=popularity");
            params.add("sort=desc");
            params.add("min_score=5.0");
            params.add("limit=25");
        } else {
            // 預設：隨機選擇
            params.add("limit=25");
            int randomPage = random.nextInt(50) + 1; // 減少隨機頁數範圍
            params.add("page=" + randomPage);
        }
        
        if (!params.isEmpty()) {
            urlBuilder.append("?").append(String.join("&", params));
        }
        
        return urlBuilder.toString();
    }
    
    /**
     * 建立 AnimeInfo 物件
     */
    private AnimeInfo buildAnimeInfo(JikanAnime anime) {
        AnimeInfo animeInfo = new AnimeInfo();
        animeInfo.setMalId(anime.getMal_id());
        animeInfo.setTitle(anime.getTitle());
        animeInfo.setTitleEnglish(anime.getTitle_english());
        animeInfo.setTitleJapanese(anime.getTitle_japanese());
        animeInfo.setTitleSynonyms(anime.getTitle_synonyms());
        animeInfo.setDescription(anime.getSynopsis());
        
        // 提取圖片 URL
        if (anime.getImages() != null && 
            anime.getImages().getJpg() != null && 
            anime.getImages().getJpg().getLarge_image_url() != null) {
            animeInfo.setImageUrl(anime.getImages().getJpg().getLarge_image_url());
        } else if (anime.getImages() != null && 
                   anime.getImages().getJpg() != null) {
            animeInfo.setImageUrl(anime.getImages().getJpg().getImage_url());
        }
        
        // 獲取中文標題
        try {
            String titleForSearch = animeInfo.getTitleEnglish() != null ? 
                animeInfo.getTitleEnglish() : animeInfo.getTitle();
            
            java.util.List<String> chineseTitles = aniListChineseService.getChineseTitles(titleForSearch);
            animeInfo.setChineseTitles(chineseTitles);
            
            System.out.println("Found " + chineseTitles.size() + " Chinese titles for: " + titleForSearch);
        } catch (Exception e) {
            System.err.println("Failed to fetch Chinese titles: " + e.getMessage());
        }
        
        return animeInfo;
    }
    
    private AnimeInfo getFallbackAnimeInfo() {
        AnimeInfo fallback = new AnimeInfo();
        fallback.setTitle("Cowboy Bebop");
        fallback.setTitleEnglish("Cowboy Bebop");
        fallback.setTitleJapanese("カウボーイビバップ");
        fallback.setImageUrl("https://cdn.myanimelist.net/images/anime/4/19644l.jpg");
        fallback.setDescription("Space bounty hunters adventure");
        return fallback;
    }
    
    public AnimeInfo getAnimeByTitle(String title) {
        try {
            // 使用 Jikan API 搜尋動漫
            String searchUrl = jikanApi + "/anime?q=" + title + "&limit=1";
            
            JikanSearchResponse response = restTemplate.getForObject(searchUrl, JikanSearchResponse.class);
            
            if (response != null && response.getData() != null && !response.getData().isEmpty()) {
                JikanAnime anime = response.getData().get(0);
                
                AnimeInfo animeInfo = new AnimeInfo();
                animeInfo.setMalId(anime.getMal_id());
                animeInfo.setTitle(anime.getTitle());
                animeInfo.setTitleEnglish(anime.getTitle_english());
                animeInfo.setTitleJapanese(anime.getTitle_japanese());
                animeInfo.setTitleSynonyms(anime.getTitle_synonyms());
                animeInfo.setDescription(anime.getSynopsis());
                
                if (anime.getImages() != null && anime.getImages().getJpg() != null) {
                    animeInfo.setImageUrl(anime.getImages().getJpg().getLarge_image_url());
                }
                
                return animeInfo;
            }
            
        } catch (Exception e) {
            System.err.println("Failed to search anime: " + e.getMessage());
        }
        return null;
    }
    
    // Jikan API 回應類別
    public static class JikanResponse {
        private JikanAnime data;
        
        public JikanAnime getData() { return data; }
        public void setData(JikanAnime data) { this.data = data; }
    }
    
    public static class JikanSearchResponse {
        private java.util.List<JikanAnime> data;
        
        public java.util.List<JikanAnime> getData() { return data; }
        public void setData(java.util.List<JikanAnime> data) { this.data = data; }
    }
    
    public static class JikanAnime {
        private Integer mal_id;
        private String title;
        private String title_english;
        private String title_japanese;
        private java.util.List<String> title_synonyms;
        private String synopsis;
        private JikanImages images;
        
        // Getters and Setters
        public Integer getMal_id() { return mal_id; }
        public void setMal_id(Integer mal_id) { this.mal_id = mal_id; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getTitle_english() { return title_english; }
        public void setTitle_english(String title_english) { this.title_english = title_english; }
        
        public String getTitle_japanese() { return title_japanese; }
        public void setTitle_japanese(String title_japanese) { this.title_japanese = title_japanese; }
        
        public java.util.List<String> getTitle_synonyms() { return title_synonyms; }
        public void setTitle_synonyms(java.util.List<String> title_synonyms) { this.title_synonyms = title_synonyms; }
        
        public String getSynopsis() { return synopsis; }
        public void setSynopsis(String synopsis) { this.synopsis = synopsis; }
        
        public JikanImages getImages() { return images; }
        public void setImages(JikanImages images) { this.images = images; }
    }
    
    public static class JikanImages {
        private JikanImageFormat jpg;
        private JikanImageFormat webp;
        
        public JikanImageFormat getJpg() { return jpg; }
        public void setJpg(JikanImageFormat jpg) { this.jpg = jpg; }
        
        public JikanImageFormat getWebp() { return webp; }
        public void setWebp(JikanImageFormat webp) { this.webp = webp; }
    }
    
    public static class JikanImageFormat {
        private String image_url;
        private String small_image_url;
        private String large_image_url;
        
        public String getImage_url() { return image_url; }
        public void setImage_url(String image_url) { this.image_url = image_url; }
        
        public String getSmall_image_url() { return small_image_url; }
        public void setSmall_image_url(String small_image_url) { this.small_image_url = small_image_url; }
        
        public String getLarge_image_url() { return large_image_url; }
        public void setLarge_image_url(String large_image_url) { this.large_image_url = large_image_url; }
    }
}