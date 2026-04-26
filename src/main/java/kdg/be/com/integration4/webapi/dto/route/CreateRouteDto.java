package kdg.be.com.integration4.webapi.dto.route;

import kdg.be.com.integration4.domain.enums.TransportType;

public record CreateRouteDto(
        double fromLat,
        double fromLon,
        double toLat,
        double toLon,
        int participants,
        TransportType transportType
) {}