const container = document.getElementById("admin-analytics");
const periodSelect = document.getElementById("periodSelect");

let mainChart;
let activitySavedChart;
let userSavedChart;
let latestOverTimeData = [];

function formatEnum(value) {
    if (!value) {
        return "-";
    }
    return value
        .toLowerCase()
        .replaceAll("_", " ")
        .replace(/\b\w/g, c => c.toUpperCase());
}

function getListLimit(listElement) {
    const limit = listElement?.dataset?.limit;
    return limit ? `?limit=${limit}` : "";
}

function destroyChart(chart) {
    if (chart) {
        chart.destroy();
    }
}

function truncateLabel(label, max = 18) {
    if (!label) {
        return "";
    }
    return label.length > max
        ? `${label.substring(0, max)}...`
        : label;
}

function renderStats(data) {
    if (!container) {
        return;
    }
    container.innerHTML = `
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-label">
                    Most Popular Transport
                </div>
                <div class="stat-value">
                    ${formatEnum(data.mostPopularTransport)}
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">
                    Least Popular Transport
                </div>
                <div class="stat-value">
                    ${formatEnum(data.leastPopularTransport)}
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">
                    Average Group Size
                </div>
                <div class="stat-value">
                    ${Number(data.averageGroupSize).toFixed(1)}
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">
                    CO₂ Saved
                </div>
                <div class="stat-value">
                    ${Number(data.totalCo2Saved).toFixed(1)} kg
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">
                    Top Activity
                </div>
                <div class="stat-value">
                    ${data.mostPopularActivity ?? "NONE"}
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-label">
                    Peak Time
                </div>
                <div class="stat-value">
                    ${formatEnum(data.peakTime)}
                </div>
            </div>
        </div>
    `;
}

function renderList(listElement, data, labelAccessor) {
    if (!listElement) {
        return;
    }
    listElement.innerHTML = "";
    if (!data.length) {
        listElement.innerHTML = `
            <li class="list-group-item text-muted">
                No data available.
            </li>
        `;
        return;
    }
    data.forEach(item => {
        const li = document.createElement("li");
        li.className = "list-group-item d-flex justify-content-between gap-3";
        li.innerHTML = `
            <span>${labelAccessor(item)}</span>
            <strong>${Number(item.totalSavedKg).toFixed(1)} kg</strong>`;
        listElement.appendChild(li);
    });
}

function renderMainChart() {
    const ctx = document.getElementById("co2Chart");
    if (!ctx || !latestOverTimeData.length) {
        return;
    }
    destroyChart(mainChart);
    const labels = latestOverTimeData.map(d => d.period);
    const baseline = latestOverTimeData.map(d => d.baseline);
    const actual = latestOverTimeData.map(d => d.actual);
    const savings = latestOverTimeData.map(d => Math.max(0, d.baseline - d.actual));
    const gradient = (color) => {
        const g = ctx
            .getContext("2d")
            .createLinearGradient(0, 0, 0, 520);
        g.addColorStop(0, color);
        g.addColorStop(
            0.55,
            color.replace(/0\.\d+\)/, "0.12)")
        );
        g.addColorStop(
            1,
            "rgba(255,255,255,0.03)"
        );
        return g;
    };
    mainChart = new Chart(ctx, {
        type: "line",
        data: {
            labels,
            datasets: [
                {
                    label: "Baseline",
                    data: baseline,
                    borderColor: "#ff5a5f",
                    backgroundColor: gradient(
                        "rgba(255,90,95,0.32)"
                    ),
                    fill: true,
                    tension: 0.42,
                    borderWidth: 2.4,

                    pointRadius: 2.8,
                    pointHoverRadius: 5,
                    pointHitRadius: 12,

                    pointBackgroundColor: "#ff5a5f",
                    pointBorderColor: "#ff5a5f",
                    pointBorderWidth: 0
                },

                {
                    label: "Actual",
                    data: actual,
                    borderColor: "#22c55e",
                    backgroundColor: gradient(
                        "rgba(34,197,94,0.28)"
                    ),
                    fill: true,
                    tension: 0.42,
                    borderWidth: 2.4,

                    pointRadius: 2.8,
                    pointHoverRadius: 5,
                    pointHitRadius: 12,

                    pointBackgroundColor: "#22c55e",
                    pointBorderColor: "#22c55e",
                    pointBorderWidth: 0
                },

                {
                    label: "Saved",
                    data: savings,
                    borderColor: "#3b82f6",
                    backgroundColor: gradient(
                        "rgba(59,130,246,0.28)"
                    ),
                    fill: true,
                    tension: 0.42,
                    borderWidth: 2.4,

                    pointRadius: 2.8,
                    pointHoverRadius: 5,
                    pointHitRadius: 12,

                    pointBackgroundColor: "#3b82f6",
                    pointBorderColor: "#3b82f6",
                    pointBorderWidth: 0
                }
            ]
        },

        options: {
            responsive: true,
            maintainAspectRatio: false,
            interaction: {
                mode: "nearest",
                intersect: true
            },
            plugins: {
                legend: {
                    position: "top",
                    labels: {
                        usePointStyle: true,
                        pointStyle: "circle",
                        padding: 16,
                        color: "#64748b",
                        font: {
                            size: 11,
                            weight: "600"
                        }
                    }
                },
                tooltip: {
                    enabled: true,
                    mode: "nearest",
                    intersect: true,
                    backgroundColor: "#111827",
                    titleColor: "#ffffff",
                    bodyColor: "#e5e7eb",
                    borderColor: "#1f2937",
                    borderWidth: 1,
                    cornerRadius: 8,
                    padding: 10,
                    displayColors: true,
                    usePointStyle: true,
                    titleFont: {
                        size: 11,
                        weight: "600"
                    },
                    bodyFont: {
                        size: 10
                    },
                    callbacks: {
                        label(context) {
                            return `${context.dataset.label}: ${context.parsed.y.toFixed(1)} kg`;
                        },
                        afterBody(context) {
                            const d = latestOverTimeData[context[0].dataIndex];
                            return [
                                `Events: ${d.eventsCount}`,
                                `Users: ${d.usersCount}`
                            ];
                        }
                    }
                }
            },
            scales: {
                x: {
                    grid: {
                        color: "rgba(148,163,184,0.08)"
                    },
                    ticks: {
                        color: "#94a3b8",
                        font: {
                            size: 10
                        }
                    }
                },
                y: {
                    beginAtZero: true,
                    grid: {
                        color: "rgba(148,163,184,0.08)"
                    },
                    ticks: {
                        color: "#94a3b8",
                        font: {
                            size: 10
                        }
                    },
                    title: {
                        display: true,
                        text: "CO₂ (kg)",
                        color: "#64748b",
                        font: {
                            size: 11,
                            weight: "600"
                        }
                    }
                }
            },
            animation: false
        }
    });
}

function renderRankingCharts(users, activities) {

    const activityCtx = document.getElementById("activitySavedChart");
    const userCtx = document.getElementById("userSavedChart");
    if (activityCtx) {
        destroyChart(activitySavedChart);
        const topActivities =
            activities.slice(0, 10).reverse();
        activitySavedChart = new Chart(activityCtx, {
            type: "bar",
            data: {
                labels: topActivities.map(
                    item => truncateLabel(item.activityName)
                ),
                datasets: [
                    {
                        data: topActivities.map(
                            item => item.totalSavedKg
                        ),
                        borderRadius: 10,
                        backgroundColor:
                            "rgba(59,130,246,0.82)"
                    }
                ]
            },
            options: {
                indexAxis: "y",
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: false
                    },
                    tooltip: {
                        backgroundColor: "#111827",
                        titleColor: "#ffffff",
                        bodyColor: "#e5e7eb",
                        borderColor: "#1f2937",
                        borderWidth: 1,
                        cornerRadius: 8,
                        padding: 10,
                        callbacks: {
                            title(tooltipItems) {
                                return topActivities[
                                    tooltipItems[0].dataIndex
                                    ].activityName;
                            },
                            label(context) {
                                return `${context.parsed.x.toFixed(1)} kg`;
                            }
                        }
                    }
                },
                scales: {
                    x: {
                        beginAtZero: true,
                        grid: {
                            color:
                                "rgba(148,163,184,0.08)"
                        },
                        ticks: {
                            color: "#64748b"
                        }
                    },
                    y: {
                        grid: {
                            display: false
                        },
                        ticks: {
                            color: "#475569",
                            font: {
                                size: 10
                            }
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
                labels: topUsers.map(
                    item => truncateLabel(item.name)
                ),
                datasets: [
                    {
                        data: topUsers.map(
                            item => item.totalSavedKg
                        ),
                        borderRadius: 10,
                        backgroundColor:
                            "rgba(34,197,94,0.82)"
                    }
                ]
            },

            options: {
                indexAxis: "y",
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: {
                        display: false
                    },
                    tooltip: {
                        backgroundColor: "#111827",
                        titleColor: "#ffffff",
                        bodyColor: "#e5e7eb",
                        borderColor: "#1f2937",
                        borderWidth: 1,
                        cornerRadius: 8,
                        padding: 10,
                        callbacks: {
                            title(tooltipItems) {
                                return topUsers[
                                    tooltipItems[0].dataIndex
                                    ].name;
                            },
                            label(context) {

                                return `${context.parsed.x.toFixed(1)} kg`;
                            }
                        }
                    }
                },

                scales: {
                    x: {
                        beginAtZero: true,
                        grid: {
                            color:
                                "rgba(148,163,184,0.08)"
                        },
                        ticks: {
                            color: "#64748b"
                        }
                    },
                    y: {
                        grid: {
                            display: false
                        },
                        ticks: {
                            color: "#475569",
                            font: {
                                size: 10
                            }
                        }
                    }
                }
            }
        });
    }
}

async function loadAnalytics() {

    if (!container || !periodSelect) {
        return;
    }

    const period = periodSelect.value;

    const [
        summaryResponse,
        activityResponse,
        userResponse,
        overTimeResponse
    ] = await Promise.all([

        fetch(`/api/admin/analytics?period=${period}`),

        fetch(
            `/api/admin/analytics/co2-per-activity${getListLimit(
                document.getElementById("activity-list")
            )}`
        ),

        fetch(
            `/api/admin/analytics/co2-per-user${getListLimit(
                document.getElementById("user-list")
            )}`
        ),

        fetch(
            `/api/admin/analytics/co2-over-time?period=${period}`
        )
    ]);

    const summary = await summaryResponse.json();
    const activities = await activityResponse.json();
    const users = await userResponse.json();
    latestOverTimeData = await overTimeResponse.json();
    renderStats(summary);
    renderList(
        document.getElementById("activity-list"),
        activities,
        item => item.activityName
    );
    renderList(
        document.getElementById("user-list"),
        users,
        item => item.name
    );
    renderMainChart();
    renderRankingCharts(users, activities);
}

periodSelect?.addEventListener(
    "change",
    loadAnalytics
);
loadAnalytics();

window.toggleAnalyticsSection = function (id, button) {

    const element = document.getElementById(id);

    if (!element) {
        return;
    }
    const collapse =
        bootstrap.Collapse.getOrCreateInstance(element);
    if (element.classList.contains("show")) {
        collapse.hide();
        button.textContent = "Open";
    } else {
        collapse.show();
        button.textContent = "Close";
    }
};