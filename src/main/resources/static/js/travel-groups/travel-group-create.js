import { csrfHeaderName, csrfToken } from "../csrf.js";

const createTravelGroupForm = document.querySelector('#create-travel-group-form');

if (createTravelGroupForm) {
    createTravelGroupForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const transportType = document.querySelector('#transportType')?.value ?? '';
        const activityId = document.querySelector('#activityId')?.value ?? '';
        const fromLat = parseFloat(document.querySelector('#lat')?.value);
        const fromLon = parseFloat(document.querySelector('#lon')?.value);

        if (!transportType || !activityId || !isFinite(fromLat) || !isFinite(fromLon)) {
            alert('Please select a valid location.');
            return;
        }

        const jsonObj = {
            transportType,
            activityId: Number(activityId),
            fromLat,
            fromLon
        };

        try {
            const response = await fetch('/api/travel-groups', {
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
                        Travel group created successfully.
                        <br>
                        <a href="/travel-groups/${created.id}">Open details</a>
                    `;
                }

                createTravelGroupForm.reset();
            } else {
                alert('Error creating travel group.');
            }
        } catch (error) {
            alert('Network error.');
        }
    });
}