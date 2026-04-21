import { csrfHeaderName, csrfToken } from "../csrf.js";

const deleteButtons = document.querySelectorAll('.delete-activity-button');

deleteButtons.forEach(button => {
    const activityId = button.getAttribute('data-activity-id');

    button.addEventListener('click', async (event) => {
        event.preventDefault();

        const confirmed = confirm('Are you sure you want to delete this activity?');
        if (!confirmed) {
            return;
        }

        try {
            const response = await fetch(`/api/activities/${activityId}`, {
                method: 'DELETE',
                headers: {
                    'Accept': 'application/json',
                    [csrfHeaderName]: csrfToken
                }
            });

            if (response.status === 204) {
                document.querySelector(`#activity-${activityId}`)?.remove();
            } else if (response.status === 403) {
                alert('Forbidden. CSRF token missing or invalid.');
            } else if (response.status === 404) {
                alert('Activity not found.');
            } else {
                alert('Error deleting activity.');
            }
        } catch (error) {
            console.error(error);
            alert('Network error.');
        }
    });
});