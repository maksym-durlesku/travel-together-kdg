package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.UserRelationship;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRelationshipRepository extends JpaRepository<UserRelationship, Long> {
}
