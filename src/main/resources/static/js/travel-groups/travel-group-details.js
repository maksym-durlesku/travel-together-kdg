import { csrfHeaderName, csrfToken } from "../csrf.js";

const joinButton = document.querySelector('#join-travel-group-btn');
const leaveButton = document.querySelector('#leave-travel-group-btn');
const deleteButton = document.querySelector('#delete-travel-group-btn');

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