document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("interviewSearch");
    const statusFilter = document.getElementById("statusFilter");
    const resultFilter = document.getElementById("resultFilter");

    const rows = document.querySelectorAll(".interview-row");
    const noResult = document.getElementById("noSearchResult");

    function filterInterviews() {

        const searchValue = searchInput.value.toLowerCase().trim();
        const selectedStatus = statusFilter.value;
        const selectedResult = resultFilter.value;

        let visibleCount = 0;

        rows.forEach(row => {

            const rowText = row.innerText.toLowerCase();

            const rowStatus = row.dataset.status || "";
            const rowResult = row.dataset.result || "";

            const matchesSearch = rowText.includes(searchValue);

            const matchesStatus =
                selectedStatus === "" || rowStatus === selectedStatus;

            const matchesResult =
                selectedResult === "" || rowResult === selectedResult;

            const visible =
                matchesSearch && matchesStatus && matchesResult;

            row.style.display = visible ? "" : "none";

            if (visible) {
                visibleCount++;
            }

        });

        if (noResult) {
            noResult.classList.toggle(
                "hidden",
                visibleCount !== 0 || rows.length === 0
            );
        }
    }

    searchInput.addEventListener("input", filterInterviews);
    statusFilter.addEventListener("change", filterInterviews);
    resultFilter.addEventListener("change", filterInterviews);

});
