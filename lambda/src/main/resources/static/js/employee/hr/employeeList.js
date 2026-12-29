
document.addEventListener("DOMContentLoaded", async function () {

    // Existing filters
    const searchInput = document.getElementById("employeeSearch");
    const roleFilter = document.getElementById("roleFilter");
    const statusFilter = document.getElementById("statusFilter");
    const resetButton = document.getElementById("resetFilters");

    // New filters
    const stateFilter = document.getElementById("state");
    const districtFilter = document.getElementById("district");

    const rows = Array.from(
        document.querySelectorAll("#employeeTableBody .employee-row")
    );

    const activeCount = document.getElementById("activeCount");
    const inactiveCount = document.getElementById("inactiveCount");
    const visibleCount = document.getElementById("visibleCount");
    const noResults = document.getElementById("noFilterResults");

    // Load Indian state and district data
    let states = [];

    try {

        const response = await fetch("/data/india-state-districts.json");

        if (!response.ok) {
            throw new Error("Unable to load state and district data");
        }

        states = await response.json();

        // Populate state dropdown
        states.forEach(state => {

            const option = document.createElement("option");

            option.value = state.stateName;
            option.textContent = state.stateName;

            stateFilter.appendChild(option);

        });

    } catch (error) {

        console.error("State/District loading error:", error);

    }

    // Load districts according to selected state
    function loadDistricts(selectedDistrict = "") {

        districtFilter.innerHTML =
            '<option value="">All Districts</option>';

        const selectedState = states.find(
            state => state.stateName.toLowerCase() ===
                     stateFilter.value.toLowerCase()
        );

        if (!selectedState) {

            districtFilter.disabled = true;
            return;

        }

        selectedState.districts.forEach(district => {

            const option = document.createElement("option");

            option.value = district.name;
            option.textContent = district.name;

            districtFilter.appendChild(option);

        });

        districtFilter.disabled = false;

        if (selectedDistrict) {
            districtFilter.value = selectedDistrict;
        }

    }

    // Main employee filtering function
    function filterEmployees() {

        const search = searchInput.value.trim().toLowerCase();

        const role = roleFilter.value.toLowerCase();

        const status = statusFilter.value.toLowerCase();

        const state = stateFilter.value.toLowerCase();

        const district = districtFilter.value.toLowerCase();

        let active = 0;
        let inactive = 0;
        let visible = 0;

        rows.forEach(row => {

            const name = (row.dataset.name || "").toLowerCase();

            const email = (row.dataset.email || "").toLowerCase();

            const id = (row.dataset.id || "").toLowerCase();

            const employeeRole = (row.dataset.role || "").toLowerCase();

            const employeeStatus = (row.dataset.status || "").toLowerCase();

            // New employee address values
            const employeeState = (row.dataset.state || "").toLowerCase();

            const employeeDistrict = (row.dataset.district || "").toLowerCase();

            // Search filter
            const matchesSearch =
                name.includes(search) ||
                email.includes(search) ||
                id.includes(search);

            // Role filter
            const matchesRole =
                !role || employeeRole === role;

            // Status filter
            const matchesStatus =
                !status || employeeStatus === status;

            // State filter
            const matchesState =
                !state || employeeState === state;

            // District filter
            const matchesDistrict =
                !district || employeeDistrict === district;

            // Combine all filters
            const matches =
                matchesSearch &&
                matchesRole &&
                matchesStatus &&
                matchesState &&
                matchesDistrict;

            row.style.display = matches ? "" : "none";

            if (matches) {

                visible++;

                if (employeeStatus === "active") {
                    active++;
                } else {
                    inactive++;
                }

            }

        });

        // Update counts
        activeCount.textContent = active;

        inactiveCount.textContent = inactive;

        visibleCount.textContent = visible;

        // No results message
        if (noResults) {

            noResults.style.display =
                visible === 0 ? "" : "none";

        }

    }

    // Existing event listeners
    searchInput.addEventListener("input", filterEmployees);

    roleFilter.addEventListener("change", filterEmployees);

    statusFilter.addEventListener("change", filterEmployees);

    // New state filter
    stateFilter.addEventListener("change", function () {

        loadDistricts();

        filterEmployees();

    });

    // New district filter
    districtFilter.addEventListener("change", filterEmployees);

    // Reset all filters
    resetButton.addEventListener("click", function () {

        searchInput.value = "";

        roleFilter.value = "";

        statusFilter.value = "";

        stateFilter.value = "";

        districtFilter.innerHTML =
            '<option value="">All Districts</option>';

        districtFilter.disabled = true;

        filterEmployees();

    });

    // Initial employee count
    filterEmployees();

});
