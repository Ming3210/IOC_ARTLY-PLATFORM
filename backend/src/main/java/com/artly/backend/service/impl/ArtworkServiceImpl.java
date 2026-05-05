package com.artly.backend.service.impl;

import com.artly.backend.model.dto.request.ArtworkDTO;
import com.artly.backend.model.dto.response.ArtworkPageResponse;
import com.artly.backend.model.dto.response.ArtworkResponse;
import com.artly.backend.model.dto.response.AuthorInfo;
import com.artly.backend.model.entity.Artwork;
import com.artly.backend.repository.ArtworkRepository;
import com.artly.backend.service.ArtworkService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ArtworkServiceImpl implements ArtworkService {

    private final ArtworkRepository artworkRepository;

    @Override
    public Optional<ArtworkResponse> getArtworkById(Long id) {
        return artworkRepository.findById(id).map(artwork -> {
            // Map Author Info
            AuthorInfo authorInfo = AuthorInfo.builder()
                    .id(artwork.getAuthor().getId())
                    .username(artwork.getAuthor().getUsername())
                    .displayName(artwork.getAuthor().getDisplayName())
                    .avatarUrl(artwork.getAuthor().getAvatarUrl())
                    .build();

            // Map Pages
            List<ArtworkPageResponse> pages = artwork.getPages().stream()
                    .map(page -> ArtworkPageResponse.builder()
                            .id(page.getId())
                            .pageIndex(page.getPageIndex())
                            .artworkUrl(page.getThumbKey()) // Map thumbKey to artworkUrl
                            .width(page.getWidth())
                            .height(page.getHeight())
                            .fileSize(page.getFileSize())
                            .mimeType(page.getMimeType())
                            .build())
                    .collect(Collectors.toList());

            // Build Response
            return ArtworkResponse.builder()
                    .id(artwork.getId())
                    .authorInfo(authorInfo)
                    .categoryId(artwork.getCategory() != null ? artwork.getCategory().getId() : null)
                    .title(artwork.getTitle())
                    .description(artwork.getDescription())
                    .artworkType(artwork.getArtworkType())
                    .ageRating(artwork.getAgeRating())
                    .visibility(artwork.getVisibility())
                    .status(artwork.getStatus())
                    .allowComment(artwork.isAllowComment())
                    .viewCount(artwork.getViewCount())
                    .likeCount(artwork.getLikeCount())
                    .commentCount(artwork.getCommentCount())
                    .bookmarkCount(artwork.getBookmarkCount())
                    .isAiGenerated(artwork.isAiGenerated())
                    .aiPrompt(artwork.getAiPrompt())
                    .aiTool(artwork.getAiTool())
                    .artworkUrl(artwork.getArtworkUrl())
                    .pageCount((int) artwork.getPageCount())
                    .coverPageIdx((int) artwork.getCoverPageIdx())
                    .pages(pages)
                    .createdAt(artwork.getCreatedAt())
                    .build();
        });
    }

    @Override
    public List<ArtworkDTO> getPagePaginated(int currentPage, int pagesize) {
        Pageable pageable = PageRequest.of(currentPage, pagesize);

        Page<Artwork> page = artworkRepository.findAllRandom(pageable);

        return page.getContent().stream().map(artwork -> {
            ArtworkDTO dto = new ArtworkDTO();
            dto.setId(artwork.getId());
            dto.setAuthorInfo(AuthorInfo.builder().id(artwork.getAuthor().getId()).avatarUrl(artwork.getAuthor().getAvatarUrl()).username(artwork.getAuthor().getUsername()).displayName(artwork.getAuthor().getDisplayName()).build());
            dto.setTitle(artwork.getTitle());
            dto.setArtworkType(artwork.getArtworkType());
            dto.setAgeRating(artwork.getAgeRating());
            dto.setAiTool(artwork.getAiTool());
            dto.setAiGenerated(artwork.isAiGenerated());
            dto.setBookmarkCount(artwork.getBookmarkCount());
            dto.setCategoryId(artwork.getCategory().getId());
            dto.setCommentCount(artwork.getCommentCount());
            dto.setDescription(artwork.getDescription());
            dto.setLikeCount(artwork.getLikeCount());
            dto.setViewCount(artwork.getViewCount());
            dto.setAiPrompt(artwork.getAiPrompt());
            dto.setVisibility(artwork.getVisibility());
            dto.setStatus(artwork.getStatus());
            dto.setArtworkUrl(artwork.getArtworkUrl());
            return dto;
        }).toList();
    }
}
