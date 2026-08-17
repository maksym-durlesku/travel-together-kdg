package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    @Query("""
            select m
            from Message m
            join fetch m.sender
            where m.chat.id = :chatId
            order by m.sentAt asc, m.id asc
            """)
    List<Message> findAllByChatIdOrderBySentAtAsc(Long chatId);

    @Modifying
    @Query("delete from Message m where m.chat.id = :chatId")
    void deleteByChatId(Long chatId);

    @Modifying
    @Query("""
        delete from Message message
        where message.chat.id in (
            select chat.id
            from Chat chat
            where chat.userOne.id = :userId
               or chat.userTwo.id = :userId
        )
    """)
    void deleteAllFromChatsByUserId(Long userId);
}
