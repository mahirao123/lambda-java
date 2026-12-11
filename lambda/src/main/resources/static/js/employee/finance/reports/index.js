

document.addEventListener("DOMContentLoaded", function () {

    // ==========================================
    // CHART DATA FROM SPRING BOOT
    // ==========================================

    const monthlyIncome = /*[[${monthlyIncome}]]*/ {};
    const monthlyExpenses = /*[[${monthlyExpenses}]]*/ {};
    const incomeSources = /*[[${incomeSources}]]*/ {};

    // ==========================================
    // MONTHLY INCOME VS EXPENSES
    // ==========================================

    const incomeMap = monthlyIncome || {};
    const expenseMap = monthlyExpenses || {};

    const months = [
        ...new Set([
            ...Object.keys(incomeMap),
            ...Object.keys(expenseMap)
        ])
    ];

    const incomeValues = months.map(
        month => Number(incomeMap[month] || 0)
    );

    const expenseValues = months.map(
        month => Number(expenseMap[month] || 0)
    );

    const monthlyCanvas = document.getElementById("monthlyReportChart");

    if (monthlyCanvas && typeof Chart !== "undefined") {

        new Chart(monthlyCanvas, {
            type: "bar",

            data: {
                labels: months,

                datasets: [
                    {
                        label: "Income",
                        data: incomeValues,
                        backgroundColor: "#16a34a",
                        borderRadius: 5
                    },
                    {
                        label: "Expenses",
                        data: expenseValues,
                        backgroundColor: "#dc2626",
                        borderRadius: 5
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
                            callback: value =>
                                "₹" + Number(value).toLocaleString("en-IN")
                        }
                    }
                }
            }
        });
    }


    // ==========================================
    // INCOME CATEGORY CHART
    // ==========================================

    const sourceMap = incomeSources || {};

    const categoryLabels = Object.keys(sourceMap);

    const categoryValues = categoryLabels.map(
        key => Number(sourceMap[key] || 0)
    );

    const categoryCanvas = document.getElementById("categoryReportChart");

    if (categoryCanvas && typeof Chart !== "undefined") {

        new Chart(categoryCanvas, {
            type: "doughnut",

            data: {
                labels: categoryLabels,

                datasets: [{
                    data: categoryValues,

                    backgroundColor: [
                        "#2563eb",
                        "#16a34a",
                        "#9333ea",
                        "#f59e0b",
                        "#ec4899",
                        "#0891b2"
                    ],

                    borderWidth: 0
                }]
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
    }


    // ==========================================
    // TRANSACTION FILTERS
    // ==========================================

    const fromDate = document.getElementById("fromDate");
    const toDate = document.getElementById("toDate");

    const typeFilter = document.getElementById("typeFilter");
    const statusFilter = document.getElementById("statusFilter");

    const searchInput = document.getElementById("reportSearch");

    const applyButton = document.getElementById("applyFilters");
    const resetButton = document.getElementById("resetFilters");

    const rows = document.querySelectorAll(".report-row");

    const noData = document.getElementById("noReportData");
    const noReportText = document.getElementById("noReportText");

    const recordCount = document.getElementById("recordCount");
    const filterError = document.getElementById("filterError");

    function applyReportFilters() {

        const from = fromDate.value;
        const to = toDate.value;

        filterError.classList.add("hidden");

        if (from && to && from > to) {
            filterError.classList.remove("hidden");
            return;
        }

        const type = typeFilter.value.toLowerCase();
        const status = statusFilter.value.toLowerCase();

        const search = searchInput.value.trim().toLowerCase();

        let visibleCount = 0;

        rows.forEach(row => {

            const rowType = (row.dataset.type || "").toLowerCase();
            const rowStatus = (row.dataset.status || "").toLowerCase();
            const rowDate = row.dataset.date || "";

            const rowText = (row.innerText || "").toLowerCase();

            const matchesDate =
                (!from || (rowDate && rowDate >= from)) &&
                (!to || (rowDate && rowDate <= to));

            const matchesType =
                !type || rowType === type;

            const matchesStatus =
                !status || rowStatus === status;

            const matchesSearch =
                !search || rowText.includes(search);

            const matches =
                matchesDate &&
                matchesType &&
                matchesStatus &&
                matchesSearch;

            row.classList.toggle("hidden", !matches);

            if (matches) {
                visibleCount++;
            }
        });

        recordCount.textContent = visibleCount;

        if (noData) {
            noData.classList.toggle("hidden", visibleCount > 0);

            if (visibleCount === 0) {
                noReportText.textContent =
                    "No transactions match the selected filters.";
            }
        }

    }

    applyButton.addEventListener("click", applyReportFilters);

    searchInput.addEventListener("input", applyReportFilters);

    typeFilter.addEventListener("change", applyReportFilters);

    statusFilter.addEventListener("change", applyReportFilters);

    fromDate.addEventListener("change", applyReportFilters);

    toDate.addEventListener("change", applyReportFilters);


    // ==========================================
    // RESET FILTERS
    // ==========================================

    resetButton.addEventListener("click", function () {

        fromDate.value = "";
        toDate.value = "";

        typeFilter.value = "";
        statusFilter.value = "";

        searchInput.value = "";

        filterError.classList.add("hidden");

        applyReportFilters();

    });


    // ==========================================
    // EXPORT VISIBLE TRANSACTIONS TO CSV
    // ==========================================

    document.getElementById("exportCsvBtn")
        .addEventListener("click", function () {

            const visibleRows = [...rows].filter(
                row => !row.classList.contains("hidden")
            );

            if (visibleRows.length === 0) {
                alert("No transactions available to export.");
                return;
            }

            const headers = [
                "Transaction ID",
                "Description",
                "Category",
                "Date",
                "Amount",
                "Type",
                "Status"
            ];

            const csvRows = [headers];

            visibleRows.forEach(row => {

                const cells = [...row.querySelectorAll("td")];

                csvRows.push(
                    cells.map(cell =>
                        '"' + cell.innerText.trim()
                            .replace(/"/g, '""') + '"'
                    )
                );
            });

            const csvContent = csvRows
                .map(row => row.join(","))
                .join("\r\n");

            const blob = new Blob(
                ["\uFEFF" + csvContent],
                { type: "text/csv;charset=utf-8;" }
            );

            const url = URL.createObjectURL(blob);

            const link = document.createElement("a");

            link.href = url;
            link.download = "Gen-Z-CM-Finance-Report.csv";

            document.body.appendChild(link);

            link.click();

            link.remove();

            URL.revokeObjectURL(url);

        });

});
