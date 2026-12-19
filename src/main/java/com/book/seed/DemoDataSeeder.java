package com.book.seed;

import com.book.model.domain.*;
import com.book.pdf.RecipePdfGenerator;
import com.book.repository.CookBookRepository;
import com.book.repository.ReviewRepository;
import com.book.repository.UserRepository;
import com.book.storage.FileKind;
import com.book.storage.FileStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.io.ClassPathResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Crée les comptes et cookbooks de démonstration (2 chefs, 2 lecteurs, 4 recettes en darija, des avis).
 * Idempotent : ce qui existe déjà n'est pas recréé. Désactivable avec application.seed.enabled=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "application.seed.enabled", havingValue = "true")
public class DemoDataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CookBookRepository cookBookRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService storage;
    private final RecipePdfGenerator pdfGenerator;

    @Override
    @Transactional
    public void run(String... args) {
        Map<String, User> users = new HashMap<>();
        DemoRecipes.CHEFS.forEach(u -> users.put(u.email(), findOrCreateUser(u)));
        DemoRecipes.READERS.forEach(u -> users.put(u.email(), findOrCreateUser(u)));

        Map<String, CookBook> books = new HashMap<>();
        int created = 0;
        for (DemoRecipes.DemoBook demo : DemoRecipes.BOOKS) {
            User chef = users.get(demo.chefEmail());
            if (cookBookRepository.existsByTitleAndOwnerId(demo.title(), chef.getId())) continue;
            books.put(demo.title(), createBook(demo, chef));
            created++;
        }

        for (DemoRecipes.DemoReview demo : DemoRecipes.REVIEWS) {
            CookBook book = books.get(demo.bookTitle());
            if (book == null) continue; // le livre existait déjà : ses avis aussi
            Review review = new Review();
            review.setCookBook(book);
            review.setUser(users.get(demo.readerEmail()));
            review.setRating(demo.rating());
            review.setComment(demo.comment());
            reviewRepository.save(review);
        }

        if (created > 0) {
            log.info("Données de démo : {} cookbooks créés. Comptes : {} (mot de passe : {})",
                    created, users.keySet(), DemoRecipes.PASSWORD);
        }
    }

    private User findOrCreateUser(DemoRecipes.DemoUser demo) {
        return userRepository.findByEmail(demo.email()).orElseGet(() -> userRepository.save(User.builder()
                .fullName(demo.fullName())
                .email(demo.email())
                .password(passwordEncoder.encode(DemoRecipes.PASSWORD))
                .role(Role.ROLE_USER)
                .enabled(true)
                .build()));
    }

    private CookBook createBook(DemoRecipes.DemoBook demo, User chef) {
        byte[] cover = readResource("seed/covers/" + demo.coverFile());

        CookBook book = new CookBook();
        book.setTitle(demo.title());
        book.setAuthor(chef.getFullName());
        book.setDescription(demo.description());
        book.setCuisine(demo.cuisine());
        book.setDifficulty(demo.difficulty());
        book.setPrice(demo.price());
        book.setCurrency(Currency.MAD);
        book.setDrmProtected(demo.drm());
        book.setTags(new LinkedHashSet<>(demo.tags()));
        book.setStatus(CookBookStatus.PUBLISHED);
        book.setOwner(chef);
        book.setStorageDir("cookbooks/" + UUID.randomUUID());

        List<String> allIngredients = demo.steps().stream().flatMap(s -> s.ingredients().stream()).distinct().toList();
        byte[] pdf = pdfGenerator.generate(new RecipePdfGenerator.Recipe(
                demo.title(), chef.getFullName(), demo.description(), cover, allIngredients,
                demo.steps().stream().map(DemoRecipes.DemoStep::instruction).toList()));

        book.setPdfPath(storage.store(pdf, FileKind.PDF, book.getStorageDir()));
        book.setPdfOriginalName(demo.coverFile().replace(".jpg", ".pdf"));
        book.setPdfSize((long) pdf.length);
        book.setCoverPath(storage.store(cover, FileKind.IMAGE, book.getStorageDir()));

        int position = 1;
        for (DemoRecipes.DemoStep demoStep : demo.steps()) {
            Step step = new Step();
            step.setPosition(position++);
            step.setInstruction(demoStep.instruction());
            step.setTimerMinutes(demoStep.timerMinutes());
            step.getIngredients().addAll(demoStep.ingredients());
            book.addStep(step);
        }
        return cookBookRepository.save(book);
    }

    private static byte[] readResource(String path) {
        try (InputStream in = new ClassPathResource(path).getInputStream()) {
            return in.readAllBytes();
        } catch (IOException e) {
            throw new UncheckedIOException("Ressource de démo introuvable : " + path, e);
        }
    }
}
