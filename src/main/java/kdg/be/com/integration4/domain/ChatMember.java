package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
class ChatMemberId implements Serializable {
    private Long user;
    private Long chat;
}

@Entity
@Table(name = "chat_members")
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@IdClass(ChatMemberId.class)
public class ChatMember {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", referencedColumnName = "id")
    private Chat chat;
}
