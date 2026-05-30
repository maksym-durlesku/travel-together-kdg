import { csrfHeaderName, csrfToken } from "../csrf.js";

document.addEventListener('click', async (event) => {
    const button = event.target.closest('.add-dashboard-friend-btn');

    if (!button) {
        return;
    }

    const userId = button.getAttribute('data-user-id');

    if (!userId) {
        return;
    }

    button.disabled = true;
    const oldText = button.textContent;
    button.textContent = 'Sending...';

    try {
        const response = await fetch(`/api/friends/request/${userId}`, {
            method: 'POST',
            headers: {
                [csrfHeaderName]: csrfToken
            }
        });

        if (response.ok) {
            button.classList.remove('btn-success');
            button.classList.add('btn-secondary');
            button.textContent = 'Request Sent';
            return;
        }

        button.disabled = false;
        button.textContent = oldText;
        alert('Could not send friend request.');
    } catch (error) {
        console.error(error);
        button.disabled = false;
        button.textContent = oldText;
        alert('Network error.');
    }
});

document.addEventListener('click', async (event) => {

    const joinButton =
        event.target.closest('.join-dashboard-group-btn');

    if (!joinButton) {
        return;
    }

    const groupId =
        joinButton.dataset.groupId;

    joinButton.disabled = true;

    try {

        const response = await fetch(
            `/api/travel-groups/${groupId}/join`,
            {
                method: 'POST',
                headers: {
                    [csrfHeaderName]: csrfToken
                }
            }
        );

        if (response.ok) {

            joinButton.textContent = 'Joined';
            joinButton.classList.remove('btn-success');
            joinButton.classList.add('btn-secondary');

            return;
        }

        joinButton.disabled = false;
        alert('Could not join group.');

    } catch (error) {

        console.error(error);

        joinButton.disabled = false;
        alert('Network error.');
    }
});