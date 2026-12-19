package com.book.controller;

import com.book.common.response.StandardResponse;
import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.CookBookDetailResponse;
import com.book.dto.cookbook.CookBookSummaryResponse;
import com.book.dto.cookbook.RecipeIngredientsResponse;
import com.book.dto.review.ReviewRequest;
import com.book.dto.review.ReviewResponse;
import com.book.model.domain.Cuisine;
import com.book.model.domain.User;
import com.book.service.CatalogService;
import com.book.storage.StoredFile;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.WebRequest;

import java.util.List;
import java.util.UUID;

/** API lecteur : cookbooks publiés (accès libre pour tout utilisateur connecté) et avis. */
@RestController
@RequestMapping("/api/v1/catalog")
@RequiredArgsConstructor
public class CatalogController {

    private final CatalogService catalogService;

    @GetMapping
    public ResponseEntity<StandardResponse<PageResponse<CookBookSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Cuisine cuisine,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(ok(catalogService.search(search, cuisine, pageable)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StandardResponse<CookBookDetailResponse>> getById(
            @PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(catalogService.getById(id, currentUser)));
    }

    @GetMapping("/{id}/cover")
    public ResponseEntity<Resource> cover(@PathVariable UUID id, @AuthenticationPrincipal User currentUser,
                                          WebRequest webRequest) {
        return FileResponses.inline(catalogService.loadCover(id, currentUser), webRequest);
    }

    @GetMapping("/{id}/steps/{stepId}/image")
    public ResponseEntity<Resource> stepImage(@PathVariable UUID id, @PathVariable UUID stepId,
                                              @AuthenticationPrincipal User currentUser, WebRequest webRequest) {
        return FileResponses.inline(catalogService.loadStepImage(id, stepId, currentUser), webRequest);
    }

    /** Téléchargement du PDF par un lecteur (filigrané à son nom si le DRM est activé). */
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        CatalogService.DownloadedPdf pdf = catalogService.downloadPdf(id, currentUser);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(pdf.fileName()).build().toString())
                .cacheControl(CacheControl.noStore())
                .body(pdf.content());
    }

    /** Index des ingrédients des cookbooks publiés (Kitchen Intelligence). */
    @GetMapping("/pantry-index")
    public ResponseEntity<StandardResponse<List<RecipeIngredientsResponse>>> pantryIndex() {
        return ResponseEntity.ok(ok(catalogService.pantryIndex()));
    }

    // ---------- Avis ----------

    @GetMapping("/{id}/reviews")
    public ResponseEntity<StandardResponse<PageResponse<ReviewResponse>>> reviews(
            @PathVariable UUID id,
            @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(catalogService.getReviews(id, pageable, currentUser)));
    }

    /** Avis de l'utilisateur connecté ; data = null s'il n'a pas encore noté ce cookbook. */
    @GetMapping("/{id}/reviews/me")
    public ResponseEntity<StandardResponse<ReviewResponse>> myReview(
            @PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(catalogService.getMyReview(id, currentUser).orElse(null)));
    }

    /** Crée ou remplace l'avis de l'utilisateur connecté (idempotent => PUT). */
    @PutMapping("/{id}/reviews/me")
    public ResponseEntity<StandardResponse<ReviewResponse>> saveMyReview(
            @PathVariable UUID id,
            @Valid @RequestBody ReviewRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(new StandardResponse<>(
                catalogService.saveMyReview(id, request, currentUser), true, "Merci pour votre avis !", null, HttpStatus.OK));
    }

    // ------------------------------------------------------------------

    private static <T> StandardResponse<T> ok(T data) {
        return new StandardResponse<>(data, true, "OK", null, HttpStatus.OK);
    }
}
