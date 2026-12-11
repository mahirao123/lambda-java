const searchInput = document.getElementById('searchInput');
    const statusFilter = document.getElementById('statusFilter');
    const rows = document.querySelectorAll('.invoice-row');

    function filterInvoices() {
        const search = searchInput.value.toLowerCase();
        const status = statusFilter.value.toUpperCase();
        let visible = 0;

        rows.forEach(row => {
            const matches = row.dataset.search.toLowerCase().includes(search)
                && (!status || row.dataset.status.toUpperCase() === status);

            row.classList.toggle('hidden', !matches);
            if (matches) visible++;
        });

        document.getElementById('emptyMessage')
            .classList.toggle('hidden', visible !== 0 || rows.length === 0);
    }

    searchInput.addEventListener('input', filterInvoices);
    statusFilter.addEventListener('change', filterInvoices);

    document.getElementById('resetButton').addEventListener('click', () => {
        searchInput.value = '';
        statusFilter.value = '';
        filterInvoices();
    });