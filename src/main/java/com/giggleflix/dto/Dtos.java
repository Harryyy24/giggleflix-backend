package com.giggleflix.dto;

import com.giggleflix.model.Content.ContentStatus;
import com.giggleflix.model.Content.Genre;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

// ── Auth DTOs ─────────────────────────────────────────────────────────────────

class AuthBase {
    @NotBlank(message = "Email is required")
    public String email;

    @NotBlank(message = "Password is required")
    public String password;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class AuthRequest extends AuthBase {}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RegisterRequest extends AuthBase {
    @NotBlank(message = "Full name is required")
    public String fullName;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class AuthResponse {
    private String accessToken;
    private String refreshToken;
    private String tokenType = "Bearer";
    private long expiresIn;
    private String email;
    private String fullName;
}

// ── Content DTOs ──────────────────────────────────────────────────────────────

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class ContentRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    @NotNull(message = "Genre is required")
    private Genre genre;

    private String thumbnailUrl;
    private String streamUrl;
    private Integer durationMinutes;
}

@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
class ContentResponse {
    private Long id;
    private String title;
    private String description;
    private Genre genre;
    private String thumbnailUrl;
    private String streamUrl;
    private Integer durationMinutes;
    private ContentStatus status;
    private String uploadedBy;
    private LocalDateTime createdAt;
}
