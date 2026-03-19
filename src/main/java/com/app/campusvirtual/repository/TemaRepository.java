package com.app.campusvirtual.repository;

import com.app.campusvirtual.domain.Tema;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

/**
 * Spring Data JPA repository for the Tema entity.
 */
@Repository
public interface TemaRepository extends JpaRepository<Tema, Long>, JpaSpecificationExecutor<Tema> {
    default Optional<Tema> findOneWithEagerRelationships(Long id) {
        return this.findOneWithToOneRelationships(id);
    }

    default List<Tema> findAllWithEagerRelationships() {
        return this.findAllWithToOneRelationships();
    }

    default Page<Tema> findAllWithEagerRelationships(Pageable pageable) {
        return this.findAllWithToOneRelationships(pageable);
    }

    @Query(value = "select tema from Tema tema left join fetch tema.curso", countQuery = "select count(tema) from Tema tema")
    Page<Tema> findAllWithToOneRelationships(Pageable pageable);

    @Query("select tema from Tema tema left join fetch tema.curso")
    List<Tema> findAllWithToOneRelationships();

    @Query("select tema from Tema tema left join fetch tema.curso where tema.id =:id")
    Optional<Tema> findOneWithToOneRelationships(@Param("id") Long id);
}
