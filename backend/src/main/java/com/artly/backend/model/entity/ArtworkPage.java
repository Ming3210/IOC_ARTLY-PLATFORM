package com.artly.backend.model.entity;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.OffsetDateTime;

@Entity
@Table(name = "artwork_pages")
@Getter
@Setter
// ← XÓA @EntityListeners(AuditingEntityListener.class)
public class ArtworkPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "page_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "artwork_id", nullable = false)
    private Artwork artwork;

    @Column(name = "page_index", nullable = false)
    private Short pageIndex;

    @Column(name = "file_key", nullable = false, length = 500)
    private String fileKey;

    @Column(name = "thumb_key", nullable = false, length = 500)
    private String thumbKey;

    @JsonProperty("artwork_url")
    public String getArtworkUrl() {
        return thumbKey;
    }

    @Column(name = "micro_key", nullable = false, length = 500)
    private String microKey;

    @Column(nullable = false)
    private Integer width;

    @Column(nullable = false)
    private Integer height;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "mime_type", length = 50) // ← bỏ nullable = false
    private String mimeType;

    // ← XÓA @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false,
            columnDefinition = "TIMESTAMP WITH TIME ZONE")
    private OffsetDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = OffsetDateTime.now();
    }
}