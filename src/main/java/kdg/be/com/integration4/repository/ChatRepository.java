package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Chat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface ChatRepository extends JpaRepository<Chat, Long> {

    @Query("""
            select c
            from Chat c
            join fetch c.userOne
            join fetch c.userTwo
            where c.id = :chatId
            """)
    Optional<Chat> findByIdWithUsers(Long chatId);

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
}