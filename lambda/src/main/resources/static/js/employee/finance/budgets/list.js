const searchInput = document.getElementById('searchInput');
    const yearFilter = document.getElementById('yearFilter');
    const statusFilter = document.getElementById('statusFilter');
    const rows = document.querySelectorAll('.budget-row');

    function filterBudgets() {
        const search = searchInput.value.toLowerCase();
        const year = yearFilter.value.toLowerCase();
        const status = statusFilter.value;
        let visible = 0;

        rows.forEach(row => {
            const matches = row.dataset.search.toLowerCase().includes(search)
                && row.dataset.year.toLowerCase().includes(year)
                && (!status || row.dataset.status === status);

            row.classList.toggle('hidden', !matches);
            if (matches) visible++;
        });

        document.getElementById('emptyMessage')
            .classList.toggle('hidden', visible !== 0 || rows.length === 0);
    }

    [searchInput, yearFilter, statusFilter].forEach(el =>
        el.addEventListener('input', filterBudgets)
    );