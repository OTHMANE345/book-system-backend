package com.book.service.impl;

import com.book.common.pagination.Pageables;
import com.book.dto.common.PageResponse;
import com.book.dto.cookbook.*;
import com.book.exception.InvalidRequestException;
import com.book.exception.InvalidStateException;
import com.book.exception.ResourceNotFoundException;
import com.book.mapper.CookBookMapper;
import com.book.model.domain.*;
import com.book.repository.CookBookRepository;
import com.book.repository.specification.CookBookSpecification;
import com.book.service.CookBookService;
import com.book.storage.FileKind;
import com.book.storage.FileStorageService;
import com.book.storage.StoredFile;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CookBookServiceImpl implements CookBookService {

    /** Champs autorisés pour le tri : évite les erreurs SQL et l'exposition de colonnes internes. */
    private static final Set<String> SORTABLE_FIELDS = Set.of("createdAt", "updatedAt", "title", "price");
    private static final Sort DEFAULT_SORT = Sort.by(Sort.Direction.DESC, "createdAt");

    private final CookBookRepository cookBookRepository;
    private final FileStorageService storage;
    private final CookBookMapper mapper;

    @Override
    @Transactional
    public CookBookDetailResponse create(CreateCookBookRequest request, MultipartFile pdf, MultipartFile cover, User owner) {
        CookBook book = new CookBook();
        book.setTitle(request.title().trim());
        book.setAuthor(request.author().trim());
        book.setDescription(StringUtils.hasText(request.description()) ? request.description().trim() : null);
        book.setCuisine(request.cuisine());
        book.setDifficulty(request.difficulty());
        book.setPrice(request.price());
        book.setCurrency(request.currency());
        book.setDrmProtected(request.drmProtected());
        book.setTags(normalizeTags(request.tags()));
        book.setStatus(CookBookStatus.DRAFT);
        book.setOwner(owner);
        book.setStorageDir("cookbooks/" + UUID.randomUUID());

        // Les fichiers écrits ici sont supprimés automatiquement si la transaction échoue.
        book.setPdfPath(storage.store(pdf, FileKind.PDF, book.getStorageDir()));
        book.setPdfOriginalName(sanitizeFileName(pdf.getOriginalFilename()));
        book.setPdfSize(pdf.getSize());
        if (cover != null && !cover.isEmpty()) {
            book.setCoverPath(storage.store(cover, FileKind.IMAGE, book.getStorageDir()));
        }

        return mapper.toDetail(cookBookRepository.save(book));
    }

    @Override
    public PageResponse<CookBookSummaryResponse> search(String search, Cuisine cuisine, CookBookStatus status,
                                                        Pageable pageable, User owner) {
        Specification<CookBook> spec = Specification.where(CookBookSpecification.ownedBy(owner.getId()))
                .and(CookBookSpecification.matches(search))
                .and(CookBookSpecification.hasCuisine(cuisine))
                .and(CookBookSpecification.hasStatus(status));

        return PageResponse.from(cookBookRepository.findAll(spec, Pageables.sanitize(pageable, SORTABLE_FIELDS, DEFAULT_SORT)).map(mapper::toSummary));
    }

    @Override
    public CookBookDetailResponse getById(UUID id, User owner) {
        return mapper.toDetail(findOwned(id, owner));
    }

    @Override
    @Transactional
    public List<StepResponse> replaceSteps(UUID id, UpdateStepsRequest request, User owner) {
        CookBook book = findOwned(id, owner);
        Map<UUID, Step> existingById = book.getSteps().stream()
                .collect(Collectors.toMap(Step::getId, Function.identity()));

        // 1. Vérifier que les ids envoyés appartiennent bien à CE cookbook, sans doublon.
        Set<UUID> keptIds = new HashSet<>();
        for (StepRequest stepRequest : request.steps()) {
            UUID stepId = stepRequest.id();
            if (stepId == null) continue;
            if (!existingById.containsKey(stepId)) {
                throw new InvalidRequestException("L'étape " + stepId + " n'appartient pas à ce cookbook.");
            }
            if (!keptIds.add(stepId)) {
                throw new InvalidRequestException("L'étape " + stepId + " est présente plusieurs fois.");
            }
        }

        // 2. Supprimer les étapes retirées par l'utilisateur (et leur image après commit).
        existingById.values().stream()
                .filter(step -> !keptIds.contains(step.getId()))
                .toList()
                .forEach(step -> {
                    storage.deleteAfterCommit(step.getImagePath());
                    book.removeStep(step);
                });

        // 3. Créer / mettre à jour dans l'ordre reçu.
        int position = 1;
        for (StepRequest stepRequest : request.steps()) {
            Step step = stepRequest.id() != null ? existingById.get(stepRequest.id()) : new Step();
            step.setPosition(position++);
            step.setInstruction(stepRequest.instruction().trim());
            step.setTimerMinutes(stepRequest.timerMinutes());
            step.getIngredients().clear();
            if (stepRequest.ingredients() != null) {
                stepRequest.ingredients().stream().map(String::trim).distinct().forEach(step.getIngredients()::add);
            }
            if (stepRequest.id() == null) {
                book.addStep(step);
            }
        }

        // flush => les nouvelles étapes reçoivent leur id avant d'être renvoyées au front.
        CookBook saved = cookBookRepository.saveAndFlush(book);
        return saved.getSteps().stream()
                .sorted(Comparator.comparingInt(Step::getPosition))
                .map(mapper::toStepResponse)
                .toList();
    }

    @Override
    @Transactional
    public StepResponse uploadStepImage(UUID id, UUID stepId, MultipartFile image, User owner) {
        CookBook book = findOwned(id, owner);
        Step step = findStep(book, stepId);

        String previous = step.getImagePath();
        step.setImagePath(storage.store(image, FileKind.IMAGE, book.getStorageDir() + "/steps"));
        storage.deleteAfterCommit(previous);
        return mapper.toStepResponse(step);
    }

    @Override
    @Transactional
    public StepResponse deleteStepImage(UUID id, UUID stepId, User owner) {
        Step step = findStep(findOwned(id, owner), stepId);
        storage.deleteAfterCommit(step.getImagePath());
        step.setImagePath(null);
        return mapper.toStepResponse(step);
    }

    @Override
    @Transactional
    public CookBookDetailResponse publish(UUID id, User owner) {
        CookBook book = findOwned(id, owner);
        if (book.getSteps().isEmpty()) {
            throw new InvalidStateException("Ajoutez au moins une étape avant de publier ce cookbook.");
        }
        book.setStatus(CookBookStatus.PUBLISHED);
        return mapper.toDetail(book);
    }

    @Override
    @Transactional
    public void delete(UUID id, User owner) {
        CookBook book = findOwned(id, owner);
        cookBookRepository.delete(book);
        storage.deleteDirectoryAfterCommit(book.getStorageDir());
    }

    @Override
    public StoredFile loadCover(UUID id, User owner) {
        return storage.load(findOwned(id, owner).getCoverPath());
    }

    @Override
    public StoredFile loadPdf(UUID id, User owner) {
        return storage.load(findOwned(id, owner).getPdfPath());
    }

    @Override
    public StoredFile loadStepImage(UUID id, UUID stepId, User owner) {
        return storage.load(findStep(findOwned(id, owner), stepId).getImagePath());
    }

    // ------------------------------------------------------------------

    private CookBook findOwned(UUID id, User owner) {
        // 404 (et non 403) si le cookbook appartient à un autre utilisateur : on ne révèle pas son existence.
        return cookBookRepository.findByIdAndOwnerId(id, owner.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Cookbook introuvable."));
    }

    private Step findStep(CookBook book, UUID stepId) {
        return book.getSteps().stream()
                .filter(step -> step.getId().equals(stepId))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Étape introuvable."));
    }

    private static Set<String> normalizeTags(Set<String> tags) {
        if (tags == null) return new LinkedHashSet<>();
        return tags.stream()
                .map(tag -> tag.trim().toLowerCase(Locale.ROOT))
                .filter(StringUtils::hasText)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }

    private static String sanitizeFileName(String originalName) {
        if (!StringUtils.hasText(originalName)) return "cookbook.pdf";
        String name = StringUtils.getFilename(originalName.replace('\\', '/'));
        name = name == null ? "cookbook.pdf" : name.replaceAll("[^\\w.\\- ]", "_");
        return name.length() > 120 ? name.substring(name.length() - 120) : name;
    }
}
