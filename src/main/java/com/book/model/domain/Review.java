package com.book.model.domain;

import com.book.model.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

/** Avis laissé par un lecteur après avoir cuisiné une recette. Un seul avis par lecteur et par cookbook. */
@Entity
@Table(
        name = "cookbook_reviews",
        uniqueConstraints = @UniqueConstraint(name = "uk_review_cookbook_user", columnNames = {"cookbook_id", "user_id"}),
        indexes = @Index(name = "idx_review_cookbook", columnList = "cookbook_id")
)
@Getter
@Setter
@NoArgsConstructor
public class Review extends BaseEntity {

    /** Note de 1 à 5. */
    @Column(name = "rating", nullable = false)
    private int rating;

    @Column(name = "comment", length = 1000)
    private String comment;

    /** Suppression d'un cookbook => ses avis sont supprimés par la base (ON DELETE CASCADE). */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cookbook_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private CookBook cookBook;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private User user;
}
