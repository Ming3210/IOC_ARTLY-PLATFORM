package com.artly.backend.utils.db;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Component
public class ArtworkImageService {

    @Autowired
    DanbooruService danbooruService;
    @Autowired UnsplashService unsplashService;

    public record NormalizedPost(
            String id,
            String largeUrl,
            String thumbUrl,
            int width,
            int height,
            int likeCount,
            String tagString,
            String artistName,
            String source  // "danbooru" | "unsplash"
    ) {}

    // 75% Unsplash, 25% Danbooru
    public List<NormalizedPost> fetchPool(int totalWanted) {
        int unsplashCount = (int)(totalWanted * 0.85);
        int danbooruCount = totalWanted - unsplashCount;

        List<NormalizedPost> pool = new ArrayList<>();

        // --- Unsplash ---
        unsplashService.fetchPhotoPool(unsplashCount).stream()
                .filter(p -> p.urls() != null && p.urls().regular() != null)  // ← thêm dòng này
                .map(p -> new NormalizedPost(
                        p.id(),
                        p.urls().regular(),
                        p.urls().thumb() != null ? p.urls().thumb() : p.urls().small(),  // fallback thumb → small
                        p.width(),
                        p.height(),
                        p.likes(),
                        "illustration digital-art",
                        p.user() != null ? p.user().name() : "Unknown",  // null-safe user
                        "unsplash"
                ))
                .forEach(pool::add);

        // --- Danbooru ---
        danbooruService.fetchPostPool(danbooruCount).stream()
                .map(p -> new NormalizedPost(
                        String.valueOf(p.id()),
                        p.large_file_url(),
                        p.preview_file_url() != null ? p.preview_file_url() : p.large_file_url(),
                        p.image_width(),
                        p.image_height(),
                        p.fav_count(),
                        p.tag_string(),
                        p.tag_string_artist(),
                        "danbooru"
                ))
                .forEach(pool::add);

        Collections.shuffle(pool);  // trộn lẫn 2 nguồn
        return pool;
    }
}