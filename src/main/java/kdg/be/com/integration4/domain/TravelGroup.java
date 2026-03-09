package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import kdg.be.com.integration4.domain.enums.TransportType;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "travel_groups")
public class TravelGroup {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type")
    private TransportType transportType;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "activity_id", referencedColumnName = "id")
    private Activity activity;

    @OneToMany(mappedBy = "travelGroup", fetch = FetchType.LAZY)
    private List<TravelGroupMember> participants;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "route_id", referencedColumnName = "id", unique = true)
    private Route route;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creator_id", referencedColumnName = "id")
    private User creator;

    public TravelGroup() {}

    public TravelGroup(Long id,
                       TransportType transportType,
                       LocalDateTime createdAt,
                       Activity activity,
                       List<TravelGroupMember> participants,
                       Route route,
                       User creator) {
        this.id = id;
        this.transportType = transportType;
        this.createdAt = createdAt;
        this.activity = activity;
        this.participants = participants;
        this.route = route;
        this.creator = creator;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TransportType getTransportType() {
        return transportType;
    }

    public void setTransportType(TransportType transportType) {
        this.transportType = transportType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Activity getActivity() {
        return activity;
    }

    public void setActivity(Activity activity) {
        this.activity = activity;
    }

    public List<TravelGroupMember> getParticipants() {
        return participants;
    }

    public void setParticipants(List<TravelGroupMember> participants) {
        this.participants = participants;
    }

    public Route getRoute() {
        return route;
    }

    public void setRoute(Route route) {
        this.route = route;
    }

    public User getCreator() {
        return creator;
    }

    public void setCreator(User creator) {
        this.creator = creator;
    }

}
