package com.animeguess.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Service
public class AniListChineseService {
    
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final String anilistChineseApi = "https://trace.moe/anilist/";
    
    public AniListChineseService(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.objectMapper = new ObjectMapper();
    }
    
    /**
     * 通過動漫標題搜尋對應的中文標題
     */
    public List<String> getChineseTitles(String title) {
        List<String> chineseTitles = new ArrayList<>();
        
        try {
            // 建立 GraphQL 查詢
            String query = buildGraphQLQuery(title);
            
            // 設定請求標頭
            Map<String, String> headers = new HashMap<>();
            headers.put("Content-Type", "application/json");
            headers.put("Accept", "application/json");
            
            // 建立請求體
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("query", query);
            
            // 發送請求到 AniList Chinese API
            org.springframework.http.HttpHeaders httpHeaders = new org.springframework.http.HttpHeaders();
            httpHeaders.set("Content-Type", "application/json");
            httpHeaders.set("Accept", "application/json");
            
            org.springframework.http.HttpEntity<Map<String, Object>> entity = 
                new org.springframework.http.HttpEntity<>(requestBody, httpHeaders);
            
            org.springframework.http.ResponseEntity<String> response = restTemplate.postForEntity(
                anilistChineseApi, entity, String.class);
            
            if (response.getStatusCode().is2xxSuccessful()) {
                chineseTitles = parseChineseTitles(response.getBody());
            }
            
        } catch (Exception e) {
            System.err.println("Failed to fetch Chinese titles from AniList: " + e.getMessage());
        }
        
        return chineseTitles;
    }
    
    /**
     * 建立 GraphQL 查詢字串
     */
    private String buildGraphQLQuery(String title) {
        // 清理標題中的特殊字元
        String cleanTitle = title.replace("\"", "\\\"").replace("'", "\\'");
        
        return String.format(
            "query { " +
            "Page(page: 1, perPage: 3) { " +
            "media(search: \"%s\", type: ANIME) { " +
            "id " +
            "title { " +
            "romaji " +
            "english " +
            "native " +
            "} " +
            "synonyms " +
            "} " +
            "} " +
            "}", 
            cleanTitle
        );
    }
    
    /**
     * 解析 API 回應，提取中文標題
     */
    private List<String> parseChineseTitles(String responseBody) {
        List<String> chineseTitles = new ArrayList<>();
        
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode media = root.path("data").path("Page").path("media");
            
            if (media.isArray() && media.size() > 0) {
                // 取第一個匹配結果
                JsonNode anime = media.get(0);
                
                // 檢查 synonyms 陣列中的中文標題
                JsonNode synonyms = anime.path("synonyms");
                if (synonyms.isArray()) {
                    for (JsonNode synonym : synonyms) {
                        String title = synonym.asText();
                        if (containsChinese(title)) {
                            chineseTitles.add(title);
                        }
                    }
                }
                
                // 檢查 native 標題是否為中文
                String nativeTitle = anime.path("title").path("native").asText();
                if (containsChinese(nativeTitle)) {
                    chineseTitles.add(nativeTitle);
                }
            }
            
        } catch (Exception e) {
            System.err.println("Failed to parse Chinese titles: " + e.getMessage());
        }
        
        return chineseTitles;
    }
    
    /**
     * 檢查字串是否包含中文字符
     */
    private boolean containsChinese(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        
        // 檢查是否包含中文字符（包括繁體和簡體）
        return text.matches(".*[\\u4e00-\\u9fff]+.*");
    }
}