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
 *
 * When extending this class, extend ChatRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface ChatRepository extends ChatRepositoryWithBagRelationships, JpaRepository<Chat, Long>, JpaSpecificationExecutor<Chat> {
    @Query("select chat from Chat chat where chat.admin.login = ?#{authentication.name}")
    List<Chat> findByAdminIsCurrentUser();

    default Optional<Chat> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findOneWithToOneRelationships(id));
    }

    default List<Chat> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships());
    }

    default Page<Chat> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships(pageable));
    }

    @Query(
        value = "select chat from Chat chat left join fetch chat.curso left join fetch chat.admin",
        countQuery = "select count(chat) from Chat chat"
    )
    Page<Chat> findAllWithToOneRelationships(Pageable pageable);

    @Query("select chat from Chat chat left join fetch chat.curso left join fetch chat.admin")
    List<Chat> findAllWithToOneRelationships();

    @Query("select chat from Chat chat left join fetch chat.curso left join fetch chat.admin where chat.id =:id")
    Optional<Chat> findOneWithToOneRelationships(@Param("id") Long id);
}
