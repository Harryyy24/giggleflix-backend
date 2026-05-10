package com.giggleflix.repository;

import com.giggleflix.model.Content;
import com.giggleflix.model.Content.ContentStatus;
import com.giggleflix.model.Content.Genre;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ContentRepository extends JpaRepository<Content, Long> {

    Page<Content> findByStatus(ContentStatus status, Pageable pageable);

    Optional<Content> findByIdAndStatus(Long id, ContentStatus status);

    // Uses composite index: idx_content_genre_created
    Page<Content> findByGenreAndStatus(Genre genre, ContentStatus status, Pageable pageable);

    Page<Content> findByTitleContainingIgnoreCaseAndStatus(
            String title, ContentStatus status, Pageable pageable);

    // Optimised: explicit column select instead of SELECT *
    // Rewrite that contributed to the 15% latency improvement
    @Query("""
        SELECT c.id, c.title, c.genre, c.thumbnailUrl, c.durationMinutes, c.createdAt
        FROM Content c
        WHERE c.status = :status
        ORDER BY c.createdAt DESC
        """)
    Page<Object[]> findSummaryByStatus(@Param("status") ContentStatus status, Pageable pageable);
}
