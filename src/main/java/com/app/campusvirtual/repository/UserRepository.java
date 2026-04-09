package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.User;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the {@link User} entity.
 */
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

    // Busca en login O en email ignorando mayusculas
    Page<User> findAllByLoginContainingIgnoreCaseOrEmailContainingIgnoreCase(String login, String email, Pageable pageable);

    @org.springframework.data.jpa.repository.Query(
        "SELECT u FROM User u JOIN u.authorities a WHERE a.name = 'ROLE_PROFESOR' AND u.activated = true"
    )
    List<User> findAllProfesores();

    @org.springframework.data.jpa.repository.Query(
        "SELECT u FROM User u JOIN u.authorities a WHERE a.name = 'ROLE_USER' AND u.activated = true AND u.id NOT IN (SELECT u2.id FROM User u2 JOIN u2.authorities a2 WHERE a2.name IN ('ROLE_ADMIN', 'ROLE_PROFESOR'))"
    )
    List<User> findAllAlumnosDisponibles();
}
