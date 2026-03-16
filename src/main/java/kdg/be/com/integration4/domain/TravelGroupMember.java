package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import lombok.*;

import java.io.Serializable;

@Entity
@Table(name = "travel_group_members")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@IdClass(TravelGroupMember.TravelGroupMemberId.class)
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

    @Embeddable
    @AllArgsConstructor
    @NoArgsConstructor
    @EqualsAndHashCode
    public static class TravelGroupMemberId implements Serializable {
        private Long user;
        private Long travelGroup;
    }
}