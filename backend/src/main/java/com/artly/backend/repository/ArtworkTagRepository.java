package com.artly.backend.repository;

import com.artly.backend.model.entity.ArtworkTag;
import com.artly.backend.model.entity.ArtworkTagId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkTagRepository extends JpaRepository<ArtworkTag, ArtworkTagId> {
}
