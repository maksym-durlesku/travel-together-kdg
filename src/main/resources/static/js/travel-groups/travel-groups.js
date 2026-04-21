import { csrfHeaderName, csrfToken } from "../csrf.js";

const deleteButtons = document.querySelectorAll('.delete-group-button');

deleteButtons.forEach(button => {
    const groupId = button.getAttribute('data-group-id');

    button.addEventListener('click', async (event) => {
        event.preventDefault();

        const confirmed = confirm('Are you sure you want to delete this travel group?');
        if (!confirmed) return;

        try {
            const response = await fetch(`/api/travel-groups/${groupId}`, {
                method: 'DELETE',
                headers: {
                    'Accept': 'application/json',
                    [csrfHeaderName]: csrfToken
                }
            });

            if (response.status === 204) {
                document.querySelector(`#travel-group-${groupId}`)?.remove();
            } else if (response.status === 403) {
                alert('You are not allowed to delete this travel group.');
            } else {
                alert('Error deleting travel group.');
            }
        } catch (error) {
            console.error(error);
            alert('Network error.');
        }
    });
});