package com.book.service;

import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.CookBookDetailResponse;
import com.book.dto.cookbook.CookBookSummaryResponse;
import com.book.dto.review.ReviewRequest;
import com.book.dto.review.ReviewResponse;
import com.book.model.domain.Cuisine;
import com.book.model.domain.User;
import com.book.storage.StoredFile;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Côté lecteur : consultation des cookbooks PUBLIÉS (accès libre pour tout utilisateur connecté)
 * et gestion des avis. L'auteur peut aussi consulter son propre brouillon (prévisualisation).
 */
public interface CatalogService {

    PageResponse<CookBookSummaryResponse> search(String search, Cuisine cuisine, Pageable pageable);

    CookBookDetailResponse getById(UUID id, User viewer);

    StoredFile loadCover(UUID id, User viewer);

    StoredFile loadStepImage(UUID id, UUID stepId, User viewer);

    PageResponse<ReviewResponse> getReviews(UUID id, Pageable pageable, User viewer);

    Optional<ReviewResponse> getMyReview(UUID id, User viewer);

    ReviewResponse saveMyReview(UUID id, ReviewRequest request, User viewer);
}
