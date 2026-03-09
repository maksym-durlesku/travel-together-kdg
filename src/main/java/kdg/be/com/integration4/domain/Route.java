package kdg.be.com.integration4.domain;

import jakarta.persistence.*;
import kdg.be.com.integration4.domain.enums.TransportType;

import java.util.List;

@Entity
@Table(name = "routes")
public class Route {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "baseline_emission")
    private Double baselineEmission;

    @Column(name = "actual_emission")
    private Double actualEmission;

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

    public Route() {
    }

    public Route(Long id,
                 Double baselineEmission,
                 Double actualEmission,
                 List<String> timeList,
                 List<TransportType> transportTypeList,
                 List<String> locationList) {
        this.id = id;
        this.baselineEmission = baselineEmission;
        this.actualEmission = actualEmission;
        this.timeList = timeList;
        this.transportTypeList = transportTypeList;
        this.locationList = locationList;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Double getBaselineEmission() {
        return baselineEmission;
    }

    public void setBaselineEmission(Double baselineEmission) {
        this.baselineEmission = baselineEmission;
    }

    public Double getActualEmission() {
        return actualEmission;
    }

    public void setActualEmission(Double actualEmission) {
        this.actualEmission = actualEmission;
    }

    public List<String> getTimeList() {
        return timeList;
    }

    public void setTimeList(List<String> timeList) {
        this.timeList = timeList;
    }

    public List<TransportType> getTransportTypeList() {
        return transportTypeList;
    }

    public void setTransportTypeList(List<TransportType> transportTypeList) {
        this.transportTypeList = transportTypeList;
    }

    public List<String> getLocationList() {
        return locationList;
    }

    public void setLocationList(List<String> locationList) {
        this.locationList = locationList;
    }
}
