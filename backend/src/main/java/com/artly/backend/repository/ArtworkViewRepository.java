package com.artly.backend.repository;

import com.artly.backend.model.entity.ArtworkView;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkViewRepository extends JpaRepository<ArtworkView,Long> {
}
