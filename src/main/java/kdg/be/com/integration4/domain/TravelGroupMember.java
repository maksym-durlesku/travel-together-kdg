package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Embeddable
@AllArgsConstructor
@NoArgsConstructor
@EqualsAndHashCode
class TravelGroupMemberId implements Serializable {
    private Long user;
    private Long travelGroup;
}

@Entity
@Table(name ="travel_group_members")
@Getter @Setter
@AllArgsConstructor
@NoArgsConstructor
@IdClass(TravelGroupMemberId.class)
public class TravelGroupMember {
    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @Id
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_group_id", referencedColumnName = "id")
    private TravelGroup travelGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", referencedColumnName = "id")
    private Route route;
}
