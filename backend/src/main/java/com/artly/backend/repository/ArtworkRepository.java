package com.artly.backend.repository;

import com.artly.backend.model.entity.Artwork;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface ArtworkRepository extends JpaRepository<Artwork, Long> {
    @Query(value = "SELECT * FROM artworks ORDER BY RANDOM()", nativeQuery = true)
    Page<Artwork> findAllRandom(Pageable pageable);
}
