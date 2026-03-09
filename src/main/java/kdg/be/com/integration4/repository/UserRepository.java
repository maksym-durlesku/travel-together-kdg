package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}