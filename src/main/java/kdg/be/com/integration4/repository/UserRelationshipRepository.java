package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Friend;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface UserRelationshipRepository extends JpaRepository<Friend, Long> {

    @Modifying
    @Query("delete from Friend relationship where relationship.sender.id = :userId")
    int deleteAllBySender_Id(Long userId);

    @Modifying
    @Query("delete from Friend relationship where relationship.receiver.id = :userId")
    int deleteAllByReceiver_Id(Long userId);
}
