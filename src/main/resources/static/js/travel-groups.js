import { csrfHeaderName, csrfToken } from "./csrf.js";

const deleteButtons = document.querySelectorAll('.delete-travel-group-btn');

deleteButtons.forEach(button => {
    const travelGroupId = button.getAttribute('data-travel-group-id');

    button.addEventListener('click', async () => {
        const confirmed = confirm('Are you sure you want to delete this travel group?');
        if (!confirmed) {
            return;
        }

        try {
            const response = await fetch(`/api/travel-groups/${travelGroupId}`, {
                method: 'DELETE',
                headers: {
                    'Accept': 'application/json',
                    [csrfHeaderName]: csrfToken
                }
            });

            if (response.status === 204) {
                const card = document.querySelector(`#travel-group-${travelGroupId}`);
                if (card) {
                    card.remove();
                }
            } else if (response.status === 403) {
                alert('Forbidden. CSRF token missing or invalid.');
            } else if (response.status === 404) {
                alert('Travel group not found.');
            } else {
                alert('Error deleting travel group.');
            }
        } catch (error) {
            console.error(error);
            alert('Network error.');
        }
    });
});