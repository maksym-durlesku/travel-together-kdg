import { csrfHeaderName, csrfToken } from "../csrf.js";

const joinButton = document.querySelector('#join-travel-group-btn');
const leaveButton = document.querySelector('#leave-travel-group-btn');
const deleteButton = document.querySelector('#delete-travel-group-btn');
const memberCount = document.querySelector('#member-count');
const membersList = document.querySelector('#members-list');
const openChatButton = document.querySelector('#open-chat-btn');
const updateTravelGroupForm = document.querySelector('#update-travel-group-form');
const shareLocationBtn = document.querySelector('#share-location-btn');

function formatTransportType(type) {
    if (!type) return '';

    return type
        .toLowerCase()
        .split('_')
        .map(part => part.charAt(0).toUpperCase() + part.slice(1))
        .join(' ');
}

joinButton?.addEventListener('click', async () => {
    const travelGroupId = joinButton.getAttribute('data-travel-group-id');

    const response = await fetch(`/api/travel-groups/${travelGroupId}/join`, {
        method: 'POST',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (response.ok) {
        const data = await response.json();

        memberCount.textContent = data.memberCount;

        membersList.innerHTML = data.members.map(member =>
            `<li>
                <a href="/profile/${member.id}">
                    ${member.name}
                </a>
            </li>`
        ).join('');

        joinButton.classList.add('d-none');
        leaveButton.classList.remove('d-none');
        openChatButton.classList.remove('d-none');

        shareLocationBtn?.classList.remove('d-none');

        document
            .querySelector('#shared-locations-card')
            ?.classList.remove('d-none');

        await loadSharedLocations();
    } else {
        alert('Could not join the travel group.');
    }
});

leaveButton?.addEventListener('click', async () => {
    const travelGroupId = leaveButton.getAttribute('data-travel-group-id');

    const response = await fetch(`/api/travel-groups/${travelGroupId}/leave`, {
        method: 'DELETE',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (response.ok) {
        const data = await response.json();

        memberCount.textContent = data.memberCount;

        membersList.innerHTML = data.members.map(member =>
            `<li>
                <a href="/profile/${member.id}">
                    ${member.name}
                </a>
            </li>`
        ).join('');

        leaveButton.classList.add('d-none');
        joinButton.classList.remove('d-none');
        openChatButton.classList.add('d-none');

        shareLocationBtn?.classList.add('d-none');

        document
            .querySelector('#shared-locations-card')
            ?.classList.add('d-none');
    } else {
        alert('Could not leave the travel group.');
    }
});

deleteButton?.addEventListener('click', async () => {
    const travelGroupId = deleteButton.getAttribute('data-travel-group-id');

    const confirmed = confirm('Are you sure you want to delete this travel group?');

    if (!confirmed) {
        return;
    }

    const response = await fetch(`/api/travel-groups/${travelGroupId}`, {
        method: 'DELETE',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (response.ok) {
        window.location.href = '/travel-groups';
    } else if (response.status === 403) {
        alert('You are not allowed to delete this travel group.');
    } else {
        alert('Could not delete the travel group.');
    }
});

updateTravelGroupForm?.addEventListener('submit', async (event) => {
    event.preventDefault();

    const travelGroupId = updateTravelGroupForm.dataset.travelGroupId;
    const isAdmin = updateTravelGroupForm.dataset.isAdmin === 'true';

    const endpoint = isAdmin
        ? `/api/travel-groups/${travelGroupId}`
        : `/api/travel-groups/${travelGroupId}/own`;

    const status = document.querySelector('#update-travel-group-status');

    const transportType = document.querySelector('#transportType')?.value ?? '';

    const activitySelect = document.querySelector('#activityId');
    const activityId = activitySelect?.value ?? '';

    const departureInput = document.querySelector('#departureLocation');

    const fromLat = parseFloat(document.querySelector('#lat')?.value);
    const fromLon = parseFloat(document.querySelector('#lon')?.value);

    if (!transportType || !activityId || !isFinite(fromLat) || !isFinite(fromLon)) {
        status.textContent = 'Please select a valid transport, activity, and address.';
        alert('Please select a valid address from the suggestions.');
        return;
    }

    const jsonObj = {
        transportType,
        activityId: Number(activityId),
        fromLat,
        fromLon
    };

    try {
        status.textContent = 'Saving...';

        const response = await fetch(endpoint, {
            method: 'PATCH',
            headers: {
                'Accept': 'application/json',
                'Content-Type': 'application/json',
                [csrfHeaderName]: csrfToken
            },
            body: JSON.stringify(jsonObj)
        });

        if (response.ok) {

            const data = await response.json();

            status.textContent = 'Travel group updated successfully.';

            document.querySelector('#travel-group-transport')
                ?.replaceChildren(document.createTextNode(data.transportTypeLabel));

            document.querySelector('#travel-group-activity')
                ?.replaceChildren(document.createTextNode(data.activityTitle));

            document.querySelector('#travel-group-from')
                ?.replaceChildren(document.createTextNode(data.fromLocation));

            document.querySelector('#route-distance')
                ?.replaceChildren(
                    document.createTextNode(
                        data.distanceKm
                            ? `${data.distanceKm.toFixed(1)} km`
                            : 'Unknown'
                    )
                );

            document.querySelector('#route-duration')
                ?.replaceChildren(
                    document.createTextNode(
                        data.duration ?? 'Unknown'
                    )
                );

            document.querySelector('#route-co2')
                ?.replaceChildren(
                    document.createTextNode(
                        data.savedEmissionKg
                            ? `${data.savedEmissionKg.toFixed(2)} kg`
                            : '0 kg'
                    )
                );

            document.querySelector('#route-transport')
                ?.replaceChildren(
                    document.createTextNode(
                        data.transportTypeLabel
                    )
                );

            document.querySelector('#route-location')
                ?.replaceChildren(
                    document.createTextNode(
                        `From ${data.fromLocation} → ${data.toLocation}`
                    )
                );

            updateMap(data);

            updateTransitSchedule(data.transitSteps);
        }
         else if (response.status === 400) {
            status.textContent = 'Validation failed.';
            alert('Validation failed.');
        } else if (response.status === 403) {
            status.textContent = 'Forbidden.';
            alert('You are not allowed to update this travel group.');
        } else if (response.status === 404) {
            status.textContent = 'Travel group not found.';
            alert('Travel group not found.');
        } else {
            const errorText = await response.text();
            console.error(errorText);

            status.textContent = 'Unexpected error.';
            alert('Unexpected error.');
        }
    } catch (error) {
        console.error(error);

        status.textContent = 'Network error.';
        alert('Network error.');
    }
});

function updateMap(data) {

    const mapElement =
        document.getElementById('travelGroupMap');

    if (!mapElement) {
        return;
    }

    mapElement.dataset.fromLat = data.fromLat;
    mapElement.dataset.fromLon = data.fromLon;
    mapElement.dataset.toLat = data.toLat;
    mapElement.dataset.toLon = data.toLon;
    mapElement.dataset.transport =
        data.transportTypeLabel;

    window.initTravelGroupMap();
}

function updateTransitSchedule(transitSteps) {

    const container =
        document.querySelector(
            '#transit-steps-container'
        );

    const section =
        document.querySelector(
            '#transit-schedule-section'
        );

    if (!container || !section) {
        return;
    }

    if (!transitSteps || transitSteps.length === 0) {

        section.classList.add('d-none');
        container.innerHTML = '';

        return;
    }

    section.classList.remove('d-none');

    container.innerHTML = transitSteps.map(step => {

        const isWalking =
            step.mode === 'WALKING';

        let iconHtml = '';

        switch (step.vehicle) {

            case 'BUS':
                iconHtml =
                    '<i class="bi bi-bus-front-fill"></i>';
                break;

            case 'TRAIN':
                iconHtml =
                    '<i class="bi bi-train-front-fill"></i>';
                break;

            case 'TRAM':
                iconHtml =
                    '<i class="bi bi-train-lightrail-front-fill"></i>';
                break;

            case 'METRO':
                iconHtml =
                    '<i class="bi bi-subway"></i>';
                break;

            default:
                iconHtml =
                    '<i class="bi bi-person-walking"></i>';
        }

        return `
            <div class="card border-0 shadow-sm mb-3 transit-step-card">

                <div class="card-body">

                    <div class="d-flex justify-content-between align-items-start mb-4">

                        <div>

                            <div class="fw-bold fs-5 d-flex align-items-center gap-2 flex-wrap">

                                <span class="badge ${isWalking ? 'bg-success' : 'bg-dark'}">

                                    ${iconHtml}

                                    <span>
                                        ${step.vehicle ?? step.mode}
                                    </span>

                                </span>

                                ${
            step.line
                ? `
                                            <span class="text-primary fw-semibold">
                                                ${step.line}
                                            </span>
                                        `
                : ''
        }

                            </div>

                            <div class="text-muted mt-2 small d-flex flex-column gap-1">

                                <div class="d-flex align-items-center gap-2">

                                    <i class="bi bi-clock-fill"></i>

                                    <span>
                                        ${step.duration ?? ''}
                                    </span>

                                    ${
            step.stops > 0
                ? `
                                                <span>
                                                    • ${step.stops} stops
                                                </span>
                                            `
                : ''
        }

                                </div>

                                ${
            step.departureTime
                ? `
                                            <div class="transit-time-range d-flex align-items-center gap-2">

                                                <i class="bi bi-arrow-right-circle-fill text-primary"></i>

                                                <span>
                                                    ${step.departureTime}
                                                </span>

                                                →

                                                <span>
                                                    ${step.arrivalTime}
                                                </span>

                                            </div>
                                        `
                : ''
        }

                            </div>

                        </div>

                    </div>

                    ${
            !isWalking
                ? `
                                <div class="transit-route-visual">

                                    <div class="transit-point">

                                        <div class="transit-circle start-circle"></div>

                                        <div class="transit-content">

                                            <div class="fw-semibold d-flex align-items-center gap-2">

                                                <i class="bi bi-play-circle-fill text-success"></i>

                                                Departure

                                            </div>

                                            <div class="text-muted">

                                                ${step.departureStop ?? ''}

                                            </div>

                                        </div>

                                    </div>

                                    <div class="transit-line"></div>

                                    <div class="transit-point">

                                        <div class="transit-circle end-circle"></div>

                                        <div class="transit-content">

                                            <div class="fw-semibold d-flex align-items-center gap-2">

                                                <i class="bi bi-flag-fill text-danger"></i>

                                                Arrival

                                            </div>

                                            <div class="text-muted">

                                                ${step.arrivalStop ?? ''}

                                            </div>

                                        </div>

                                    </div>

                                </div>
                            `
                : `
                                <div class="mt-3 text-success fw-semibold d-flex align-items-center gap-2">

                                    <i class="bi bi-person-walking"></i>

                                    Walk for

                                    <span>
                                        ${step.duration}
                                    </span>

                                </div>
                            `
        }

                </div>

            </div>
        `;
    }).join('');
}

window.initTravelGroupMap = function () {
    const mapElement = document.getElementById("travelGroupMap");

    if (!mapElement) {
        return;
    }

    const fromLat = parseFloat(mapElement.dataset.fromLat);
    const fromLon = parseFloat(mapElement.dataset.fromLon);
    const toLat = parseFloat(mapElement.dataset.toLat);
    const toLon = parseFloat(mapElement.dataset.toLon);
    const transport = mapElement.dataset.transport;

    if (!isFinite(fromLat) || !isFinite(fromLon) || !isFinite(toLat) || !isFinite(toLon)) {
        console.error("Invalid route coordinates.");
        return;
    }

    const map = new google.maps.Map(mapElement, {
        zoom: 7,
        center: {
            lat: fromLat,
            lng: fromLon
        }
    });
    loadSharedLocationMarkers(map)


    const directionsService = new google.maps.DirectionsService();

    const directionsRenderer = new google.maps.DirectionsRenderer({
        suppressMarkers: false
    });

    directionsRenderer.setMap(map);

    let travelMode = google.maps.TravelMode.DRIVING;

    if (transport === "Walk") {
        travelMode = google.maps.TravelMode.WALKING;
    }

    if (transport === "Cycle") {
        travelMode = google.maps.TravelMode.BICYCLING;
    }

    if (transport === "Public Transport") {
        travelMode = google.maps.TravelMode.TRANSIT;
    }

    directionsService.route(
        {
            origin: {
                lat: fromLat,
                lng: fromLon
            },
            destination: {
                lat: toLat,
                lng: toLon
            },
            travelMode: travelMode
        },
        (result, googleStatus) => {
            if (googleStatus === "OK") {
                directionsRenderer.setDirections(result);
            } else {
                console.error("Could not load route on map:", googleStatus);

                new google.maps.Marker({
                    position: {
                        lat: fromLat,
                        lng: fromLon
                    },
                    map,
                    title: "Start"
                });

                new google.maps.Marker({
                    position: {
                        lat: toLat,
                        lng: toLon
                    },
                    map,
                    title: "Destination"
                });
            }
        }
    );
};

shareLocationBtn?.addEventListener("click", () => {

    const travelGroupId =
        joinButton?.dataset.travelGroupId
        || leaveButton?.dataset.travelGroupId;

    if (!navigator.geolocation) {
        alert("Geolocation not supported.");
        return;
    }

    navigator.geolocation.getCurrentPosition(
        async position => {

            const response = await fetch(
                `/api/travel-groups/${travelGroupId}/location`,
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        [csrfHeaderName]: csrfToken
                    },
                    body: JSON.stringify({
                        latitude: position.coords.latitude,
                        longitude: position.coords.longitude
                    })
                }
            );

            if (response.ok) {
                alert("Location shared.");
                loadSharedLocations();

            }
        },
        () => {
            alert("Could not get location.");
        }
    );
});

async function getAddressFromCoordinates(
    latitude,
    longitude
) {

    return new Promise((resolve) => {

        const geocoder =
            new google.maps.Geocoder();

        geocoder.geocode(
            {
                location: {
                    lat: latitude,
                    lng: longitude
                }
            },
            (results, status) => {

                console.log("GEOCODER STATUS:", status);
                console.log(results);

                if (
                    status === "OK" &&
                    results &&
                    results.length > 0
                ) {

                    resolve(
                        results[0].formatted_address
                    );

                } else {

                    resolve(
                        "Address not available"
                    );
                }
            }
        );
    });
}

async function loadSharedLocations() {

    const container =
        document.querySelector(
            "#shared-locations-list"
        );

    if (!container) return;

    const travelGroupId =
        joinButton?.dataset.travelGroupId
        || leaveButton?.dataset.travelGroupId;

    const response = await fetch(
        `/api/travel-groups/${travelGroupId}/locations`
    );

    if (!response.ok) return;

    const locations =
        await response.json();

    if (locations.length === 0) {

        container.innerHTML =
            "No locations shared yet.";

        return;
    }
    const locationCards =
        await Promise.all(

            locations.map(
                async location => {

                    const address =
                        await getAddressFromCoordinates(
                            location.latitude,
                            location.longitude
                        );

                    return `
                    <div class="mb-3">

                        <strong>
                            ${location.userName}
                        </strong>

                        <br>

                        <span class="text-muted">
                            ${address}
                        </span>

                    </div>
                `;
                }
            )
        );

    container.innerHTML =
        locationCards.join('');
}
if (
    shareLocationBtn &&
    leaveButton &&
    !leaveButton.classList.contains('d-none')
) {
    loadSharedLocations();
}

async function loadSharedLocationMarkers(map) {

    const travelGroupId =
        joinButton?.dataset.travelGroupId
        || leaveButton?.dataset.travelGroupId;

    if (!travelGroupId) return;

    const response = await fetch(
        `/api/travel-groups/${travelGroupId}/locations`
    );

    if (!response.ok) return;

    const locations = await response.json();

    locations.forEach(location => {

        const infoWindow = new google.maps.InfoWindow({
            content: `<strong>${location.userName}</strong>`
        });

        const marker = new google.maps.Marker({
            position: {
                lat: location.latitude,
                lng: location.longitude
            },
            map
        });

        marker.addListener("mouseover", () =>
            infoWindow.open({ anchor: marker, map })
        );

        marker.addListener("mouseout", () =>
            infoWindow.close()
        );
    });
}