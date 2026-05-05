package com.artly.backend.model.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AuthorInfo {
    private Long id;
    private String username;
    private String displayName;
    private String avatarUrl;
}
