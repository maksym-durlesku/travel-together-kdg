import { csrfHeaderName, csrfToken } from "../csrf.js";

const joinButton = document.querySelector('#join-travel-group-btn');
const leaveButton = document.querySelector('#leave-travel-group-btn');
const deleteButton = document.querySelector('#delete-travel-group-btn');
const memberCount = document.querySelector('#member-count');
const membersList = document.querySelector('#members-list');
const openChatButton = document.querySelector('#open-chat-btn');
const updateTravelGroupForm = document.querySelector('#update-travel-group-form');

function formatTransportType(type) {
    if (!type) return '';

    return type
        .toLowerCase()
        .split('_')
        .map(part => part.charAt(0).toUpperCase() + part.slice(1))
        .join(' ');
}

joinButton?.addEventListener('click', async () => {

    const travelGroupId =
        joinButton.getAttribute('data-travel-group-id');

    const response = await fetch(
        `/api/travel-groups/${travelGroupId}/join`,
        {
            method: 'POST',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        }
    );

    if (response.ok) {

        const data = await response.json();

        memberCount.textContent =
            data.memberCount;

        membersList.innerHTML =
            data.members.map(member =>
                `<li>
                    <a href="/profile/${member.id}">
                        ${member.name}
                    </a>
                </li>`
            ).join('');

        joinButton.classList.add('d-none');
        leaveButton.classList.remove('d-none');
        openChatButton.classList.remove('d-none');

    } else {

        alert('Could not join the travel group.');
    }
});

leaveButton?.addEventListener('click', async () => {

    const travelGroupId =
        leaveButton.getAttribute('data-travel-group-id');

    const response = await fetch(
        `/api/travel-groups/${travelGroupId}/leave`,
        {
            method: 'DELETE',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        }
    );

    if (response.ok) {

        const data = await response.json();

        memberCount.textContent =
            data.memberCount;

        membersList.innerHTML =
            data.members.map(member =>
                `<li>
                    <a href="/profile/${member.id}">
                        ${member.name}
                    </a>
                </li>`
            ).join('');

        leaveButton.classList.add('d-none');
        joinButton.classList.remove('d-none');
        openChatButton.classList.add('d-none');

    } else {

        alert('Could not leave the travel group.');
    }
});

deleteButton?.addEventListener('click', async () => {

    const travelGroupId =
        deleteButton.getAttribute('data-travel-group-id');

    const confirmed =
        confirm('Are you sure you want to delete this travel group?');

    if (!confirmed) {
        return;
    }

    const response = await fetch(
        `/api/travel-groups/${travelGroupId}`,
        {
            method: 'DELETE',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        }
    );

    if (response.ok) {

        window.location.href =
            '/travel-groups';

    } else if (response.status === 403) {

        alert('You are not allowed to delete this travel group.');

    } else {

        alert('Could not delete the travel group.');
    }
});

updateTravelGroupForm?.addEventListener('submit', async (event) => {

    event.preventDefault();

    const travelGroupId =
        updateTravelGroupForm.dataset.travelGroupId;

    const isAdmin =
        updateTravelGroupForm.dataset.isAdmin === 'true';

    const endpoint = isAdmin
        ? `/api/travel-groups/${travelGroupId}`
        : `/api/travel-groups/${travelGroupId}/own`;

    const status =
        document.querySelector('#update-travel-group-status');

    const transportType =
        document.querySelector('#transportType')?.value ?? '';

    const activitySelect =
        document.querySelector('#activityId');

    const activityId =
        activitySelect?.value ?? '';

    const fromLat =
        parseFloat(document.querySelector('#lat')?.value);

    const fromLon =
        parseFloat(document.querySelector('#lon')?.value);

    if (
        !transportType ||
        !activityId ||
        !isFinite(fromLat) ||
        !isFinite(fromLon)
    ) {

        status.textContent =
            'Please select a valid transport, activity, and location.';

        alert(
            'Please select a valid transport, activity, and location.'
        );

        return;
    }

    const jsonObj = {
        transportType,
        activityId: Number(activityId),
        fromLat,
        fromLon
    };

    try {

        status.textContent =
            'Saving...';

        const response = await fetch(
            endpoint,
            {
                method: 'PATCH',
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json',
                    [csrfHeaderName]: csrfToken
                },
                body: JSON.stringify(jsonObj)
            }
        );

        if (response.ok) {

            const updated =
                await response.json();

            status.textContent =
                'Travel group updated successfully.';

            const transportEl =
                document.querySelector('#travel-group-transport');

            const activityEl =
                document.querySelector('#travel-group-activity');

            const fromEl =
                document.querySelector('#travel-group-from');

            if (transportEl) {
                transportEl.textContent =
                    formatTransportType(updated.transportType);
            }

            if (activityEl && activitySelect) {
                activityEl.textContent =
                    activitySelect.options[
                        activitySelect.selectedIndex
                        ].text;
            }

            if (fromEl) {
                fromEl.textContent =
                    `${fromLat.toFixed(5)}, ${fromLon.toFixed(5)}`;
            }

        } else if (response.status === 400) {

            status.textContent =
                'Validation failed.';

            alert('Validation failed.');

        } else if (response.status === 403) {

            status.textContent =
                'Forbidden.';

            alert(
                'You are not allowed to update this travel group.'
            );

        } else if (response.status === 404) {

            status.textContent =
                'Travel group not found.';

            alert('Travel group not found.');

        } else {

            const errorText =
                await response.text();

            console.error(errorText);

            status.textContent =
                'Unexpected error.';

            alert('Unexpected error.');
        }

    } catch (error) {

        console.error(error);

        status.textContent =
            'Network error.';

        alert('Network error.');
    }
});

window.initTravelGroupMap = function () {

    const mapElement =
        document.getElementById("travelGroupMap");

    if (!mapElement) {
        return;
    }

    const fromLat =
        parseFloat(mapElement.dataset.fromLat);

    const fromLon =
        parseFloat(mapElement.dataset.fromLon);

    const toLat =
        parseFloat(mapElement.dataset.toLat);

    const toLon =
        parseFloat(mapElement.dataset.toLon);

    const transport =
        mapElement.dataset.transport;

    const map = new google.maps.Map(
        mapElement,
        {
            zoom: 7,
            center: {
                lat: fromLat,
                lng: fromLon
            }
        }
    );

    const directionsService =
        new google.maps.DirectionsService();

    const directionsRenderer =
        new google.maps.DirectionsRenderer({
            suppressMarkers: false
        });

    directionsRenderer.setMap(map);

    let travelMode =
        google.maps.TravelMode.DRIVING;

    if (transport === "Walk") {

        travelMode =
            google.maps.TravelMode.WALKING;
    }

    if (transport === "Cycle") {

        travelMode =
            google.maps.TravelMode.BICYCLING;
    }

    if (transport === "Public Transport") {

        travelMode =
            google.maps.TravelMode.TRANSIT;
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

        (result, status) => {

            if (status === "OK") {

                directionsRenderer
                    .setDirections(result);

            } else {

                console.error(status);
            }
        }
    );
};