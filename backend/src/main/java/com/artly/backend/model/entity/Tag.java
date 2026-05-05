package com.artly.backend.model.entity;

import com.artly.backend.utils.enums.TagCat;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tags")
@Getter
@Setter
public class Tag extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "tag_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_tag_id")
    private Tag parentTag;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "name_vi", length = 100)
    private String nameVi;

    @Column(name = "name_en", length = 100)
    private String nameEn;

    @Column(name = "name_ja", length = 100)
    private String nameJa;

    @Enumerated(EnumType.STRING)
    @Column(name = "tag_category", nullable = false)
    private TagCat tagCategory = TagCat.GENERAL;

    @Column(name = "artwork_count", nullable = false)
    private int artworkCount = 0;

    @Column(name = "is_locked", nullable = false)
    private boolean isLocked = false;
}
