const container = document.getElementById("admin-analytics");
const periodSelect = document.getElementById("periodSelect");
const chartViewSelect = document.getElementById("chartViewSelect");

let mainChart;
let activitySavedChart;
let userSavedChart;
let latestOverTimeData = [];

function formatEnum(value) {
    if (!value) return "-";
    return value.toLowerCase().replaceAll("_", " ").replace(/\b\w/g, c => c.toUpperCase());
}

window.toggleSection = function (id) {
    const el = document.getElementById(id);
    if (!el) return;
    el.classList.toggle("d-none");
};

function getListLimit(listElement) {
    const limit = listElement?.dataset?.limit;
    return limit ? `?limit=${limit}` : '';
}

function destroyChart(chart) {
    if (chart) {
        chart.destroy();
    }
}

function renderStats(data) {
    if (!container) return;

    container.innerHTML = `
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">Most Popular Transport</div>
                <div class="stat-value">${formatEnum(data.mostPopularTransport)}</div>
            </div>

            <div class="stat-card">
                <div class="stat-label">Least Popular Transport</div>
                <div class="stat-value">${formatEnum(data.leastPopularTransport)}</div>
            </div>

            <div class="stat-card">
                <div class="stat-label">Average Group Size</div>
                <div class="stat-value">${Number(data.averageGroupSize).toFixed(1)}</div>
            </div>

            <div class="stat-card">
                <div class="stat-label">Total CO₂ Saved</div>
                <div class="stat-value">${Number(data.totalCo2Saved).toFixed(1)} kg</div>
            </div>

            <div class="stat-card">
                <div class="stat-label">Top Activity</div>
                <div class="stat-value">${data.mostPopularActivity ?? "NONE"}</div>
            </div>

            <div class="stat-card">
                <div class="stat-label">Peak Time</div>
                <div class="stat-value">${formatEnum(data.peakTime)}</div>
            </div>
        </div>
    `;
}

function renderList(listElement, data, labelAccessor) {
    if (!listElement) return;

    listElement.innerHTML = "";

    if (!data.length) {
        listElement.innerHTML = `<li class="list-group-item text-muted">No data available.</li>`;
        return;
    }

    data.forEach(item => {
        const li = document.createElement("li");
        li.className = "list-group-item d-flex justify-content-between gap-3";
        li.innerHTML = `
            <span>${labelAccessor(item)}</span>
            <strong>${Number(item.totalSavedKg).toFixed(1)} kg</strong>
        `;
        listElement.appendChild(li);
    });
}

function renderMainChart() {
    const ctx = document.getElementById("co2Chart");
    if (!ctx || !latestOverTimeData.length) return;

    destroyChart(mainChart);

    const labels = latestOverTimeData.map(d => d.period);
    const baseline = latestOverTimeData.map(d => d.baseline);
    const actual = latestOverTimeData.map(d => d.actual);
    const savings = latestOverTimeData.map(d => Math.max(0, d.baseline - d.actual));
    const events = latestOverTimeData.map(d => d.eventsCount);
    const users = latestOverTimeData.map(d => d.usersCount);

    const selectedView = chartViewSelect?.value ?? "emissions";

    let type = "line";
    let datasets;
    let yTitle;

    if (selectedView === "saved") {
        type = "bar";
        yTitle = "CO₂ saved (kg)";
        datasets = [
            {
                label: "Saved",
                data: savings
            }
        ];
    } else if (selectedView === "events") {
        type = "bar";
        yTitle = "Travel groups";
        datasets = [
            {
                label: "Travel Groups",
                data: events
            }
        ];
    } else if (selectedView === "users") {
        type = "bar";
        yTitle = "Participants";
        datasets = [
            {
                label: "Participants",
                data: users
            }
        ];
    } else {
        yTitle = "CO₂ (kg)";
        datasets = [
            {
                label: "Baseline",
                data: baseline,
                tension: 0.4,
                fill: false
            },
            {
                label: "Actual",
                data: actual,
                tension: 0.4,
                fill: false
            },
            {
                label: "Saved",
                data: savings,
                tension: 0.4,
                fill: false
            }
        ];
    }

    mainChart = new Chart(ctx, {
        type,
        data: {
            labels,
            datasets
        },
        options: {
            responsive: true,
            plugins: {
                legend: {
                    position: "top"
                },
                tooltip: {
                    callbacks: {
                        afterBody: function (context) {
                            const index = context[0].dataIndex;
                            const d = latestOverTimeData[index];

                            return [
                                `Travel groups: ${d.eventsCount}`,
                                `Participants: ${d.usersCount}`
                            ];
                        }
                    }
                }
            },
            scales: {
                y: {
                    beginAtZero: true,
                    title: {
                        display: true,
                        text: yTitle
                    }
                }
            }
        }
    });
}

function renderRankingCharts(users, activities) {
    const activityCtx = document.getElementById("activitySavedChart");
    const userCtx = document.getElementById("userSavedChart");

    if (activityCtx) {
        destroyChart(activitySavedChart);

        const topActivities = activities.slice(0, 10).reverse();

        activitySavedChart = new Chart(activityCtx, {
            type: "bar",
            data: {
                labels: topActivities.map(item => item.activityName),
                datasets: [
                    {
                        label: "CO₂ saved",
                        data: topActivities.map(item => item.totalSavedKg)
                    }
                ]
            },
            options: {
                indexAxis: "y",
                responsive: true,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    x: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: "kg"
                        }
                    }
                }
            }
        });
    }

    if (userCtx) {
        destroyChart(userSavedChart);

        const topUsers = users.slice(0, 10).reverse();

        userSavedChart = new Chart(userCtx, {
            type: "bar",
            data: {
                labels: topUsers.map(item => item.name),
                datasets: [
                    {
                        label: "CO₂ saved",
                        data: topUsers.map(item => item.totalSavedKg)
                    }
                ]
            },
            options: {
                indexAxis: "y",
                responsive: true,
                plugins: {
                    legend: {
                        display: false
                    }
                },
                scales: {
                    x: {
                        beginAtZero: true,
                        title: {
                            display: true,
                            text: "kg"
                        }
                    }
                }
            }
        });
    }
}

async function loadAnalytics() {
    if (!container || !periodSelect) return;

    const period = periodSelect.value;

    const [summaryResponse, activityResponse, userResponse, overTimeResponse] = await Promise.all([
        fetch(`/api/admin/analytics?period=${period}`),
        fetch(`/api/admin/analytics/co2-per-activity${getListLimit(document.getElementById("activity-list"))}`),
        fetch(`/api/admin/analytics/co2-per-user${getListLimit(document.getElementById("user-list"))}`),
        fetch(`/api/admin/analytics/co2-over-time?period=${period}`)
    ]);

    const summary = await summaryResponse.json();
    const activities = await activityResponse.json();
    const users = await userResponse.json();
    latestOverTimeData = await overTimeResponse.json();

    renderStats(summary);
    renderList(document.getElementById("activity-list"), activities, item => item.activityName);
    renderList(document.getElementById("user-list"), users, item => item.name);
    renderMainChart();
    renderRankingCharts(users, activities);
}

periodSelect?.addEventListener("change", loadAnalytics);
chartViewSelect?.addEventListener("change", renderMainChart);

loadAnalytics();