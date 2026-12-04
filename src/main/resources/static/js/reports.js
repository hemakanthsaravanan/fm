document.addEventListener("DOMContentLoaded", () => {
    if (typeof Chart === "undefined" || !window.REPORT_CHARTS) return;

    const data = window.REPORT_CHARTS;
    const greenPalette = ["#14532d", "#1b6b3a", "#2e8b57", "#4ade80", "#86efac", "#16a34a"];

    // 1. Expense vs Income Chart
    const expIncCtx = document.getElementById("expenseVsIncomeChart");
    if (expIncCtx) {
        new Chart(expIncCtx, {
            type: "bar",
            data: {
                labels: ["Total Income", "Total Expenses"],
                datasets: [{
                    label: "Amount ($)",
                    data: [Number(data.incomeTotal || 0), Number(data.expenseTotal || 0)],
                    backgroundColor: ["#1b6b3a", "#dc3545"],
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: { y: { beginAtZero: true } }
            }
        });
    }

    // 2. Crop Status Distribution Chart
    const cropCtx = document.getElementById("cropDistributionChart");
    if (cropCtx) {
        new Chart(cropCtx, {
            type: "doughnut",
            data: {
                labels: data.cropLabels && data.cropLabels.length ? data.cropLabels : ["No Crops"],
                datasets: [{
                    data: data.cropValues && data.cropValues.length ? data.cropValues : [0],
                    backgroundColor: ["#0284c7", "#1b6b3a", "#2e8b57"]
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false
            }
        });
    }

    // 3. Farm Activity Chart
    const actCtx = document.getElementById("activityTypeChart");
    if (actCtx) {
        new Chart(actCtx, {
            type: "bar",
            data: {
                labels: data.activityLabels && data.activityLabels.length ? data.activityLabels : ["No Activities"],
                datasets: [{
                    label: "Activities",
                    data: data.activityValues && data.activityValues.length ? data.activityValues : [0],
                    backgroundColor: "#2e8b57",
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: { y: { beginAtZero: true, ticks: { precision: 0 } } }
            }
        });
    }

    // 4. Resource Stock Chart
    const resCtx = document.getElementById("resourceStockChart");
    if (resCtx) {
        new Chart(resCtx, {
            type: "bar",
            data: {
                labels: data.resourceLabels && data.resourceLabels.length ? data.resourceLabels : ["No Resources"],
                datasets: [{
                    label: "Quantity",
                    data: data.resourceValues && data.resourceValues.length ? data.resourceValues : [0],
                    backgroundColor: greenPalette,
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: { y: { beginAtZero: true } }
            }
        });
    }

    // 5. Harvest Quantity Chart
    const harvCtx = document.getElementById("harvestQuantityChart");
    if (harvCtx) {
        new Chart(harvCtx, {
            type: "bar",
            data: {
                labels: data.harvestLabels && data.harvestLabels.length ? data.harvestLabels : ["No Harvests"],
                datasets: [{
                    label: "Harvest Quantity",
                    data: data.harvestValues && data.harvestValues.length ? data.harvestValues : [0],
                    backgroundColor: "#14532d",
                    borderRadius: 6
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: { legend: { display: false } },
                scales: { y: { beginAtZero: true } }
            }
        });
    }
});
