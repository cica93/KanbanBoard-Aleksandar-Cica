package com.example.Kanban.Board.service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.example.Kanban.Board.dto.PageResponse;
import com.example.Kanban.Board.filters.FilterModel;
import com.example.Kanban.Board.filters.PredicateCreator;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Tuple;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Selection;

public class AbstractService {

    @Inject
    protected EntityManager entityManager;

    @Inject
    protected ObjectMapper objectMapper;

     public PageResponse<Map<String, Object>> findByFilters(Class<?> cl, List<String> fields, String filterJson, Integer limit, Integer offset, String columnSort,
             String direction, boolean includeCountingQuery) {
         Map<String, FilterModel> filter = PredicateCreator.parseFilters(filterJson, objectMapper);
         CriteriaBuilder cb = entityManager.getCriteriaBuilder();
         Long total = 0L;
         String notNullSort = columnSort == null ? "id" : columnSort;

         CriteriaQuery<Tuple> query = cb.createTupleQuery();

         Root<?> root = query.from(cl);
         Selection<?>[] selections = fields.stream()
                 .map(field -> (Selection<?>) root.get(field).alias(field))
                 .toArray(Selection<?>[]::new);

         query.multiselect(selections);

         if (includeCountingQuery) {
             CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
             Root<?> countRoot = countQuery.from(cl);
             countQuery.select(cb.count(countRoot)).where(PredicateCreator.buildFilters(cb, countRoot, filter));
             total = entityManager.createQuery(countQuery).getSingleResult();
         }

         query.where(PredicateCreator.buildFilters(cb, root, filter));
         query.orderBy(
                 "desc".equalsIgnoreCase(direction)
                         ? cb.desc(root.get(notNullSort))
                         : cb.asc(root.get(notNullSort)));

         List<Tuple> users = entityManager
                 .createQuery(query)
                 .setFirstResult(offset == null ? 0 : offset)
                 .setMaxResults(limit == null ? 20 : limit)
                 .getResultList();

         return new PageResponse<>(this.convert(users, fields), total);
     }
    
   private List<Map<String, Object>> convert(
        List<Tuple> tuples,
        List<String> columns
) {
    return tuples.stream()
            .map(tuple -> {
                Map<String, Object> row = new LinkedHashMap<>();

                for (String column : columns) {
                    row.put(column, tuple.get(column));
                }

                return row;
            })
            .toList();
    }
    
}
