package com.artly.backend.controller;

import com.artly.backend.model.dto.request.ArtworkDTO;
import com.artly.backend.model.dto.response.APIResponse;
import com.artly.backend.model.dto.response.ArtworkResponse;
import com.artly.backend.service.ArtworkService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/artworks")
@RequiredArgsConstructor
public class ArtworkController {

    private final ArtworkService artworkService;

    @GetMapping("/{id}")
    public ResponseEntity<APIResponse<ArtworkResponse>> getArtwork(@PathVariable Long id) {
        return artworkService.getArtworkById(id)
                .map(artwork -> ResponseEntity.ok(new APIResponse<>(true, "Lấy dữ liệu thành công", artwork, HttpStatus.OK, LocalDateTime.now())))
                .orElse(ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new APIResponse<>(false, "Không tìm thấy tác phẩm", null, HttpStatus.NOT_FOUND, LocalDateTime.now())));
    }

    @GetMapping
    private ResponseEntity<APIResponse<List<ArtworkDTO>>> getPaginatedArtwork(@RequestParam int currentPage, int pagesize){
        return new ResponseEntity<>(new APIResponse<>(true, "Lấy dữ liệu thành công", artworkService.getPagePaginated(currentPage, pagesize), HttpStatus.OK, LocalDateTime.now()), HttpStatus.OK);

    }
}
