package com.book.common.pagination;

import com.book.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/** Valide le tri demandé par le client contre une liste blanche de champs. */
public final class Pageables {

    private Pageables() {}

    public static Pageable sanitize(Pageable pageable, Set<String> sortableFields, Sort defaultSort) {
        for (Sort.Order order : pageable.getSort()) {
            if (!sortableFields.contains(order.getProperty())) {
                throw new InvalidRequestException("Tri non supporté : " + order.getProperty());
            }
        }
        Sort sort = pageable.getSort().isSorted() ? pageable.getSort() : defaultSort;
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), sort);
    }
}
