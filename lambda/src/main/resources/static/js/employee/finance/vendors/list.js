
    const searchInput = document.getElementById('searchInput');
    const statusFilter = document.getElementById('statusFilter');
    const rows = document.querySelectorAll('.vendor-row');

    function filterVendors() {
        const search = searchInput.value.toLowerCase();
        const status = statusFilter.value;
        let visible = 0;

        rows.forEach(row => {
            const matches = row.dataset.search.toLowerCase().includes(search)
                && (!status || row.dataset.status === status);

            row.classList.toggle('hidden', !matches);
            if (matches) visible++;
        });

        document.getElementById('emptyMessage')
            .classList.toggle('hidden', visible !== 0 || rows.length === 0);
    }

    searchInput.addEventListener('input', filterVendors);
    statusFilter.addEventListener('change', filterVendors);
