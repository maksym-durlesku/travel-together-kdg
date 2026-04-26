const container = document.getElementById("user-analytics");
const userId = container.dataset.userId;

fetch(`/api/users/${userId}/analytics`)
    .then(res => {
        if (!res.ok) throw new Error();
        return res.json();
    })
    .then(data => {
        container.innerHTML = `
            <div class="row text-center">
                <div class="col-md-4 mb-3">
                    <h4 class="fw-bold">${data.createdTrips}</h4>
                    <p class="text-muted mb-0">Trips Created</p>
                </div>
                <div class="col-md-4 mb-3">
                    <h4 class="fw-bold">${data.joinedTrips}</h4>
                    <p class="text-muted mb-0">Trips Joined</p>
                </div>
                <div class="col-md-4 mb-3">
                    <h4 class="fw-bold">${data.totalCo2Saved.toFixed(2)} kg</h4>
                    <p class="text-muted mb-0">CO₂ Saved</p>
                </div>
            </div>
        `;
    })
    .catch(() => {
        container.innerHTML = `<div class="text-danger">Failed to load analytics</div>`;
    });