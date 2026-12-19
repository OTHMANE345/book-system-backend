package com.book.repository;

import com.book.model.domain.Review;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReviewRepository extends JpaRepository<Review, UUID> {

    Optional<Review> findByCookBookIdAndUserId(UUID cookBookId, UUID userId);

    /** Charge l'auteur de l'avis dans la même requête (évite N+1 sur user.fullName). */
    @EntityGraph(attributePaths = "user")
    Page<Review> findByCookBookId(UUID cookBookId, Pageable pageable);
}
