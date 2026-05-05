package com.artly.backend.model.entity;

import com.artly.backend.utils.enums.AgeRating;
import com.artly.backend.utils.enums.ArtworkStatus;
import com.artly.backend.utils.enums.ArtworkType;
import com.artly.backend.utils.enums.Visibility;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;

import java.time.OffsetDateTime;


@Table(name = "artworks")
@Getter
@Setter
@SQLDelete(sql = "UPDATE artworks SET deleted_at = NOW() WHERE artwork_id=?")
@SQLRestriction("deleted_at IS NULL")
@Entity
public class Artwork extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "artwork_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "series_id")
    private Series series;

    @Column(name = "series_order")
    private Integer seriesOrder;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "artwork_type", nullable = false)
    private ArtworkType artworkType = ArtworkType.ILLUSTRATION;

    @Enumerated(EnumType.STRING)
    @Column(name = "age_rating", nullable = false)
    private AgeRating ageRating = AgeRating.ALL_AGES;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Visibility visibility = Visibility.PUBLIC;

    @Column(name = "ai_generated", nullable = false)
    private boolean aiGenerated = false;

    @Column(nullable = false)
    private boolean original = true;

    @Column(name = "cover_page_idx", nullable = false)
    private Short coverPageIdx = 0;

    @JsonProperty("artwork_url")
    @Column(name = "artwork_url", length = 500)
    private String artworkUrl ;

    @Column(name = "page_count", nullable = false)
    private Short pageCount = 1;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ArtworkStatus status = ArtworkStatus.ACTIVE;

    @Column(name = "allow_comment", nullable = false)
    private boolean allowComment = true;

    @Column(name = "allow_download", nullable = false)
    private boolean allowDownload = false;

    @Column(name = "view_count", nullable = false)
    private long viewCount = 0;

    @Column(name = "like_count", nullable = false)
    private long likeCount = 0;

    @Column(name = "comment_count", nullable = false)
    private long commentCount = 0;

    @Column(name = "bookmark_count", nullable = false)
    private long bookmarkCount = 0;

    @Column(name = "ai_prompt", columnDefinition = "TEXT")
    private String aiPrompt;

    @Column(name = "ai_tool", length = 100)
    private String aiTool;

    @Column(name = "published_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime publishedAt;

    @Column(name = "deleted_at", columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime deletedAt;

    @OneToMany(mappedBy = "artwork", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private java.util.List<ArtworkPage> pages;
}
