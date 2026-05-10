import { csrfHeaderName, csrfToken } from "../csrf.js";

const joinButton =
    document.querySelector('#join-travel-group-btn');

const leaveButton =
    document.querySelector('#leave-travel-group-btn');

const deleteButton =
    document.querySelector('#delete-travel-group-btn');

const memberCount =
    document.querySelector('#member-count');

const membersList =
    document.querySelector('#members-list');

const openChatButton =
    document.querySelector('#open-chat-btn');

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