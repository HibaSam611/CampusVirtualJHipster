package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Entrega;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Entrega entity.
 */
@Repository
public interface EntregaRepository extends JpaRepository<Entrega, Long>, JpaSpecificationExecutor<Entrega> {
    @Query("select entrega from Entrega entrega where entrega.alumno.login = ?#{authentication.name}")
    List<Entrega> findByAlumnoIsCurrentUser();

    default Optional<Entrega> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Entrega> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Entrega> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(
        value = "select entrega from Entrega entrega left join fetch entrega.tarea left join fetch entrega.alumno",
        countQuery = "select count(entrega) from Entrega entrega"
    )
    Page<Entrega> findAllWithToOneRelationships(Pageable pageable);

    @Query("select entrega from Entrega entrega left join fetch entrega.tarea left join fetch entrega.alumno")
    List<Entrega> findAllWithToOneRelationships();

    @Query("select entrega from Entrega entrega left join fetch entrega.tarea left join fetch entrega.alumno where entrega.id =:id")
    Optional<Entrega> findOneWithToOneRelationships(@Param("id") Long id);

    @Query("select e from Entrega e where e.alumno.login = :login")
    Page<Entrega> findByAlumnoLogin(@Param("login") String login, Pageable pageable);

    boolean existsByRutaArchivoAndAlumno_Login(String rutaArchivo, String login);
}
