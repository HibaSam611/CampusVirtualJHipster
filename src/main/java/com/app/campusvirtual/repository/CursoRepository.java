package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Curso;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Curso entity.
 *
 * When extending this class, extend CursoRepositoryWithBagRelationships too.
 * For more information refer to https://github.com/jhipster/generator-jhipster/issues/17990.
 */
@Repository
public interface CursoRepository extends CursoRepositoryWithBagRelationships, JpaRepository<Curso, Long>, JpaSpecificationExecutor<Curso> {
    @Query("select curso from Curso curso where curso.profesor.login = ?#{authentication.name}")
    List<Curso> findByProfesorIsCurrentUser();

    //Cursos en los que el alumno logueado está inscrito
    @Query(
        value = "select curso from Curso curso join curso.alumnoses alumno where alumno.login = :login",
        countQuery = "select count(curso) from Curso curso join curso.alumnoses alumno where alumno.login = :login"
    )
    Page<Curso> findCursosByAlumnoLogin(@Param("login") String login, Pageable pageable);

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
}
