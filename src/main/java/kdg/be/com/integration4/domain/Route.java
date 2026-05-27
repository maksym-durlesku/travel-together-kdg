package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import kdg.be.com.integration4.domain.enums.TransportType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table(name = "routes")
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "distance_km")
    private Double distanceKm;

    @Column(name = "baseline_emission_kg")
    private Double baselineEmissionKg = 0.0;

    @Column(name = "actual_emission_kg")
    private Double actualEmissionKg = 0.0;

    @Column(name = "saved_emission_kg")
    private Double savedEmissionKg = 0.0;

    @Column(name = "from_lat")
    private Double fromLat;

    @Column(name = "from_lon")
    private Double fromLon;

    @Column(name = "to_lat")
    private Double toLat;

    @Column(name = "to_lon")
    private Double toLon;

    @Column(columnDefinition = "TEXT")
    private String encodedPolyline;

    @Column(name = "duration")
    private String duration;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "route_times", joinColumns = @JoinColumn(name = "route_id"))
    @Column(name = "time_value")
    private List<String> timeList;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "route_transport_types", joinColumns = @JoinColumn(name = "route_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "transport_type")
    private List<TransportType> transportTypeList;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "route_locations", joinColumns = @JoinColumn(name = "route_id"))
    @Column(name = "location_value")
    private List<String> locationList;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(name = "route_transit_steps", joinColumns = @JoinColumn(name = "route_id"))
    private List<RouteTransitStep> transitSteps;
}