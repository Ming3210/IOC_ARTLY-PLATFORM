package com.artly.backend.model.dto.request;

import com.artly.backend.model.dto.response.AuthorInfo;
import com.artly.backend.utils.enums.AgeRating;
import com.artly.backend.utils.enums.ArtworkStatus;
import com.artly.backend.utils.enums.ArtworkType;
import com.artly.backend.utils.enums.Visibility;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ArtworkDTO {
    private Long id;
    private AuthorInfo authorInfo;
    private Integer categoryId;
    private String title;
    private String description;
    private ArtworkType artworkType;
    private AgeRating ageRating;
    private Visibility visibility;
    private ArtworkStatus status;
    private boolean allowComment;
    private long viewCount;
    private long likeCount;
    private long commentCount;
    private long bookmarkCount;
    private boolean isAiGenerated;
    private String aiPrompt;
    private String aiTool;
    private String artworkUrl;
}
