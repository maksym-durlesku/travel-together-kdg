const container = document.getElementById("admin-analytics");
const periodSelect = document.getElementById("periodSelect");

function formatEnum(value) {
    if (!value) return "-";
    return value.toLowerCase().replaceAll("_", " ").replace(/\b\w/g, c => c.toUpperCase());
}

window.toggleSection = function (id) {
    const el = document.getElementById(id);
    el.classList.toggle("d-none");
};

function loadAnalytics() {

    const period = periodSelect.value;

    fetch(`/api/admin/analytics?period=${period}`)
        .then(res => res.json())
        .then(data => {
            container.innerHTML = `
            <div class="stats-grid">

                <div class="stat-card">
                    <div class="stat-label">Most Popular</div>
                    <div class="stat-value">${formatEnum(data.mostPopularTransport)}</div>
                </div>

                <div class="stat-card">
                    <div class="stat-label">Least Popular</div>
                    <div class="stat-value">${formatEnum(data.leastPopularTransport)}</div>
                </div>

                <div class="stat-card">
                    <div class="stat-label">Avg Group Size</div>
                    <div class="stat-value">${data.averageGroupSize.toFixed(1)}</div>
                </div>

                <div class="stat-card">
                    <div class="stat-label">CO₂ Saved</div>
                    <div class="stat-value">${data.totalCo2Saved.toFixed(1)} kg</div>
                </div>

                <div class="stat-card">
                    <div class="stat-label">Top Activity</div>
                    <div class="stat-value">${data.mostPopularActivity}</div>
                </div>

                <div class="stat-card">
                    <div class="stat-label">Peak Time</div>
                    <div class="stat-value">${formatEnum(data.peakTime)}</div>
                </div>

            </div>
            `;
        });

    fetch(`/api/admin/analytics/co2-per-activity`)
        .then(res => res.json())
        .then(data => {
            const list = document.getElementById("activity-list");
            if (!list) return;
            list.innerHTML = "";
            data.forEach(item => {
                const li = document.createElement("li");
                li.className = "list-group-item d-flex justify-content-between";
                li.innerHTML = `
                    <span>${item.activityName}</span>
                    <strong>${item.totalSavedKg.toFixed(1)} kg</strong>
                `;
                list.appendChild(li);
            });
        });

    fetch(`/api/admin/analytics/co2-per-user`)
        .then(res => res.json())
        .then(data => {
            const list = document.getElementById("user-list");
            if (!list) return;
            list.innerHTML = "";
            data.forEach(item => {
                const li = document.createElement("li");
                li.className = "list-group-item d-flex justify-content-between";
                li.innerHTML = `
                    <span>${item.name}</span>
                    <strong>${item.totalSavedKg.toFixed(1)} kg</strong>
                `;
                list.appendChild(li);
            });
        });

    fetch(`/api/admin/analytics/co2-over-time?period=${period}`)
        .then(res => res.json())
        .then(data => {

            if (!data.length) return;

            const labels = data.map(d => d.period);
            const baseline = data.map(d => d.baseline);
            const actual = data.map(d => d.actual);
            const savings = data.map(d => Math.max(0, d.baseline - d.actual));

            const ctx = document.getElementById("co2Chart");

            if (window.chart) {
                window.chart.destroy();
            }

            window.chart = new Chart(ctx, {
                type: 'line',
                data: {
                    labels,
                    datasets: [
                        {
                            label: 'Baseline',
                            data: baseline,
                            borderColor: '#ef4444',
                            backgroundColor: 'rgba(239,68,68,0.12)',
                            tension: 0.4,
                            fill: true
                        },
                        {
                            label: 'Actual',
                            data: actual,
                            borderColor: '#22c55e',
                            backgroundColor: 'rgba(34,197,94,0.12)',
                            tension: 0.4,
                            fill: true
                        },
                        {
                            label: 'Saved',
                            data: savings,
                            borderColor: '#3b82f6',
                            backgroundColor: 'rgba(59,130,246,0.12)',
                            tension: 0.4,
                            fill: true
                        }
                    ]
                },
                options: {
                    responsive: true,
                    plugins: {
                        legend: {
                            position: 'top'
                        },
                        tooltip: {
                            callbacks: {
                                label: function(context) {
                                    const index = context.dataIndex;
                                    const d = data[index];
                                    return [
                                        `${context.dataset.label}: ${context.raw.toFixed(1)} kg`,
                                        `Events: ${d.eventsCount}`,
                                        `Users: ${d.usersCount}`
                                    ];
                                }
                            }
                        }
                    },
                    scales: {
                        y: {
                            title: {
                                display: true,
                                text: 'CO₂ (kg)'
                            }
                        }
                    }
                }
            });

        });
}

periodSelect.addEventListener("change", loadAnalytics);

loadAnalytics();