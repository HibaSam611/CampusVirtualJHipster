package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Mensaje;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

/**
 * Spring Data JPA repository for the Mensaje entity.
 */
@Repository
public interface MensajeRepository extends JpaRepository<Mensaje, Long>, JpaSpecificationExecutor<Mensaje> {
    @Query("select mensaje from Mensaje mensaje where mensaje.creador.login = ?#{authentication.name}")
    List<Mensaje> findByCreadorIsCurrentUser();

    // --- NUEVO MÉTODO PARA EL DOBLE TICK ---
    @Modifying
    @Transactional
    @Query(
        "update Mensaje m set m.leido = true " +
            "where m.chat.id = :chatId " +
            "and m.creador.login != :currentUserLogin " +
            "and m.leido = false"
    )
    void marcarMensajesComoLeidos(@Param("chatId") Long chatId, @Param("currentUserLogin") String currentUserLogin);

    // ---------------------------------------

    default Optional<Mensaje> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Mensaje> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Mensaje> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select mensaje from Mensaje mensaje left join fetch mensaje.creador",
        countQuery = "select count(mensaje) from Mensaje mensaje"
    )
    Page<Mensaje> findAllWithToOneRelationships(Pageable pageable);

    @Query("select mensaje from Mensaje mensaje left join fetch mensaje.creador")
    List<Mensaje> findAllWithToOneRelationships();

    @Query("select mensaje from Mensaje mensaje left join fetch mensaje.creador where mensaje.id =:id")
    Optional<Mensaje> findOneWithToOneRelationships(@Param("id") Long id);
}
