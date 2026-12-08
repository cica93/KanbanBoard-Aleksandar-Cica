package com.example.Kanban.Board.repository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.example.Kanban.Board.dto.PageResponse;
import com.example.Kanban.Board.model.User;
import com.example.Kanban.Board.service.AbstractService;

import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class UserRepository extends AbstractService implements PanacheRepository<User> {


    public UserRepository() {
        super();
    }


    public PageResponse<Map<String, Object>> findByFilters(String filterJson, Integer limit, Integer offset, String columnSort,
            String direction, boolean includeCountingQuery) {
        return findByFilters(User.class, List.of(
                "id",
                "email",
                "fullName",
                "token",
            "password"), filterJson, limit, offset, columnSort, direction, includeCountingQuery);
    }

    public Optional<User> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    @Transactional
    public int saveToken(Long id, String token) {

        return update(
                "token = ?1 where id = ?2",
                token,
                id);
    }
    
    @Transactional
    public User save(User user) {
        persist(user);
        flush();
        return user;
    }
}