const analyticsContainer = document.querySelector('#user-analytics');

let userCo2Chart = null;

async function loadUserAnalytics() {
    if (!analyticsContainer) return;

    const userId = analyticsContainer.dataset.userId;

    if (!userId) {
        showAnalyticsError();
        return;
    }

    try {
        const response = await fetch(`/api/users/${userId}/analytics`, {
            headers: {
                'Accept': 'application/json'
            }
        });

        if (!response.ok) {
            showAnalyticsError();
            return;
        }

        const data = await response.json();

        renderAnalyticsStats(data);
        renderCo2Chart(data.co2Chart ?? []);
    } catch (error) {
        console.error(error);
        showAnalyticsError();
    }
}

function renderAnalyticsStats(data) {
    const createdTrips = document.querySelector('#created-trips');
    const joinedTrips = document.querySelector('#joined-trips');
    const totalCo2Saved = document.querySelector('#total-co2-saved');

    if (createdTrips) createdTrips.textContent = data.createdTrips ?? 0;
    if (joinedTrips) joinedTrips.textContent = data.joinedTrips ?? 0;

    const saved = Number(data.totalCo2Saved ?? 0);
    if (totalCo2Saved) totalCo2Saved.textContent = saved.toFixed(2);
}

function renderCo2Chart(chartData) {
    const canvas = document.querySelector('#userCo2Chart');
    const emptyMessage = document.querySelector('#user-analytics-empty');

    if (!canvas) return;

    const filteredData = chartData.filter(item => Number(item.savedKg) > 0);

    if (filteredData.length === 0) {
        if (emptyMessage) emptyMessage.classList.remove('d-none');
        return;
    }

    if (emptyMessage) emptyMessage.classList.add('d-none');

    const labels = filteredData.map(item => item.groupName);
    const savedValues = filteredData.map(item => Number(item.savedKg).toFixed(2));

    if (userCo2Chart !== null) {
        userCo2Chart.destroy();
    }

    userCo2Chart = new Chart(canvas, {
        type: 'bar',
        data: {
            labels,
            datasets: [
                {
                    label: 'Personal CO₂ Saved (kg)',
                    data: savedValues
                }
            ]
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    display: true
                },
                tooltip: {
                    callbacks: {
                        label: function (context) {
                            return `${context.raw} kg CO₂ saved`;
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: 'CO₂ saved in kg'
                    }
                },
                x: {
                    title: {
                        display: true,
                        text: 'Travel groups / activities'
                    }
                }
            }
        }
    });
}

function showAnalyticsError() {
    const error = document.querySelector('#user-analytics-error');
    if (error) error.classList.remove('d-none');
}

loadUserAnalytics();