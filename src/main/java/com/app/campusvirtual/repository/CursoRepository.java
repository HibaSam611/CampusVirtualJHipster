package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Curso;
import com.app.campusvirtual.service.dto.CursoDTO;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Curso entity.
 */
@Repository
public interface CursoRepository extends CursoRepositoryWithBagRelationships, JpaRepository<Curso, Long>, JpaSpecificationExecutor<Curso> {
    @Query("select curso from Curso curso where curso.profesor.login = ?#{authentication.name}")
    List<Curso> findByProfesorIsCurrentUser();

    // Cursos en los que el alumno logueado está inscrito (Su Mochila)
    @Query(
        value = "select curso from Curso curso left join fetch curso.profesor join curso.alumnoses alumno where alumno.login = :login",
        countQuery = "select count(curso) from Curso curso join curso.alumnoses alumno where alumno.login = :login"
    )
    Page<Curso> findByAlumnosesLogin(@Param("login") String login, Pageable pageable);

    default Optional<Curso> findOneWithEagerRelationships(Long id) {
        return this.fetchBagRelationships(this.findOneWithToOneRelationships(id));
    }

    default List<Curso> findAllWithEagerRelationships() {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships());
    }

    default Page<Curso> findAllWithEagerRelationships(Pageable pageable) {
        return this.fetchBagRelationships(this.findAllWithToOneRelationships(pageable));
    }

    @Query(value = "select curso from Curso curso left join fetch curso.profesor", countQuery = "select count(curso) from Curso curso")
    Page<Curso> findAllWithToOneRelationships(Pageable pageable);

    @Query("select curso from Curso curso left join fetch curso.profesor")
    List<Curso> findAllWithToOneRelationships();

    @Query("select curso from Curso curso left join fetch curso.profesor where curso.id =:id")
    Optional<Curso> findOneWithToOneRelationships(@Param("id") Long id);

    Page<Curso> findByProfesorLogin(String login, Pageable pageable);

    @Query(
        value = "SELECT c FROM Curso c LEFT JOIN FETCH c.profesor WHERE c.id NOT IN " +
            "(SELECT c2.id FROM Curso c2 JOIN c2.alumnoses a WHERE a.login = :login) " +
            "AND (c.profesor IS NULL OR c.profesor.login <> :login) " +
            "AND LOWER(c.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%'))",
        countQuery = "SELECT COUNT(c) FROM Curso c WHERE c.id NOT IN " +
            "(SELECT c2.id FROM Curso c2 JOIN c2.alumnoses a WHERE a.login = :login) " +
            "AND (c.profesor IS NULL OR c.profesor.login <> :login) " +
            "AND LOWER(c.nombre) LIKE LOWER(CONCAT('%', :searchTerm, '%'))"
    )
    Page<Curso> findCursosNoMatriculados(@Param("login") String login, @Param("searchTerm") String searchTerm, Pageable pageable);

    // SEGURIDAD: Verificar si un usuario tiene acceso a un curso
    // (es profesor del curso O está matriculado como alumno)
    @Query(
        "SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Curso c " +
            "LEFT JOIN c.alumnoses a " +
            "WHERE c.id = :cursoId AND (c.profesor.login = :login OR a.login = :login)"
    )
    boolean tieneAcceso(@Param("cursoId") Long cursoId, @Param("login") String login);
}
