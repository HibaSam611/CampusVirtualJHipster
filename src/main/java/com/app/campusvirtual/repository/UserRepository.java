package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    String USERS_BY_LOGIN_CACHE = "usersByLogin";

    String USERS_BY_EMAIL_CACHE = "usersByEmail";
    Optional<User> findOneByActivationKey(String activationKey);
    List<User> findAllByActivatedIsFalseAndActivationKeyIsNotNullAndCreatedDateBefore(Instant dateTime);
    Optional<User> findOneByResetKey(String resetKey);
    Optional<User> findOneByEmailIgnoreCase(String email);
    Optional<User> findOneByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_LOGIN_CACHE, unless = "#result == null")
    Optional<User> findOneWithAuthoritiesByLogin(String login);

    @EntityGraph(attributePaths = "authorities")
    @Cacheable(cacheNames = USERS_BY_EMAIL_CACHE, unless = "#result == null")
    Optional<User> findOneWithAuthoritiesByEmailIgnoreCase(String email);

    Page<User> findAllByIdNotNullAndActivatedIsTrue(Pageable pageable);

    Page<User> findAllByLoginContainingIgnoreCaseOrEmailContainingIgnoreCase(String login, String email, Pageable pageable);

    @org.springframework.data.jpa.repository.Query(
        "SELECT u FROM User u JOIN u.authorities a WHERE a.name = 'ROLE_PROFESOR' AND u.activated = true"
    )
    List<User> findAllProfesores();

    @org.springframework.data.jpa.repository.Query(
        "SELECT u FROM User u JOIN u.authorities a WHERE a.name = 'ROLE_USER' AND u.activated = true AND u.id NOT IN (SELECT u2.id FROM User u2 JOIN u2.authorities a2 WHERE a2.name IN ('ROLE_ADMIN', 'ROLE_PROFESOR'))"
    )
    List<User> findAllAlumnosDisponibles();

    // 🔥 LA CONSULTA MAGISTRAL PARA EL BUSCADOR DE CHATS 🔥
    @org.springframework.data.jpa.repository.Query(
        "SELECT u FROM User u WHERE " +
            "u.login != :currentUserLogin AND " + // 1. Que no seas tú mismo
            "(LOWER(u.login) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            " LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
            " LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%'))) AND " + // 2. Que coincida con la búsqueda
            "u.id NOT IN (" + // 3. Excluir usuarios que participan en un chat privado creado por TI
            "    SELECT p.id FROM Chat c JOIN c.usuarioses p WHERE c.curso IS NULL AND c.admin.login = :currentUserLogin " +
            ") AND " +
            "u.id NOT IN (" + // 4. Excluir usuarios que hayan creado un chat privado CONTIGO
            "    SELECT c.admin.id FROM Chat c JOIN c.usuarioses p WHERE c.curso IS NULL AND p.login = :currentUserLogin " +
            ")"
    )
    Page<User> findUsersAvailableForPrivateChat(
        @Param("query") String query,
        @Param("currentUserLogin") String currentUserLogin,
        Pageable pageable
    );
}
