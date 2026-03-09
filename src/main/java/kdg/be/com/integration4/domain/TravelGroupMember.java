package kdg.be.com.integration4.domain;

import jakarta.persistence.*;

@Entity
@Table(
        name = "travel_group_members",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uc_travel_group_member",
                        columnNames = {"user_id", "travel_group_id"}
                )
        }
)
public class TravelGroupMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "id")
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "travel_group_id", referencedColumnName = "id")
    private TravelGroup travelGroup;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", referencedColumnName = "id")
    private Route route;


    public TravelGroupMember() {}

    public TravelGroupMember(Long id,
                             User user,
                             TravelGroup travelGroup,
                             Route route) {
        this.id = id;
        this.user = user;
        this.travelGroup = travelGroup;
        this.route = route;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public TravelGroup getTravelGroup() {
        return travelGroup;
    }

    public void setTravelGroup(TravelGroup travelGroup) {
        this.travelGroup = travelGroup;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }
}
