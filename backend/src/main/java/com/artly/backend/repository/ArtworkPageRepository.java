package com.artly.backend.repository;

import com.artly.backend.model.entity.ArtworkPage;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ArtworkPageRepository extends JpaRepository<ArtworkPage, Long> {
}
