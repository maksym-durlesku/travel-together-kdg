package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.TravelGroup;
import kdg.be.com.integration4.domain.TravelGroupMessage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface TravelGroupMessageRepository extends JpaRepository<TravelGroupMessage, Long> {

    @Query("""
    SELECT m FROM TravelGroupMessage m
    JOIN FETCH m.sender
    WHERE m.travelGroup = :group
    ORDER BY m.sentAt ASC
    """)
    List<TravelGroupMessage> findByTravelGroupOrderBySentAt(TravelGroup group);

    @Modifying
    @Query("delete from TravelGroupMessage message where message.travelGroup.id = :travelGroupId")
    void deleteAllByTravelGroup_Id(Long travelGroupId);

    @Modifying
    @Query("""
        delete from TravelGroupMessage message
        where message.travelGroup.activity.id = :activityId
    """)
    void deleteAllByActivityId(Long activityId);

    @Modifying
    @Query("delete from TravelGroupMessage message where message.sender.id = :userId")
    void deleteAllBySender_Id(Long userId);
}
