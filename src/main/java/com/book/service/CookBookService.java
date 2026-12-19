package com.book.service;

import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.*;
import com.book.model.domain.CookBookStatus;
import com.book.model.domain.Cuisine;
import com.book.model.domain.User;
import com.book.storage.StoredFile;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

/** Toutes les opérations sont limitées aux cookbooks de l'utilisateur {@code owner}. */
public interface CookBookService {

    CookBookDetailResponse create(CreateCookBookRequest request, MultipartFile pdf, MultipartFile cover, User owner);

    PageResponse<CookBookSummaryResponse> search(String search, Cuisine cuisine, CookBookStatus status,
                                                 Pageable pageable, User owner);

    CookBookDetailResponse getById(UUID id, User owner);

    List<StepResponse> replaceSteps(UUID id, UpdateStepsRequest request, User owner);

    StepResponse uploadStepImage(UUID id, UUID stepId, MultipartFile image, User owner);

    StepResponse deleteStepImage(UUID id, UUID stepId, User owner);

    CookBookDetailResponse publish(UUID id, User owner);

    void delete(UUID id, User owner);

    StoredFile loadCover(UUID id, User owner);

    StoredFile loadPdf(UUID id, User owner);

    StoredFile loadStepImage(UUID id, UUID stepId, User owner);
}
