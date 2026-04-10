package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Chat;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Chat entity.
 */
@Repository
public interface ChatRepository extends ChatRepositoryWithBagRelationships, JpaRepository<Chat, Long>, JpaSpecificationExecutor<Chat> {
    @Query("select chat from Chat chat where chat.admin.login = ?#{authentication.name}")
    List<Chat> findByAdminIsCurrentUser();

    // --- CONSULTAS CORREGIDAS PARA PERMITIR FOROS ---

    @Query(
        value = "select distinct chat from Chat chat " +
            "left join fetch chat.curso " +
            "left join fetch chat.admin " +
            "left join chat.usuarioses u " +
            "where chat.admin.login = ?#{authentication.name} " + // Eres el creador
            "or u.login = ?#{authentication.name} " + // Eres participante directo
            "or chat.curso is not null", // ¡ES UN FORO! (Visible para todos)
        countQuery = "select count(distinct chat) from Chat chat " +
            "left join chat.usuarioses u " +
            "where chat.admin.login = ?#{authentication.name} " +
            "or u.login = ?#{authentication.name} " +
            "or chat.curso is not null"
    )
    Page<Chat> findAllWithToOneRelationships(Pageable pageable);

    @Query(
        "select distinct chat from Chat chat " +
            "left join fetch chat.curso " +
            "left join fetch chat.admin " +
            "left join chat.usuarioses u " +
            "where chat.admin.login = ?#{authentication.name} " +
            "or u.login = ?#{authentication.name} " +
            "or chat.curso is not null"
    )
    List<Chat> findAllWithToOneRelationships();

    // ------------------------------------------------

    default Optional<Chat> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findOneWithToOneRelationships(id));
    }

    default List<Chat> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships());
    }

    default Page<Chat> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships(pageable));
    }

    @Query("select chat from Chat chat left join fetch chat.curso left join fetch chat.admin where chat.id =:id")
    Optional<Chat> findOneWithToOneRelationships(@Param("id") Long id);
}
