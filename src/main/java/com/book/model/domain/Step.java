package com.book.model.domain;

import com.book.model.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "cookbook_steps")
@Getter
@Setter
@NoArgsConstructor
public class Step extends BaseEntity {

    /** Ordre d'affichage (1, 2, 3...). */
    @Column(name = "position", nullable = false)
    private int position;

    @Column(name = "instruction", nullable = false, length = 4000)
    private String instruction;

    @Column(name = "timer_minutes")
    private Integer timerMinutes;

    @ElementCollection
    @BatchSize(size = 50)
    @CollectionTable(name = "cookbook_step_ingredients", joinColumns = @JoinColumn(name = "step_id"))
    @OrderColumn(name = "ingredient_order")
    @Column(name = "ingredient", length = 80)
    private List<String> ingredients = new ArrayList<>();

    @Column(name = "image_path")
    private String imagePath;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cookbook_id", nullable = false)
    private CookBook cookBook;
}
