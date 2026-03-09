const updateActivityForm = document.querySelector('#update-activity-form');

if (updateActivityForm) {
    updateActivityForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const activityId = window.location.pathname.split('/').pop();
        const status = document.querySelector('#update-activity-status');

        const title = document.querySelector('input[name="title"]').value;
        const description = document.querySelector('textarea[name="description"]').value;
        const locationId = Number(document.querySelector('select[name="locationId"]').value);
        const startTime = document.querySelector('input[name="startTime"]').value;
        const endTime = document.querySelector('input[name="endTime"]').value;
        const verified = document.querySelector('input[name="verified"]').checked;

        const jsonObj = {
            title,
            description,
            locationId,
            startTime,
            endTime,
            verified
        };

        try {
            if (status) {
                status.textContent = 'Saving...';
            }

            const response = await fetch(`/api/activities/${activityId}`, {
                method: 'PATCH',
                headers: {
                    Accept: 'application/json',
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify(jsonObj)
            });

            if (response.ok) {
                const updated = await response.json();

                if (status) {
                    status.textContent = 'Activity updated successfully.';
                }

                const titleElement = document.querySelector('#activity-title');
                if (titleElement) {
                    titleElement.textContent = updated.title;
                }

                const descriptionElement = document.querySelector('#activity-description');
                if (descriptionElement) {
                    descriptionElement.textContent = updated.description;
                }

            } else if (response.status === 400) {
                if (status) {
                    status.textContent = 'Validation failed. Check your input.';
                }
                alert('Validation failed. Check your input.');
            } else if (response.status === 404) {
                if (status) {
                    status.textContent = 'Activity not found.';
                }
                alert('Activity not found.');
            } else {
                if (status) {
                    status.textContent = 'Unexpected error.';
                }
                alert(`Unexpected error: ${response.status}`);
            }
        } catch (error) {
            console.error(error);

            if (status) {
                status.textContent = 'Network or server error.';
            }

            alert('Network or server error.');
        }
    });
}