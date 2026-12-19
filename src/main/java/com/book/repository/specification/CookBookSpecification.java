package com.book.repository.specification;

import com.book.model.domain.CookBook;
import com.book.model.domain.CookBookStatus;
import com.book.model.domain.Cuisine;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.UUID;

/** Filtres combinables pour la recherche de cookbooks. Chaque méthode renvoie null si le filtre est absent. */
public final class CookBookSpecification {

    private CookBookSpecification() {}

    public static Specification<CookBook> ownedBy(UUID ownerId) {
        return (root, query, cb) -> cb.equal(root.get("owner").get("id"), ownerId);
    }

    /** Recherche insensible à la casse dans le titre OU l'auteur. */
    public static Specification<CookBook> matches(String search) {
        if (!StringUtils.hasText(search)) return null;
        String pattern = "%" + escapeLike(search.trim().toLowerCase()) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("title")), pattern, '\\'),
                cb.like(cb.lower(root.get("author")), pattern, '\\')
        );
    }

    public static Specification<CookBook> hasCuisine(Cuisine cuisine) {
        return cuisine == null ? null : (root, query, cb) -> cb.equal(root.get("cuisine"), cuisine);
    }

    public static Specification<CookBook> hasStatus(CookBookStatus status) {
        return status == null ? null : (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    /** Échappe les jokers SQL (% et _) saisis par l'utilisateur. */
    private static String escapeLike(String value) {
        return value.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
