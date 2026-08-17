package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface NotificationRepository
        extends JpaRepository<Notification, Long> {

    @Query("""
        select n
        from Notification n
        where n.user.id = :userId
        order by n.receivedAt desc
    """)
    List<Notification> findAllByUserId(Long userId);

    @Query("""
        select n
        from Notification n
        where n.user.id = :userId
          and n.isRead = false
        order by n.receivedAt desc
    """)
    List<Notification> findUnreadByUserId(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("""
        update Notification n
        set n.isRead = true
        where n.user.id = :userId
          and n.isRead = false
    """)
    void markAllAsReadByUserId(Long userId);

    @Modifying
    @Query("""
        delete from Notification n
        where n.user.id = :userId
    """)
    void deleteAllNotificationsByUserId(Long userId);

    @Modifying
    @Query(value = """
        insert into notifications (content, notification_type, received_at, is_read, link, user_id)
        select :content, 'MESSAGE', :receivedAt, false, :link, member.user_id
        from travel_group_members member
        where member.travel_group_id = :groupId
          and member.user_id <> :senderId
        """, nativeQuery = true)
    void insertMessageNotificationsForGroup(Long groupId, Long senderId, String content, String link, LocalDateTime receivedAt);
}