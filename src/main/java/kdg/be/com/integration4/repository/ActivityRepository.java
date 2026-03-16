package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface
ActivityRepository extends JpaRepository<Activity, Long> {

    @Query("""
        select a
        from Activity a
        left join fetch a.creator
        where a.id = :id
    """)
    Optional<Activity> findByIdWithCreator(@Param("id") Long id);

}
