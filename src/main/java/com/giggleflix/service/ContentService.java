package com.giggleflix.service;

import com.giggleflix.dto.ContentRequest;
import com.giggleflix.dto.ContentResponse;
import com.giggleflix.model.Content;
import com.giggleflix.model.Content.ContentStatus;
import com.giggleflix.model.Content.Genre;
import com.giggleflix.model.User;
import com.giggleflix.repository.ContentRepository;
import com.giggleflix.repository.UserRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ContentService {

    private final ContentRepository contentRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<ContentResponse> getAllContent(Pageable pageable) {
        // Only explicit column fetch — avoids SELECT * performance hit
        return contentRepository.findByStatus(ContentStatus.ACTIVE, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public ContentResponse getContentById(Long id) {
        Content content = contentRepository.findByIdAndStatus(id, ContentStatus.ACTIVE)
                .orElseThrow(() -> new EntityNotFoundException("Content not found: " + id));
        return toResponse(content);
    }

    @Transactional(readOnly = true)
    public Page<ContentResponse> getByGenre(Genre genre, Pageable pageable) {
        // Uses composite index: idx_content_genre_created (genre, created_at DESC)
        return contentRepository.findByGenreAndStatus(genre, ContentStatus.ACTIVE, pageable)
                .map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<ContentResponse> search(String keyword, Pageable pageable) {
        return contentRepository
                .findByTitleContainingIgnoreCaseAndStatus(keyword, ContentStatus.ACTIVE, pageable)
                .map(this::toResponse);
    }

    @Transactional
    public ContentResponse createContent(ContentRequest request) {
        User uploader = getCurrentUser();
        Content content = Content.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .genre(request.getGenre())
                .thumbnailUrl(request.getThumbnailUrl())
                .streamUrl(request.getStreamUrl())
                .durationMinutes(request.getDurationMinutes())
                .uploadedBy(uploader)
                .status(ContentStatus.PROCESSING)
                .build();
        return toResponse(contentRepository.save(content));
    }

    @Transactional
    public ContentResponse updateContent(Long id, ContentRequest request) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Content not found: " + id));
        content.setTitle(request.getTitle());
        content.setDescription(request.getDescription());
        content.setGenre(request.getGenre());
        content.setThumbnailUrl(request.getThumbnailUrl());
        content.setStreamUrl(request.getStreamUrl());
        content.setDurationMinutes(request.getDurationMinutes());
        return toResponse(contentRepository.save(content));
    }

    @Transactional
    public void deleteContent(Long id) {
        Content content = contentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Content not found: " + id));
        // Soft delete — preserves data integrity in watch history
        content.setStatus(ContentStatus.DELETED);
        contentRepository.save(content);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private User getCurrentUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new EntityNotFoundException("User not found"));
    }

    private ContentResponse toResponse(Content c) {
        return ContentResponse.builder()
                .id(c.getId())
                .title(c.getTitle())
                .description(c.getDescription())
                .genre(c.getGenre())
                .thumbnailUrl(c.getThumbnailUrl())
                .streamUrl(c.getStreamUrl())
                .durationMinutes(c.getDurationMinutes())
                .status(c.getStatus())
                .uploadedBy(c.getUploadedBy().getFullName())
                .createdAt(c.getCreatedAt())
                .build();
    }
}
