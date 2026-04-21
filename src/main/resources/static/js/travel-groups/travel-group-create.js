import { csrfHeaderName, csrfToken } from "../csrf.js";

const createTravelGroupForm = document.querySelector('#create-travel-group-form');

if (createTravelGroupForm) {
    createTravelGroupForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const transportType = document.querySelector('#transportType')?.value ?? '';
        const activityId = document.querySelector('#activityId')?.value ?? '';

        if (!transportType || !activityId) {
            alert('Please fill in all fields.');
            return;
        }

        const jsonObj = {
            transportType,
            activityId: Number(activityId)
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
            } else if (response.status === 400) {
                const errorText = await response.text();
                console.error('Bad request:', errorText);
                alert('Bad request. Check the form fields.');
            } else if (response.status === 403) {
                alert('Forbidden. CSRF token missing or invalid.');
            } else {
                const errorText = await response.text();
                console.error('Error response:', response.status, errorText);
                alert(`Error creating travel group: ${response.status} - ${errorText}`);
            }
        } catch (error) {
            console.error(error);
            alert('Network error.');
        }
    });
}