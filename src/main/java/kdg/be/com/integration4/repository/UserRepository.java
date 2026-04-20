package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByOriginalId(String originalId);
    List<User> findAllByOrderByIdAsc();
}