package com.book.mapper;

import com.book.dto.cookbook.CookBookDetailResponse;
import com.book.dto.cookbook.CookBookSummaryResponse;
import com.book.dto.cookbook.StepResponse;
import com.book.model.domain.CookBook;
import com.book.model.domain.Step;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.List;

/** Conversion entité -> DTO. Les entités JPA ne sortent jamais de la couche service. */
@Component
public class CookBookMapper {

    public CookBookSummaryResponse toSummary(CookBook book) {
        return new CookBookSummaryResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCuisine(),
                book.getDifficulty(),
                book.getPrice(),
                book.getCurrency(),
                book.getStatus(),
                book.getCoverPath() != null,
                book.getStepCount(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }

    public CookBookDetailResponse toDetail(CookBook book) {
        return new CookBookDetailResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getDescription(),
                book.getCuisine(),
                book.getDifficulty(),
                book.getPrice(),
                book.getCurrency(),
                new LinkedHashSet<>(book.getTags()),
                book.isDrmProtected(),
                book.getStatus(),
                book.getCoverPath() != null,
                book.getPdfOriginalName(),
                book.getPdfSize(),
                toStepResponses(book.getSteps()),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }

    public StepResponse toStepResponse(Step step) {
        return new StepResponse(
                step.getId(),
                step.getPosition(),
                step.getInstruction(),
                step.getTimerMinutes(),
                List.copyOf(step.getIngredients()),
                step.getImagePath() != null
        );
    }

    public List<StepResponse> toStepResponses(List<Step> steps) {
        return steps.stream().map(this::toStepResponse).toList();
    }
}
