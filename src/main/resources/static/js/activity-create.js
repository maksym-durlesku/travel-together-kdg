const createActivityForm = document.querySelector('#create-activity-form');

if (createActivityForm) {
    createActivityForm.addEventListener('submit', async (event) => {
        event.preventDefault();

        const title = document.querySelector('#title')?.value ?? '';
        const description = document.querySelector('#description')?.value ?? '';
        const locationId = Number(document.querySelector('#locationId')?.value);
        const startTime = document.querySelector('#startTime')?.value || null;
        const endTime = document.querySelector('#endTime')?.value || null;
        const creatorId = Number(document.querySelector('#creatorId')?.value);
        const verified = document.querySelector('#verified')?.checked ?? false;

        const jsonObj = {
            title,
            description,
            locationId,
            startTime,
            endTime,
            verified,
            creatorId
        };

        try {
            const response = await fetch('/api/activities', {
                method: 'POST',
                body: JSON.stringify(jsonObj),
                headers: {
                    'Accept': 'application/json',
                    'Content-Type': 'application/json'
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
            } else {
                alert('Error creating activity.');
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