
/* =====================================================
   FINANCE DASHBOARD JAVASCRIPT
   CHARTS + TRANSACTION FILTER + MOBILE SIDEBAR
===================================================== */

function initializeFinanceDashboard() {

    /* =================================================
       1. MONTHLY INCOME AND EXPENSE DATA
    ================================================= */

    const incomeMap = /*[[${monthlyIncome}]]*/ {};
    const expenseMap = /*[[${monthlyExpenses}]]*/ {};

    const safeIncomeMap = incomeMap || {};
    const safeExpenseMap = expenseMap || {};

    // Include months present in either income or expense data
    const monthLabels = [
        ...new Set([
            ...Object.keys(safeIncomeMap),
            ...Object.keys(safeExpenseMap)
        ])
    ];

    const incomeValues = monthLabels.map(month =>
        Number(safeIncomeMap[month] || 0)
    );

    const expenseValues = monthLabels.map(month =>
        Number(safeExpenseMap[month] || 0)
    );


    /* =================================================
       2. INCOME VS EXPENSE BAR CHART
    ================================================= */

    const financeCanvas = document.getElementById("financeChart");

    if (financeCanvas && typeof Chart !== "undefined") {

        // Destroy previous chart instance if it exists
        const existingChart = Chart.getChart(financeCanvas);

        if (existingChart) {
            existingChart.destroy();
        }

        new Chart(financeCanvas, {

            type: "bar",

            data: {

                labels: monthLabels,

                datasets: [

                    {
                        label: "Income",
                        data: incomeValues,
                        backgroundColor: "#16a34a",
                        borderRadius: 6
                    },

                    {
                        label: "Expenses",
                        data: expenseValues,
                        backgroundColor: "#dc2626",
                        borderRadius: 6
                    }

                ]

            },

            options: {

                responsive: true,

                maintainAspectRatio: false,

                plugins: {

                    legend: {
                        position: "top"
                    }

                },

                scales: {

                    y: {

                        beginAtZero: true,

                        ticks: {

                            callback: function(value) {

                                return "₹" +
                                    Number(value).toLocaleString("en-IN");

                            }

                        }

                    }

                }

            }

        });

    } else if (financeCanvas) {

        console.error("Chart.js library is not loaded.");

    }


    /* =================================================
       3. INCOME SOURCE DOUGHNUT CHART
    ================================================= */

    const incomeSources = /*[[${incomeSources}]]*/ {};

    const safeIncomeSources = incomeSources || {};

    const sourceLabels = Object.keys(safeIncomeSources);

    const sourceValues = sourceLabels.map(key =>
        Number(safeIncomeSources[key] || 0)
    );

    const incomeCanvas = document.getElementById("incomeChart");

    if (incomeCanvas && typeof Chart !== "undefined") {

        const existingChart = Chart.getChart(incomeCanvas);

        if (existingChart) {
            existingChart.destroy();
        }

        new Chart(incomeCanvas, {

            type: "doughnut",

            data: {

                labels: sourceLabels,

                datasets: [

                    {

                        data: sourceValues,

                        backgroundColor: [
                            "#2563eb",
                            "#16a34a",
                            "#9333ea",
                            "#f59e0b",
                            "#ec4899",
                            "#0891b2"
                        ],

                        borderWidth: 0

                    }

                ]

            },

            options: {

                responsive: true,

                maintainAspectRatio: false,

                plugins: {

                    legend: {
                        position: "bottom"
                    }

                }

            }

        });

    } else if (incomeCanvas) {

        console.error("Chart.js library is not loaded.");

    }


    /* =================================================
       4. TRANSACTION SEARCH AND FILTER
    ================================================= */

    const searchInput =
        document.getElementById("transactionSearch");

    const typeFilter =
        document.getElementById("transactionTypeFilter");

    const statusFilter =
        document.getElementById("transactionStatusFilter");

    const transactionRows =
        document.querySelectorAll(".transaction-row");

    const emptyMessage =
        document.getElementById("emptyMessage");

    if (searchInput && typeFilter && statusFilter) {

        function filterTransactions() {

            const search = searchInput.value.trim().toLowerCase();

            const type = typeFilter.value.trim().toLowerCase();

            const status = statusFilter.value.trim().toLowerCase();

            let visibleCount = 0;

            transactionRows.forEach(row => {

                const rowText =
                    (row.innerText || "").toLowerCase();

                const rowType =
                    (row.dataset.type || "").trim().toLowerCase();

                const rowStatus =
                    (row.dataset.status || "").trim().toLowerCase();

                const matchesSearch =
                    rowText.includes(search);

                const matchesType =
                    !type || rowType === type;

                const matchesStatus =
                    !status || rowStatus === status;

                const matches =
                    matchesSearch &&
                    matchesType &&
                    matchesStatus;

                row.classList.toggle("hidden", !matches);

                if (matches) {
                    visibleCount++;
                }

            });

            if (emptyMessage) {

                emptyMessage.classList.toggle(
                    "hidden",
                    visibleCount > 0
                );

            }

        }

        searchInput.addEventListener("input", filterTransactions);

        typeFilter.addEventListener("change", filterTransactions);

        statusFilter.addEventListener("change", filterTransactions);

        // Initial filter
        filterTransactions();

    }


    /* =================================================
       5. MOBILE SIDEBAR
    ================================================= */

    const sidebarToggle =
        document.getElementById("sidebarToggle");

    const sidebar =
        document.getElementById("sidebar");

    if (sidebarToggle && sidebar) {

        sidebarToggle.addEventListener("click", function() {

            sidebar.classList.toggle("show");

        });

    }

}


/* =====================================================
   6. INITIALIZE DASHBOARD
===================================================== */

if (document.readyState === "loading") {

    document.addEventListener(
        "DOMContentLoaded",
        initializeFinanceDashboard
    );

} else {

    initializeFinanceDashboard();

}
