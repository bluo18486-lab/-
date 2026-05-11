package com.example.learningplatform.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/google-books")
public class GoogleBooksController {

    @Autowired
    private RestTemplate restTemplate;

    private static final String GOOGLE_BOOKS_BASE_URL = "https://www.googleapis.com/books/v1";

    // 搜索图书
    @GetMapping("/search")
    public ResponseEntity<?> searchBooks(@RequestParam String q) {
        String url = UriComponentsBuilder.fromHttpUrl(GOOGLE_BOOKS_BASE_URL + "/volumes")
                .queryParam("q", q)
                .queryParam("maxResults", 20)
                .toUriString();
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> result = Map.of(
                "code", 200,
                "data", response.getBody(),
                "message", "success"
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("code", 500, "message", "搜索图书失败: " + e.getMessage()));
        }
    }

    // 获取图书详情
    @GetMapping("/book/{bookId}")
    public ResponseEntity<?> getBookDetail(@PathVariable String bookId) {
        String url = GOOGLE_BOOKS_BASE_URL + "/volumes/" + bookId;
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> result = Map.of(
                "code", 200,
                "data", response.getBody(),
                "message", "success"
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("code", 500, "message", "获取图书详情失败: " + e.getMessage()));
        }
    }

    // 获取图书列表（支持分类、排序等）
    @GetMapping("/volumes")
    public ResponseEntity<?> getVolumes(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String subject,
            @RequestParam(required = false, defaultValue = "20") int maxResults,
            @RequestParam(required = false, defaultValue = "0") int startIndex) {
        
        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl(GOOGLE_BOOKS_BASE_URL + "/volumes");
        
        if (q != null && !q.isEmpty()) {
            builder.queryParam("q", q);
        } else if (subject != null && !subject.isEmpty()) {
            builder.queryParam("q", "subject:" + subject);
        } else {
            builder.queryParam("q", "programming");
        }
        
        builder.queryParam("maxResults", maxResults);
        builder.queryParam("startIndex", startIndex);
        
        String url = builder.toUriString();
        
        try {
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            Map<String, Object> result = Map.of(
                "code", 200,
                "data", response.getBody(),
                "message", "success"
            );
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body(Map.of("code", 500, "message", "获取图书列表失败: " + e.getMessage()));
        }
    }
}
