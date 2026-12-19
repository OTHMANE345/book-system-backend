package com.book.dto.cookbook;

import java.util.List;
import java.util.UUID;

public record StepResponse(
        UUID id,
        int position,
        String instruction,
        Integer timerMinutes,
        List<String> ingredients,
        boolean hasImage
) {}
