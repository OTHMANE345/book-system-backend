package com.book.repository;

import com.book.model.domain.CookBook;
import com.book.model.domain.CookBookStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface CookBookRepository extends JpaRepository<CookBook, UUID>, JpaSpecificationExecutor<CookBook> {

    /** Toujours filtrer par propriétaire : un utilisateur ne voit jamais les cookbooks d'un autre. */
    Optional<CookBook> findByIdAndOwnerId(UUID id, UUID ownerId);

    /** Cookbooks d'un statut donné avec leurs étapes (les ingrédients sont chargés par lots, @BatchSize). */
    @Query("select distinct b from CookBook b left join fetch b.steps where b.status = :status order by b.createdAt desc")
    List<CookBook> findAllWithStepsByStatus(@Param("status") CookBookStatus status);

    boolean existsByTitleAndOwnerId(String title, UUID ownerId);
}
