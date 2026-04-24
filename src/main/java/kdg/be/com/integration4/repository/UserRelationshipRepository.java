package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Friend;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRelationshipRepository extends JpaRepository<Friend, Long> {

    void deleteAllBySender_Id(Long userId);
    void deleteAllByReceiver_Id(Long userId);
}
