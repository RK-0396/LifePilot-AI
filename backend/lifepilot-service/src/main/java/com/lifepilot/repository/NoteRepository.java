package com.lifepilot.repository;

import com.lifepilot.entity.Note;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Limit;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NoteRepository extends JpaRepository<Note, UUID> {

    Optional<Note> findByIdAndUserId(UUID id, UUID userId);

    List<Note> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<Note> findByUserIdOrderByCreatedAtDesc(UUID userId, Limit limit);

    @Query("""
            SELECT n FROM Note n
            WHERE n.userId = :userId
              AND (LOWER(COALESCE(n.title, '')) LIKE LOWER(CONCAT('%', :query, '%'))
                   OR LOWER(n.content) LIKE LOWER(CONCAT('%', :query, '%')))
            ORDER BY n.createdAt DESC
            """)
    List<Note> search(@Param("userId") UUID userId, @Param("query") String query);
}
