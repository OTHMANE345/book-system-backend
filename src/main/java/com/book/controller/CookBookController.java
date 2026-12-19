package com.book.controller;

import com.book.common.response.StandardResponse;
import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.*;
import com.book.model.domain.CookBookStatus;
import com.book.model.domain.Cuisine;
import com.book.model.domain.User;
import com.book.service.CookBookService;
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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cookbooks")
@RequiredArgsConstructor
public class CookBookController {

    private final CookBookService cookBookService;

    /**
     * Création (multipart) :
     *  - "data"  : JSON {@link CreateCookBookRequest}
     *  - "pdf"   : fichier PDF (obligatoire)
     *  - "cover" : image de couverture (optionnelle)
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StandardResponse<CookBookDetailResponse>> create(
            @Valid @RequestPart("data") CreateCookBookRequest request,
            @RequestPart("pdf") MultipartFile pdf,
            @RequestPart(value = "cover", required = false) MultipartFile cover,
            @AuthenticationPrincipal User currentUser) {

        CookBookDetailResponse created = cookBookService.create(request, pdf, cover, currentUser);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location)
                .body(ok(created, "Cookbook créé avec succès.", HttpStatus.CREATED));
    }

    /** Ex : GET /api/v1/cookbooks?search=pasta&cuisine=ITALIAN&status=DRAFT&page=0&size=12&sort=createdAt,desc */
    @GetMapping
    public ResponseEntity<StandardResponse<PageResponse<CookBookSummaryResponse>>> search(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Cuisine cuisine,
            @RequestParam(required = false) CookBookStatus status,
            @PageableDefault(size = 12, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable,
            @AuthenticationPrincipal User currentUser) {

        return ResponseEntity.ok(ok(
                cookBookService.search(search, cuisine, status, pageable, currentUser), "OK", HttpStatus.OK));
    }

    @GetMapping("/{id}")
    public ResponseEntity<StandardResponse<CookBookDetailResponse>> getById(
            @PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(cookBookService.getById(id, currentUser), "OK", HttpStatus.OK));
    }

    @PutMapping("/{id}/steps")
    public ResponseEntity<StandardResponse<List<StepResponse>>> replaceSteps(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateStepsRequest request,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(
                cookBookService.replaceSteps(id, request, currentUser), "Étapes enregistrées.", HttpStatus.OK));
    }

    @PostMapping(path = "/{id}/steps/{stepId}/image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StandardResponse<StepResponse>> uploadStepImage(
            @PathVariable UUID id,
            @PathVariable UUID stepId,
            @RequestPart("image") MultipartFile image,
            @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(
                cookBookService.uploadStepImage(id, stepId, image, currentUser), "Image enregistrée.", HttpStatus.OK));
    }

    @DeleteMapping("/{id}/steps/{stepId}/image")
    public ResponseEntity<StandardResponse<StepResponse>> deleteStepImage(
            @PathVariable UUID id, @PathVariable UUID stepId, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(
                cookBookService.deleteStepImage(id, stepId, currentUser), "Image supprimée.", HttpStatus.OK));
    }

    @PostMapping("/{id}/publish")
    public ResponseEntity<StandardResponse<CookBookDetailResponse>> publish(
            @PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        return ResponseEntity.ok(ok(cookBookService.publish(id, currentUser), "Cookbook publié.", HttpStatus.OK));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        cookBookService.delete(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    // ---------- Fichiers (protégés par JWT : le front les charge en Blob) ----------

    @GetMapping("/{id}/cover")
    public ResponseEntity<Resource> cover(@PathVariable UUID id, @AuthenticationPrincipal User currentUser,
                                          WebRequest webRequest) {
        return FileResponses.inline(cookBookService.loadCover(id, currentUser), webRequest);
    }

    @GetMapping("/{id}/steps/{stepId}/image")
    public ResponseEntity<Resource> stepImage(
            @PathVariable UUID id, @PathVariable UUID stepId, @AuthenticationPrincipal User currentUser,
            WebRequest webRequest) {
        return FileResponses.inline(cookBookService.loadStepImage(id, stepId, currentUser), webRequest);
    }

    @GetMapping("/{id}/pdf")
    public ResponseEntity<Resource> pdf(@PathVariable UUID id, @AuthenticationPrincipal User currentUser) {
        CookBookDetailResponse book = cookBookService.getById(id, currentUser);
        StoredFile file = cookBookService.loadPdf(id, currentUser);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .contentLength(file.size())
                .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                        .filename(book.pdfFileName() != null ? book.pdfFileName() : "cookbook.pdf")
                        .build().toString())
                .body(file.resource());
    }

    // ------------------------------------------------------------------

    private static <T> StandardResponse<T> ok(T data, String message, HttpStatus status) {
        return new StandardResponse<>(data, true, message, null, status);
    }
}
