
/* =====================================================
   PAYMENT LIST SEARCH AND FILTER
===================================================== */

function initializePaymentFilters() {

    const searchInput = document.getElementById("searchInput");
    const methodFilter = document.getElementById("methodFilter");
    const statusFilter = document.getElementById("statusFilter");

    const rows = document.querySelectorAll(".payment-row");
    const emptyMessage = document.getElementById("emptyMessage");

    // Stop if this page does not contain payment filters
    if (!searchInput || !methodFilter || !statusFilter) {
        return;
    }

    function filterPayments() {

        const search = searchInput.value.trim().toLowerCase();
        const method = methodFilter.value.toUpperCase();
        const status = statusFilter.value.toUpperCase();

        let visible = 0;

        rows.forEach(row => {

            const rowSearch = (row.dataset.search || "").toLowerCase();
            const rowMethod = (row.dataset.method || "").toUpperCase();
            const rowStatus = (row.dataset.status || "").toUpperCase();

            const matches =
                rowSearch.includes(search) &&
                (!method || rowMethod === method) &&
                (!status || rowStatus === status);

            row.classList.toggle("hidden", !matches);

            if (matches) {
                visible++;
            }

        });

        if (emptyMessage) {
            emptyMessage.classList.toggle("hidden", visible !== 0);
        }
    }

    searchInput.addEventListener("input", filterPayments);
    methodFilter.addEventListener("change", filterPayments);
    statusFilter.addEventListener("change", filterPayments);

    // Initial filtering
    filterPayments();
}


/* =====================================================
   PAYMENT TYPE: CUSTOMER RECEIPT / VENDOR PAYMENT
===================================================== */

function initializePaymentForm() {

    const paymentType = document.getElementById("paymentType");

    const invoiceSection = document.getElementById("invoiceSection");
    const vendorSection = document.getElementById("vendorSection");

    const invoiceId = document.getElementById("invoiceId");
    const vendorId = document.getElementById("vendorId");

    // This page may not contain the payment form
    if (
        !paymentType ||
        !invoiceSection ||
        !vendorSection ||
        !invoiceId ||
        !vendorId
    ) {
        return;
    }

    function updatePaymentFields(clearOther = false) {

        const type = paymentType.value;

        // Hide both sections initially
        invoiceSection.classList.add("hidden");
        vendorSection.classList.add("hidden");

        invoiceId.required = false;
        vendorId.required = false;

        if (type === "CUSTOMER_RECEIPT") {

            // Show customer invoice
            invoiceSection.classList.remove("hidden");

            invoiceId.required = true;

            if (clearOther) {
                vendorId.value = "";
            }

        } else if (type === "VENDOR_PAYMENT") {

            // Show vendor
            vendorSection.classList.remove("hidden");

            vendorId.required = true;

            if (clearOther) {
                invoiceId.value = "";
            }

        }

    }

    // Update fields when payment type changes
    paymentType.addEventListener("change", function () {
        updatePaymentFields(true);
    });

    // Preserve existing values on initial page load
    updatePaymentFields(false);
}


/* =====================================================
   INITIALIZE BOTH FEATURES
===================================================== */

function initializeFinancePage() {

    initializePaymentFilters();
    initializePaymentForm();

}

// Support scripts loaded before or after DOMContentLoaded
if (document.readyState === "loading") {

    document.addEventListener("DOMContentLoaded", initializeFinancePage);

} else {

    initializeFinancePage();

}
