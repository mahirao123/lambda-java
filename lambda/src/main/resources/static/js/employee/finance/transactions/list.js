const searchInput = document.getElementById('searchInput');
    const typeFilter = document.getElementById('typeFilter');
    const statusFilter = document.getElementById('statusFilter');
    const rows = document.querySelectorAll('.transaction-row');

    function filterTransactions() {
        const search = searchInput.value.toLowerCase();
        const type = typeFilter.value.toUpperCase();
        const status = statusFilter.value.toUpperCase();
        let visible = 0;

        rows.forEach(row => {
            const matches =
                row.dataset.search.toLowerCase().includes(search) &&
                (!type || row.dataset.type.toUpperCase() === type) &&
                (!status || row.dataset.status.toUpperCase() === status);

            row.classList.toggle('hidden', !matches);
            if (matches) visible++;
        });

        document.getElementById('emptyFilterMessage')
            .classList.toggle('hidden', visible !== 0 || rows.length === 0);
    }

    [searchInput, typeFilter, statusFilter].forEach(element =>
        element.addEventListener('input', filterTransactions)
    );