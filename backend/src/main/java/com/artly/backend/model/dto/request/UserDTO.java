package com.artly.backend.model.dto.request;

import com.artly.backend.utils.enums.UserRole;
import com.artly.backend.utils.enums.UserStatus;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String username;
    private String email;
    private String displayName;
    private String bio;
    private String avatarUrl;
    private String bannerUrl;
    private String websiteUrl;
    private String twitterHandle;
    private UserRole role;
    private UserStatus status;
    private boolean emailVerified;
    private boolean premium;
    private int totalArtworks;
    private int totalFollowers;
    private int totalFollowing;
    private long totalLikesRcv;
}
