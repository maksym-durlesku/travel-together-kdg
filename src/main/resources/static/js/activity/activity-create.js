import { csrfHeaderName, csrfToken } from "../csrf.js";

const createActivityForm = document.querySelector('#create-activity-form');

if (createActivityForm) {
    createActivityForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const title = document.querySelector('#title')?.value ?? '';
        const description = document.querySelector('#description')?.value ?? '';
        const location = document.querySelector('#location')?.value ?? '';
        const lat = parseFloat(document.querySelector('#lat')?.value);
        const lon = parseFloat(document.querySelector('#lon')?.value);
        const startTime = document.querySelector('#startTime')?.value || null;
        const endTime = document.querySelector('#endTime')?.value || null;
        const verified = document.querySelector('#verified')?.checked ?? false;

        if (!location.trim() || !isFinite(lat) || !isFinite(lon)) {
            alert('Please select a valid location from the suggestions.');
            return;
        }

        if (startTime && endTime && new Date(endTime) <= new Date(startTime)) {
            alert('End time must be after start time.');
            return;
        }

        const jsonObj = {
            title,
            description,
            location: {
                label: location,
                latitude: lat,
                longitude: lon
            },
            startTime,
            endTime,
            verified
        };

        try {
            const response = await fetch('/api/activities', {
                method: 'POST',
                body: JSON.stringify(jsonObj),
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json',
                    [csrfHeaderName]: csrfToken
                }
            });

            if (response.ok) {
                const created = await response.json();

                const result = document.querySelector('#create-result');
                if (result) {
                    result.classList.remove('d-none');
                    result.innerHTML = `
                        Activity created: <b>${escapeHtml(created.title)}</b>
                        <br>
                        <a href="/activities/${created.id}">Open details</a>
                    `;
                }

                createActivityForm.reset();
            } else if (response.status === 400) {
                alert('Bad request. Check the form fields.');
            } else if (response.status === 403) {
                alert('Forbidden. CSRF token missing or invalid.');
            } else {
                const errorText = await response.text();
                console.error('Error response:', response.status, errorText);
                alert(`Error creating activity: ${response.status} - ${errorText}`);
            }
        } catch (error) {
            console.error(error);
            alert('Network error.');
        }
    });
}

function escapeHtml(str) {
    return String(str)
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#039;');
}