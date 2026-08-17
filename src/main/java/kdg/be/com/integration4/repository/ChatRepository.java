package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {
    @Query("""
            select c
            from Chat c
            where c.userOne.id = :userOneId and c.userTwo.id = :userTwoId
            """)
    Optional<Chat> findDirectChat(Long userOneId, Long userTwoId);

    @Query("""
            select c
            from Chat c
            join fetch c.userOne
            join fetch c.userTwo
            where c.id = :chatId
              and (c.userOne.id = :userId or c.userTwo.id = :userId)
            """)
    Optional<Chat> findByIdAndParticipantId(Long chatId, Long userId);

    @Query("""
    SELECT c FROM Chat c
    JOIN FETCH c.userOne
    JOIN FETCH c.userTwo
    WHERE c.userOne.id = :userId OR c.userTwo.id = :userId
""")
    List<Chat> findAllUserChats(Long userId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Chat c where c.id = :chatId")
    void deleteChatById(Long chatId);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query("delete from Chat chat where chat.userOne.id = :userId or chat.userTwo.id = :userId")
    void deleteAllByParticipantId(Long userId);
}