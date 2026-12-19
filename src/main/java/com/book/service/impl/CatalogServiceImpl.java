package com.book.service.impl;

import com.book.common.pagination.Pageables;
import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.CookBookDetailResponse;
import com.book.dto.cookbook.CookBookSummaryResponse;
import com.book.dto.cookbook.RecipeIngredientsResponse;
import com.book.dto.review.ReviewRequest;
import com.book.dto.review.ReviewResponse;
import com.book.exception.InvalidStateException;
import com.book.exception.ResourceNotFoundException;
import com.book.mapper.CookBookMapper;
import com.book.pdf.PdfWatermarkService;
import com.book.model.domain.*;
import com.book.repository.CookBookRepository;
import com.book.repository.ReviewRepository;
import com.book.repository.specification.CookBookSpecification;
import com.book.service.CatalogService;
import com.book.storage.FileStorageService;
import com.book.storage.StoredFile;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CatalogServiceImpl implements CatalogService {

    private static final Set<String> BOOK_SORT_FIELDS = Set.of("createdAt", "title", "price");
    private static final Sort BOOK_DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");
    private static final Set<String> REVIEW_SORT_FIELDS = Set.of("createdAt", "rating");
    private static final Sort REVIEW_DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final CookBookRepository cookBookRepository;
    private final ReviewRepository reviewRepository;
    private final FileStorageService storage;
    private final CookBookMapper mapper;
    private final PdfWatermarkService watermarkService;

    @Override
    public PageResponse<CookBookSummaryResponse> search(String search, Cuisine cuisine, Pageable pageable) {
        Specification<CookBook> spec = Specification.where(CookBookSpecification.hasStatus(CookBookStatus.PUBLISHED))
                .and(CookBookSpecification.matches(search))
                .and(CookBookSpecification.hasCuisine(cuisine));
        return PageResponse.from(cookBookRepository
                .findAll(spec, Pageables.sanitize(pageable, BOOK_SORT_FIELDS, BOOK_DEFAULT_SORT))
                .map(mapper::toSummary));
    }

    @Override
    public CookBookDetailResponse getById(UUID id, User viewer) {
        CookBook book = findViewable(id, viewer);
        return mapper.toDetail(book, isOwner(book, viewer));
    }

    @Override
    public StoredFile loadCover(UUID id, User viewer) {
        return storage.load(findViewable(id, viewer).getCoverPath());
    }

    @Override
    public StoredFile loadStepImage(UUID id, UUID stepId, User viewer) {
        return storage.load(findViewable(id, viewer).getSteps().stream()
                .filter(step -> step.getId().equals(stepId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Étape introuvable."))
                .getImagePath());
    }

    @Override
    public DownloadedPdf downloadPdf(UUID id, User viewer) {
        CookBook book = findViewable(id, viewer);
        byte[] pdf = storage.readBytes(book.getPdfPath());
        if (book.isDrmProtected() && !isOwner(book, viewer)) {
            pdf = watermarkService.stamp(pdf, viewer.getFullName(), viewer.getEmail());
        }
        String name = book.getPdfOriginalName() != null ? book.getPdfOriginalName() : "cookbook.pdf";
        return new DownloadedPdf(pdf, name);
    }

    @Override
    public List<RecipeIngredientsResponse> pantryIndex() {
        return cookBookRepository.findAllWithStepsByStatus(CookBookStatus.PUBLISHED).stream()
                .map(mapper::toRecipeIngredients)
                .toList();
    }

    @Override
    public PageResponse<ReviewResponse> getReviews(UUID id, Pageable pageable, User viewer) {
        findViewable(id, viewer);
        return PageResponse.from(reviewRepository
                .findByCookBookId(id, Pageables.sanitize(pageable, REVIEW_SORT_FIELDS, REVIEW_DEFAULT_SORT))
                .map(review -> toResponse(review, viewer)));
    }

    @Override
    public Optional<ReviewResponse> getMyReview(UUID id, User viewer) {
        findViewable(id, viewer);
        return reviewRepository.findByCookBookIdAndUserId(id, viewer.getId()).map(r -> toResponse(r, viewer));
    }

    /** Crée l'avis du lecteur ou le met à jour s'il existe déjà (un seul avis par lecteur). */
    @Override
    @Transactional
    public ReviewResponse saveMyReview(UUID id, ReviewRequest request, User viewer) {
        CookBook book = findViewable(id, viewer);
        if (isOwner(book, viewer)) {
            throw new InvalidStateException("Vous ne pouvez pas noter votre propre cookbook.");
        }
        if (book.getStatus() != CookBookStatus.PUBLISHED) {
            throw new InvalidStateException("Ce cookbook n'est pas encore publié.");
        }

        Review review = reviewRepository.findByCookBookIdAndUserId(id, viewer.getId()).orElseGet(() -> {
            Review created = new Review();
            created.setCookBook(book);
            created.setUser(viewer);
            return created;
        });
        review.setRating(request.rating());
        review.setComment(StringUtils.hasText(request.comment()) ? request.comment().trim() : null);
        return toResponse(reviewRepository.save(review), viewer);
    }

    // ------------------------------------------------------------------

    /** Publié => visible par tous ; brouillon => visible uniquement par son auteur. Sinon 404. */
    private CookBook findViewable(UUID id, User viewer) {
        return cookBookRepository.findById(id)
                .filter(book -> book.getStatus() == CookBookStatus.PUBLISHED || isOwner(book, viewer))
                .orElseThrow(() -> new ResourceNotFoundException("Cookbook introuvable."));
    }

    private static boolean isOwner(CookBook book, User viewer) {
        return viewer != null && book.getOwner().getId().equals(viewer.getId());
    }

    private static ReviewResponse toResponse(Review review, User viewer) {
        return new ReviewResponse(
                review.getId(),
                review.getRating(),
                review.getComment(),
                review.getUser().getFullName(),
                review.getUser().getId().equals(viewer.getId()),
                review.getCreatedAt(),
                review.getUpdatedAt()
        );
    }
}
