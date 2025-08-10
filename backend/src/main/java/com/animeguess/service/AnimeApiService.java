package com.animeguess.service;

import com.animeguess.model.AnimeInfo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Random;

@Service
public class AnimeApiService {
    
    private final RestTemplate restTemplate;
    private final Random random = new Random();
    
    @Value("${anime.api.waifu-im}")
    private String waifuImApi;
    
    @Value("${anime.api.jikan}")
    private String jikanApi;
    
    public AnimeApiService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }
    
    public AnimeInfo getRandomAnimeImage() {
        try {
            // 使用 Waifu.im API 獲取隨機圖片
            String waifuUrl = waifuImApi + "/search?included_tags=waifu&height=>=400&width=>=400";
            // 這裡需要根據實際 API 回應格式調整
            
            // 暫時使用模擬數據
            String[] mockTitles = {
                "Attack on Titan", "Demon Slayer", "One Piece", "Naruto", 
                "Dragon Ball", "My Hero Academia", "Jujutsu Kaisen", "Chainsaw Man"
            };
            String[] mockImages = {
                "https://example.com/anime1.jpg",
                "https://example.com/anime2.jpg",
                "https://example.com/anime3.jpg"
            };
            
            String randomTitle = mockTitles[random.nextInt(mockTitles.length)];
            String randomImage = mockImages[random.nextInt(mockImages.length)];
            
            return new AnimeInfo(randomTitle, randomImage, "Mock anime description");
            
        } catch (Exception e) {
            // 錯誤處理：返回預設值
            return new AnimeInfo("Unknown Anime", "default.jpg", "Failed to fetch anime info");
        }
    }
    
    public AnimeInfo getAnimeByTitle(String title) {
        try {
            // 使用 Jikan API 搜尋動漫
            String searchUrl = jikanApi + "/anime?q=" + title + "&limit=1";
            // 這裡需要根據實際 API 回應格式調整
            
            return new AnimeInfo(title, "search_result.jpg", "Search result");
            
        } catch (Exception e) {
            return null;
        }
    }
}