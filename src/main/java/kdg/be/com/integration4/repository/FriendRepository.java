package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.RelationshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface FriendRepository extends JpaRepository<Friend, Long> {

    @Query("""
    SELECT f FROM Friend f
    WHERE (f.sender = :user1 AND f.receiver = :user2)
       OR (f.sender = :user2 AND f.receiver = :user1)
    """)
    Optional<Friend> findBetweenUsers(User user1, User user2);


    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE f.receiver = :user
      AND f.relationshipStatus = :status
    """)
    List<Friend> findIncoming(User user, RelationshipStatus status);


    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE f.sender = :user
      AND f.relationshipStatus = :status
    """)
    List<Friend> findOutgoing(User user, RelationshipStatus status);


    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE (f.sender = :user OR f.receiver = :user)
      AND f.relationshipStatus = :status
    """)
    List<Friend> findFriends(
            @Param("user") User user,
            @Param("status") RelationshipStatus status
    );


    @Query("""
    SELECT f FROM Friend f
    WHERE ((f.sender = :user1 AND f.receiver = :user2)
        OR (f.sender = :user2 AND f.receiver = :user1))
      AND f.relationshipStatus = :status
    """)
    Optional<Friend> areFriends(
            @Param("user1") User user1,
            @Param("user2") User user2,
            @Param("status") RelationshipStatus status
    );

    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE (f.sender = :user OR f.receiver = :user)
    AND f.relationshipStatus = :status
    AND f.favorite = true
""")
    List<Friend> findFavoriteFriends(
            @Param("user") User user,
            @Param("status") RelationshipStatus status
    );

    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE f.sender = :user
    OR f.receiver = :user
    """)
    List<Friend> findAllRelationships(User user);

    @Query("""
    SELECT f FROM Friend f
    WHERE (f.sender = :currentUser AND f.receiver.id IN :candidateIds)
       OR (f.receiver = :currentUser AND f.sender.id IN :candidateIds)
    """)
    List<Friend> findBetweenUserAndCandidates(User currentUser, List<Long> candidateIds);

    @Modifying
    @Query("delete from Friend relationship where relationship.sender.id = :userId")
    void deleteAllBySender_Id(Long userId);

    @Modifying
    @Query("delete from Friend relationship where relationship.receiver.id = :userId")
    void deleteAllByReceiver_Id(Long userId);
}