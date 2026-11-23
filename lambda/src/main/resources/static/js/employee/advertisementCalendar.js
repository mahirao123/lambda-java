
// ========================================
// SEARCH ADVERTISEMENTS
// DATE + TYPE + STATUS
// ========================================

function searchAdvertisements() {

    const dateInput = document.getElementById("advertisementDate");
    const typeInput = document.getElementById("advertisementType");
    const statusInput = document.getElementById("advertisementStatus");

    const searchResult = document.getElementById("searchResult");

    const table = document.getElementById("advertisementTable");

    const emptyMessage = document.getElementById("dateSearchEmpty");

    const initialEmptyMessage =
        document.getElementById("noAdvertisementMessage");

    const rows = document.querySelectorAll(".advertisement-row");

    // Get selected filters
    const selectedDate = dateInput.value;
    const selectedType = typeInput.value.trim().toLowerCase();
    const selectedStatus = statusInput.value.trim().toLowerCase();

    let foundCount = 0;

    // Search every advertisement
    rows.forEach(row => {

        const advertisementDate =
            (row.dataset.date || "").trim();

        const advertisementType =
            (row.dataset.type || "").trim().toLowerCase();

        const advertisementStatus =
            (row.dataset.status || "").trim().toLowerCase();

        // Date condition
        const dateMatch =
            selectedDate === "" ||
            advertisementDate === selectedDate;

        // Type condition
        const typeMatch =
            selectedType === "" ||
            advertisementType === selectedType;

        // Status condition
        const statusMatch =
            selectedStatus === "" ||
            advertisementStatus === selectedStatus;

        // All selected filters must match
        if (dateMatch && typeMatch && statusMatch) {

            row.style.display = "";

            foundCount++;

        } else {

            row.style.display = "none";

        }

    });

    // Hide initial empty message during filtering
    if (initialEmptyMessage) {
        initialEmptyMessage.style.display = "none";
    }

    // Show or hide table
    if (table) {
        table.style.display =
            foundCount > 0 ? "" : "none";
    }

    // Show or hide no-result message
    if (emptyMessage) {

        emptyMessage.classList.toggle(
            "hidden",
            foundCount > 0
        );

    }

    // Update search result
    if (foundCount > 0) {

        searchResult.textContent =
            foundCount + " advertisement(s) found.";

    } else {

        searchResult.textContent =
            "No advertisement present for the selected filters.";

    }

}


// ========================================
// RESET ALL SEARCH FILTERS
// ========================================

function resetAdvertisementSearch() {

    document.getElementById("advertisementDate").value = "";

    document.getElementById("advertisementType").value = "";

    document.getElementById("advertisementStatus").value = "";

    const table = document.getElementById("advertisementTable");

    const emptyMessage =
        document.getElementById("dateSearchEmpty");

    const initialEmptyMessage =
        document.getElementById("noAdvertisementMessage");

    const searchResult =
        document.getElementById("searchResult");

    const rows = document.querySelectorAll(".advertisement-row");

    // Restore all rows
    rows.forEach(row => {
        row.style.display = "";
    });

    // Restore table
    if (table) {
        table.style.display = rows.length > 0 ? "" : "none";
    }

    // Hide filtered empty message
    if (emptyMessage) {
        emptyMessage.classList.add("hidden");
    }

    // Show initial empty message only if database is empty
    if (initialEmptyMessage) {
        initialEmptyMessage.style.display =
            rows.length === 0 ? "" : "none";
    }

    searchResult.textContent =
        "Showing all advertisements.";

}


// ========================================
// COPY ADVERTISEMENT LINK
// ========================================

function copyAdvertisementLink(button) {

    const url = button.dataset.url;

    if (!url) {
        alert("Advertisement link not available.");
        return;
    }

    navigator.clipboard.writeText(url)
        .then(() => {

            const icon = button.querySelector("i");

            icon.className = "fa-solid fa-check";

            button.classList.replace("bg-blue-100", "bg-green-100");

            button.classList.replace("text-blue-700", "text-green-700");

            setTimeout(() => {

                icon.className = "fa-regular fa-copy";

                button.classList.replace("bg-green-100", "bg-blue-100");

                button.classList.replace("text-green-700", "text-blue-700");

            }, 1500);

        })
        .catch(error => {

            console.error("Copy failed:", error);

            alert("Unable to copy advertisement link.");

        });

}
