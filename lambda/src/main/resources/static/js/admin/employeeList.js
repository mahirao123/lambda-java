document.addEventListener('DOMContentLoaded', function () {

    const searchInput = document.getElementById('employeeSearch');
    const roleFilter = document.getElementById('roleFilter');
    const statusFilter = document.getElementById('statusFilter');
    const resetButton = document.getElementById('resetFilters');

    const rows = Array.from(
        document.querySelectorAll('.employee-row')
    );

    const visibleCount = document.getElementById('visibleCount');
    const activeCount = document.getElementById('activeCount');
    const inactiveCount = document.getElementById('inactiveCount');
    const noResults = document.getElementById('noFilterResults');

    function filterEmployees() {
        const search = searchInput.value.trim().toLowerCase();
        const selectedRole = roleFilter.value.toUpperCase();
        const selectedStatus = statusFilter.value.toLowerCase();

        let visible = 0;
        let active = 0;
        let inactive = 0;

        rows.forEach(function (row) {
            const name = (row.dataset.name || '').toLowerCase();
            const email = (row.dataset.email || '').toLowerCase();
            const id = (row.dataset.id || '').toLowerCase();
            const role = (row.dataset.role || '').toUpperCase();
            const status = (row.dataset.status || '').toLowerCase();

            // Counts are calculated across the complete rendered list.
            if (status === 'active') active++;
            if (status === 'inactive') inactive++;

            const matchesSearch =
                name.includes(search) ||
                email.includes(search) ||
                id.includes(search);

            const matchesRole =
                !selectedRole || role === selectedRole;

            const matchesStatus =
                !selectedStatus || status === selectedStatus;

            const matches =
                matchesSearch && matchesRole && matchesStatus;

            row.style.display = matches ? '' : 'none';

            if (matches) visible++;
        });

        visibleCount.textContent = visible;
        activeCount.textContent = active;
        inactiveCount.textContent = inactive;

        noResults.style.display =
            rows.length > 0 && visible === 0 ? '' : 'none';
    }

    searchInput.addEventListener('input', filterEmployees);
    roleFilter.addEventListener('change', filterEmployees);
    statusFilter.addEventListener('change', filterEmployees);

    resetButton.addEventListener('click', function () {
        searchInput.value = '';
        roleFilter.value = '';
        statusFilter.value = '';
        filterEmployees();
    });

    filterEmployees();
});