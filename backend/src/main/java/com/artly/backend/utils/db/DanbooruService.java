package com.artly.backend.utils.db;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

// DanbooruService.java — thêm file này vào utils/db/
@Component
public class DanbooruService {

    private final RestTemplate rest = new RestTemplate();

    // Record để map response
    public record DanbooruPost(
            int id,
            String tag_string,        // "fantasy night_sky original ..."
            String tag_string_artist, // "sakura_brush midnight_pen ..."
            String large_file_url,    // URL ảnh full size
            String preview_file_url,  // URL thumbnail nhỏ
            int image_width,
            int image_height,
            int score,
            int fav_count,
            String rating             // "g" = general (all-ages)
    ) {}

    // Lấy list posts all-ages từ Danbooru
    public List<DanbooruPost> fetchPosts(int limit, int page) {
        try {
            String url = "https://danbooru.donmai.us/posts.json"
                    + "?limit=" + limit
                    + "&page=" + page
                    + "&tags=rating:g+order:popular"  // all-ages + popular
                    + "&only=id,tag_string,tag_string_artist,"
                    + "large_file_url,preview_file_url,"
                    + "image_width,image_height,score,fav_count,rating";

            DanbooruPost[] posts = rest.getForObject(url, DanbooruPost[].class);
            if (posts == null) return List.of();

            // Lọc bỏ post không có URL ảnh
            return Arrays.stream(posts)
                    .filter(p -> p.large_file_url() != null
                            && !p.large_file_url().isBlank())
                    .collect(Collectors.toList());

        } catch (Exception e) {
            System.out.println("⚠️  Danbooru API lỗi: " + e.getMessage());
            return List.of(); // fallback về list rỗng
        }
    }

    // Lấy nhiều page → pool ảnh lớn hơn
    public List<DanbooruPost> fetchPostPool(int totalWanted) {
        List<DanbooruPost> pool = new ArrayList<>();
        int page = 1;
        int perPage = Math.min(totalWanted, 100); // Danbooru max 200/request

        while (pool.size() < totalWanted) {
            List<DanbooruPost> batch = fetchPosts(perPage, page++);
            if (batch.isEmpty()) break;
            pool.addAll(batch);

            // Tránh spam API
            try { Thread.sleep(500); } catch (InterruptedException ignored) {}
        }
        return pool;
    }
}