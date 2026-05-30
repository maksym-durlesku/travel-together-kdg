package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
        select n
        from Notification n
        where n.user.id = :userId
        order by n.receivedAt desc
    """)
    List<Notification> findAllByUserId(Long userId);


    @Query("""
        select count(n)
        from Notification n
        where n.user.id = :userId
          and n.isRead = false
    """)
    long countUnreadByUserId(Long userId);


    @Query("""
        select n
        from Notification n
        where n.user.id = :userId
          and n.isRead = false
        order by n.receivedAt desc
    """)
    List<Notification> findUnreadByUserId(Long userId);

    void deleteAllByUser_Id(Long userId);

    @Transactional
    @Modifying
    @Query("""
    delete from Notification n
    where n.user.id = :userId
      and n.notificationType = 'MESSAGE'
      and n.link = :link
      and n.isRead = false
""")
    void deleteUnreadMessageNotificationsForLink(Long userId, String link);

    @Transactional
    @Modifying
    @Query("delete from Notification n where n.user.id = :userId")
    void deleteAllNotificationsByUserId(Long userId);
}