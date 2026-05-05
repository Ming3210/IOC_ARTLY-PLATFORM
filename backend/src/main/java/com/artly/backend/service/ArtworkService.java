package com.artly.backend.service;

import com.artly.backend.model.dto.request.ArtworkDTO;
import com.artly.backend.model.dto.response.ArtworkResponse;
import org.springframework.data.domain.Page;

import java.util.List;
import java.util.Optional;

public interface ArtworkService {
    Optional<ArtworkResponse> getArtworkById(Long id);

    List<ArtworkDTO> getPagePaginated(int pagesize, int currentPage);
}
