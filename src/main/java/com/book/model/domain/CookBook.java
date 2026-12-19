package com.book.model.domain;

import com.book.model.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.Formula;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "cookbooks", indexes = @Index(name = "idx_cookbooks_owner", columnList = "owner_id"))
@Getter
@Setter
@NoArgsConstructor
public class CookBook extends BaseEntity {

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "author", nullable = false, length = 120)
    private String author;

    @Column(name = "description", length = 2000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "cuisine", nullable = false, length = 30)
    private Cuisine cuisine;

    @Enumerated(EnumType.STRING)
    @Column(name = "difficulty", nullable = false, length = 20)
    private Difficulty difficulty;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false, length = 3)
    private Currency currency;

    @Column(name = "drm_protected", nullable = false)
    private boolean drmProtected;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private CookBookStatus status = CookBookStatus.DRAFT;

    /** Dossier (relatif) regroupant tous les fichiers de ce cookbook : PDF, couverture, images des étapes. */
    @Column(name = "storage_dir", nullable = false, updatable = false)
    private String storageDir;

    /** Chemins RELATIFS au dossier de stockage (jamais de chemin absolu en base). */
    @Column(name = "pdf_path", nullable = false)
    private String pdfPath;

    @Column(name = "pdf_original_name")
    private String pdfOriginalName;

    @Column(name = "pdf_size")
    private Long pdfSize;

    @Column(name = "cover_path")
    private String coverPath;

    @ElementCollection
    @BatchSize(size = 50)
    @CollectionTable(name = "cookbook_tags", joinColumns = @JoinColumn(name = "cookbook_id"))
    @Column(name = "tag", length = 40)
    private Set<String> tags = new LinkedHashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    /** Nombre d'étapes calculé en SQL : évite de charger la collection (N+1) dans la liste. */
    @Formula("(select count(*) from cookbook_steps s where s.cookbook_id = id)")
    private int stepCount;

    /** Note moyenne et nombre d'avis, calculés en SQL. */
    @Formula("(select avg(r.rating) from cookbook_reviews r where r.cookbook_id = id)")
    private Double ratingAverage;

    @Formula("(select count(*) from cookbook_reviews r where r.cookbook_id = id)")
    private int ratingCount;

    @OneToMany(mappedBy = "cookBook", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC")
    private List<Step> steps = new ArrayList<>();

    public void addStep(Step step) {
        step.setCookBook(this);
        steps.add(step);
    }

    public void removeStep(Step step) {
        steps.remove(step);
        step.setCookBook(null);
    }
}
