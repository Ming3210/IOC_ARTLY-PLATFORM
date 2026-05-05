package com.artly.backend.repository;

import com.artly.backend.model.entity.ArtworkLike;
import com.artly.backend.model.entity.ArtworkLikeId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkLikeRepository extends JpaRepository<ArtworkLike, ArtworkLikeId> {
}
