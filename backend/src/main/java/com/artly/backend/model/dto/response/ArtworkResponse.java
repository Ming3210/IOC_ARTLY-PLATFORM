package com.artly.backend.model.dto.response;

import com.artly.backend.utils.enums.AgeRating;
import com.artly.backend.utils.enums.ArtworkStatus;
import com.artly.backend.utils.enums.ArtworkType;
import com.artly.backend.utils.enums.Visibility;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class ArtworkResponse {
    private Long id;
    
    @JsonProperty("author_info")
    private AuthorInfo authorInfo;
    
    private Integer categoryId;
    private String title;
    private String description;
    
    @JsonProperty("artwork_type")
    private ArtworkType artworkType;
    
    @JsonProperty("age_rating")
    private AgeRating ageRating;
    
    private Visibility visibility;
    private ArtworkStatus status;
    
    @JsonProperty("allow_comment")
    private boolean allowComment;
    
    @JsonProperty("view_count")
    private long viewCount;
    
    @JsonProperty("like_count")
    private long likeCount;
    
    @JsonProperty("comment_count")
    private long commentCount;
    
    @JsonProperty("bookmark_count")
    private long bookmarkCount;
    
    @JsonProperty("ai_generated")
    private boolean isAiGenerated;
    
    @JsonProperty("ai_prompt")
    private String aiPrompt;
    
    @JsonProperty("ai_tool")
    private String aiTool;
    
    @JsonProperty("artwork_url")
    private String artworkUrl;

    @JsonProperty("page_count")
    private Integer pageCount;

    @JsonProperty("cover_page_idx")
    private Integer coverPageIdx;
    
    private List<ArtworkPageResponse> pages;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;
}
