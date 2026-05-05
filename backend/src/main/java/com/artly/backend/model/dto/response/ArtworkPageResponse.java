package com.artly.backend.model.dto.response;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ArtworkPageResponse {
    private Long id;
    private Short pageIndex;
    
    @JsonProperty("artwork_url")
    private String artworkUrl;
    
    private Integer width;
    private Integer height;
    private Long fileSize;
    private String mimeType;
}
