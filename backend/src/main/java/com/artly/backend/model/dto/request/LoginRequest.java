package com.artly.backend.model.dto.request;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LoginRequest {
    @JsonProperty("usernameOrEmail")
    @NotBlank(message = "Username or email cannot blank")
    private String usernameOrEmail;

    @NotBlank(message = "Password cannot be blank")
    @Size(min = 8, message = "Password has at least 8 characters")
    private String password;
}
