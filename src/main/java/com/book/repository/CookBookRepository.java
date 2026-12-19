package com.book.repository;

import com.book.model.domain.CookBook;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CookBookRepository extends JpaRepository<CookBook, UUID>, JpaSpecificationExecutor<CookBook> {

    /** Toujours filtrer par propriétaire : un utilisateur ne voit jamais les cookbooks d'un autre. */
    Optional<CookBook> findByIdAndOwnerId(UUID id, UUID ownerId);
}
