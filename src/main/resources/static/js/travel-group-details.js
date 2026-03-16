import { csrfHeaderName, csrfToken } from "./csrf.js";

const joinButton = document.querySelector('#join-travel-group-btn');
const leaveButton = document.querySelector('#leave-travel-group-btn');

joinButton?.addEventListener('click', async () => {
    const travelGroupId = joinButton.getAttribute('data-travel-group-id');

    const response = await fetch(`/api/travel-groups/${travelGroupId}/join`, {
        method: 'POST',
        headers: {
            [csrfHeaderName]: csrfToken
        }
    });

    if (response.ok) {
        window.location.reload();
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
        window.location.reload();
    } else {
        alert('Could not leave the travel group.');
    }
});