package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByOriginalId(String originalId);

    List<User> findAllByOrderByIdAsc();

    @Query("""
    SELECT u FROM User u
    WHERE LOWER(u.firstName) LIKE LOWER(CONCAT('%', :query, '%'))
       OR LOWER(u.lastName) LIKE LOWER(CONCAT('%', :query, '%'))
    ORDER BY u.firstName ASC, u.lastName ASC
    """)
    List<User> searchByName(String query);
}