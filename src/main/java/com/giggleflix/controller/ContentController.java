package com.giggleflix.controller;

import com.giggleflix.dto.ContentRequest;
import com.giggleflix.dto.ContentResponse;
import com.giggleflix.model.Content.Genre;
import com.giggleflix.service.ContentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/content")
@RequiredArgsConstructor
@Tag(name = "Content", description = "Browse, upload, and manage streaming content")
public class ContentController {

    private final ContentService contentService;

    // ── Public endpoints ──────────────────────────────────────────────────────

    @GetMapping
    @Operation(summary = "Browse all active content (paginated)")
    public ResponseEntity<Page<ContentResponse>> getAllContent(Pageable pageable) {
        return ResponseEntity.ok(contentService.getAllContent(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get content details by ID")
    public ResponseEntity<ContentResponse> getContentById(@PathVariable Long id) {
        return ResponseEntity.ok(contentService.getContentById(id));
    }

    @GetMapping("/genre/{genre}")
    @Operation(summary = "Filter content by genre")
    public ResponseEntity<Page<ContentResponse>> getByGenre(
            @PathVariable Genre genre, Pageable pageable) {
        return ResponseEntity.ok(contentService.getByGenre(genre, pageable));
    }

    @GetMapping("/search")
    @Operation(summary = "Search content by title keyword")
    public ResponseEntity<Page<ContentResponse>> searchContent(
            @RequestParam String keyword, Pageable pageable) {
        return ResponseEntity.ok(contentService.search(keyword, pageable));
    }

    // ── Authenticated endpoints ───────────────────────────────────────────────

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'CREATOR')")
    @Operation(summary = "Upload new content", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ContentResponse> createContent(@Valid @RequestBody ContentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(contentService.createContent(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'CREATOR')")
    @Operation(summary = "Update content metadata", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<ContentResponse> updateContent(
            @PathVariable Long id, @Valid @RequestBody ContentRequest request) {
        return ResponseEntity.ok(contentService.updateContent(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove content (soft delete)", security = @SecurityRequirement(name = "bearerAuth"))
    public ResponseEntity<Void> deleteContent(@PathVariable Long id) {
        contentService.deleteContent(id);
        return ResponseEntity.noContent().build();
    }
}
