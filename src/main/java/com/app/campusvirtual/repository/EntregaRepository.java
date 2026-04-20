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

    // =========================================================================
    // NUEVAS CONSULTAS PARA EL MÓDULO DE CALIFICACIONES
    // =========================================================================

    /**
     * PARA EL ALUMNO: Obtiene todas las entregas (notas) de un alumno específico dentro de un curso concreto.
     * Hace los JOIN FETCH para evitar el problema N+1 al mapear a DTO.
     */
    @Query(
        "SELECT e FROM Entrega e LEFT JOIN FETCH e.tarea t LEFT JOIN FETCH e.alumno a WHERE a.login = :login AND t.tema.curso.id = :cursoId"
    )
    List<Entrega> findAllByAlumnoLoginAndCursoId(@Param("login") String login, @Param("cursoId") Long cursoId);

    /**
     * PARA EL PROFESOR: Obtiene todas las entregas (notas) de todos los alumnos dentro de un curso concreto.
     * Ideal para montar la tabla general de calificaciones del profesor.
     */
    @Query("SELECT e FROM Entrega e LEFT JOIN FETCH e.tarea t LEFT JOIN FETCH e.alumno a WHERE t.tema.curso.id = :cursoId")
    List<Entrega> findAllByCursoId(@Param("cursoId") Long cursoId);

    boolean existsByRutaArchivoAndAlumno_Login(String rutaArchivo, String login);
    Optional<Entrega> findOneByAlumnoIdAndTareaId(Long alumnoId, Long tareaId);

    // SEGURIDAD: Obtener el cursoId de una entrega (para verificar acceso)
    @Query("SELECT e.tarea.tema.curso.id FROM Entrega e WHERE e.id = :entregaId")
    Optional<Long> findCursoIdByEntregaId(@Param("entregaId") Long entregaId);
}
