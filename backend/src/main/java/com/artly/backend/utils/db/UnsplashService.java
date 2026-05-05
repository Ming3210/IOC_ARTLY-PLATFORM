package com.artly.backend.utils.db;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class UnsplashService {

    private final RestTemplate rest = new RestTemplate();

    @Value("${unsplash.access-key}")
    private String accessKey;

    public record UnsplashPhoto(
            String id,
            UnsplashUrls urls,
            UnsplashUser user,
            int likes,
            int width,
            int height,
            String description,
            String alt_description
    ) {}

    public record UnsplashUrls(String full, String regular, String small, String thumb) {}
    public record UnsplashUser(String name, String username) {}

    // ── Search queries theo thể loại artwork ──────────────────────────────
    private static final List<String> SEARCH_QUERIES = List.of(
            "fantasy digital art",
            "cyberpunk city night",
            "sci-fi concept art",
            "portrait character illustration",
            "landscape environment art",
            "street urban photography",
            "metro",
            "knight",
            "fantasy game",
            "modern cyberpunk",
            "pixel art retro"
    );

    // ── Topics ID của Unsplash (dùng song song) ────────────────────────────
    private static final List<String> TOPIC_IDS = List.of(
            "bo8jQKTaE0Y",  // arts & culture
            "M8jVbLbTRws",  // architecture & interiors
            "Fzo3zuOHN6w",  // people
            "iUIsnVtjB0Y",  // street photography
            "xjPR4hlkBGA"   // film
    );

    // ── Fetch bằng search query ────────────────────────────────────────────
    public List<UnsplashPhoto> fetchByQuery(String query, int perPage) {
        try {
            String url = "https://api.unsplash.com/search/photos"
                    + "?query=" + URLEncoder.encode(query, StandardCharsets.UTF_8)
                    + "&per_page=" + Math.min(perPage, 30)
                    + "&order_by=relevant"
                    + "&client_id=" + accessKey;

            // Search trả về { results: [...] } khác với random
            SearchResponse resp = rest.getForObject(url, SearchResponse.class);
            return resp != null && resp.results() != null
                    ? resp.results().stream()
                    .filter(p -> p.urls() != null
                            && p.urls().regular() != null
                            && !p.urls().regular().isBlank())
                    .collect(Collectors.toList())
                    : List.of();
        } catch (Exception e) {
            System.out.println("⚠️ Unsplash search lỗi [" + query + "]: " + e.getMessage());
            return List.of();
        }
    }

    public record SearchResponse(List<UnsplashPhoto> results, int total) {}

    // ── Fetch bằng topic ───────────────────────────────────────────────────
    public List<UnsplashPhoto> fetchByTopic(String topicId, int perPage) {
        try {
            String url = "https://api.unsplash.com/topics/" + topicId + "/photos"
                    + "?per_page=" + Math.min(perPage, 30)
                    + "&order_by=popular"
                    + "&client_id=" + accessKey;

            UnsplashPhoto[] photos = rest.getForObject(url, UnsplashPhoto[].class);
            return photos != null
                    ? Arrays.stream(photos)
                    .filter(p -> p.urls() != null
                            && p.urls().regular() != null
                            && !p.urls().regular().isBlank())
                    .collect(Collectors.toList())
                    : List.of();

        } catch (Exception e) {
            System.out.println("⚠️ Unsplash topic lỗi [" + topicId + "]: " + e.getMessage());
            return List.of();
        }
    }

    // ── Pool tổng hợp: xen kẽ query + topic ───────────────────────────────
    public List<UnsplashPhoto> fetchPhotoPool(int totalWanted) {
        List<UnsplashPhoto> pool = new ArrayList<>();
        Random random = new Random();

        // 60% từ search queries (đa thể loại, sát với artwork hơn)
        int fromQuery = (int)(totalWanted * 0.6);
        int perQuery  = Math.max(1, fromQuery / SEARCH_QUERIES.size());

        for (String query : SEARCH_QUERIES) {
            if (pool.size() >= fromQuery) break;
            pool.addAll(fetchByQuery(query, perQuery));
            sleep(300);
        }

        // 40% từ topics (ảnh chất lượng cao của Unsplash)
        int fromTopic = totalWanted - pool.size();
        int perTopic  = Math.max(1, fromTopic / TOPIC_IDS.size());

        for (String topicId : TOPIC_IDS) {
            if (pool.size() >= totalWanted) break;
            pool.addAll(fetchByTopic(topicId, perTopic));
            sleep(300);
        }

        Collections.shuffle(pool);
        return pool.stream().limit(totalWanted).collect(Collectors.toList());
    }

    private void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
    }
}