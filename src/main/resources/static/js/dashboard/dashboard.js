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