package kdg.be.com.integration4.repository;

import kdg.be.com.integration4.domain.Friend;
import kdg.be.com.integration4.domain.User;
import kdg.be.com.integration4.domain.enums.RelationshipStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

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
      AND f.relationshipStatus = kdg.be.com.integration4.domain.enums.RelationshipStatus.ACCEPTED
    """)
    List<Friend> findFriends(User user);


    @Query("""
    SELECT f FROM Friend f
    WHERE ((f.sender = :user1 AND f.receiver = :user2)
        OR (f.sender = :user2 AND f.receiver = :user1))
      AND f.relationshipStatus = kdg.be.com.integration4.domain.enums.RelationshipStatus.ACCEPTED
    """)
    Optional<Friend> areFriends(User user1, User user2);

    @Query("""
SELECT f FROM Friend f
JOIN FETCH f.sender
JOIN FETCH f.receiver
WHERE (f.sender = :user OR f.receiver = :user)
  AND f.relationshipStatus = kdg.be.com.integration4.domain.enums.RelationshipStatus.ACCEPTED
  AND f.favorite = true
""")
    List<Friend> findFavoriteFriends(User user);

    @Query("""
    SELECT f FROM Friend f
    JOIN FETCH f.sender
    JOIN FETCH f.receiver
    WHERE f.sender = :user
    OR f.receiver = :user
    """)
    List<Friend> findAllRelationships(User user);
}