function formatDateTime(dateTimeString) {
    const date = new Date(dateTimeString);

    const day = String(date.getDate()).padStart(2, '0');
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const year = date.getFullYear();

    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');

    return `${day}/${month}/${year} ${hours}:${minutes}`;
}

const updateActivityForm = document.querySelector('#update-activity-form');

if (updateActivityForm) {

    updateActivityForm.addEventListener('submit', async (event) => {

        event.preventDefault();

        const activityId = updateActivityForm.dataset.activityId;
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

            status.textContent = "Saving...";

            const response = await fetch(`/api/activities/${activityId}`, {
                method: "PATCH",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify(jsonObj)
            });

            if (response.ok) {

                const updated = await response.json();

                status.textContent = "Activity updated successfully.";

                const titleElement = document.querySelector('#activity-title');
                const descriptionElement = document.querySelector('#activity-description');
                const startElement = document.querySelector('#activity-start');
                const endElement = document.querySelector('#activity-end');
                const verifiedElement = document.querySelector('#activity-verified');

                if (titleElement) titleElement.textContent = updated.title;
                if (descriptionElement) descriptionElement.textContent = updated.description;

                if (startElement && updated.startTime) {
                    startElement.textContent = formatDateTime(updated.startTime);
                }

                if (endElement && updated.endTime) {
                    endElement.textContent = formatDateTime(updated.endTime);
                }

                if (verifiedElement) {
                    verifiedElement.textContent = updated.verified;
                }

            }
            else if (response.status === 400) {

                status.textContent = "Validation failed.";
                alert("Validation failed.");

            }
            else if (response.status === 404) {

                status.textContent = "Activity not found.";
                alert("Activity not found.");

            }
            else {

                status.textContent = "Unexpected error.";
                alert("Unexpected error.");

            }

        }
        catch (error) {

            console.error(error);
            status.textContent = "Network error.";
            alert("Network error.");

        }

    });

}