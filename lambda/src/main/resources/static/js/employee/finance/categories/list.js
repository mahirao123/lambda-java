 const searchInput = document.getElementById('searchInput');
    const typeFilter = document.getElementById('typeFilter');
    const statusFilter = document.getElementById('statusFilter');
    const rows = document.querySelectorAll('.category-row');

    function filterRows() {
        const search = searchInput.value.toLowerCase();
        const type = typeFilter.value.toUpperCase();
        const status = statusFilter.value;
        let visible = 0;

        rows.forEach(row => {
            const matches = row.dataset.search.toLowerCase().includes(search)
                && (!type || row.dataset.type.toUpperCase() === type)
                && (!status || row.dataset.status === status);

            row.classList.toggle('hidden', !matches);
            if (matches) visible++;
        });

        document.getElementById('emptyMessage')
            .classList.toggle('hidden', visible !== 0 || rows.length === 0);
    }

    [searchInput, typeFilter, statusFilter].forEach(el =>
        el.addEventListener('input', filterRows)
    );