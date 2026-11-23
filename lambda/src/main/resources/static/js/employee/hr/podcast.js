
document.addEventListener("DOMContentLoaded", function () {

    console.log("Podcast Dashboard Loaded");

    // Calculate status when the page opens
    updateAllPodcastStatuses();

    // Initialize search
    initializePodcastSearch();

    // Recalculate status periodically in case the date changes
    // while the page remains open.
    setInterval(function () {
        updateAllPodcastStatuses();
        searchVideos();
    }, 60000);

});


/* =========================================================
   1. AUTOMATIC STATUS CALCULATION
========================================================= */

function getPodcastStatus(podcastDate) {

    if (!podcastDate) {
        return "unknown";
    }

    const parts = podcastDate.split("-");

    if (parts.length !== 3) {
        return "unknown";
    }

    const year = Number(parts[0]);
    const month = Number(parts[1]);
    const day = Number(parts[2]);

    // Parse as local date to avoid timezone problems
    const date = new Date(year, month - 1, day);
    date.setHours(0, 0, 0, 0);

    const today = new Date();
    today.setHours(0, 0, 0, 0);

    if (date < today) {
        return "expired";
    }

    if (date.getTime() === today.getTime()) {
        return "running";
    }

    return "upcoming";
}


/* =========================================================
   2. UPDATE STATUS BADGE
========================================================= */

function updatePodcastStatus(row) {

    const podcastDate = row.dataset.podcastDate || "";

    const status = getPodcastStatus(podcastDate);

    const badge = row.querySelector(".podcast-status-badge");

    if (!badge) {
        return;
    }

    // Remove previous colors
    badge.classList.remove(
        "bg-red-100",
        "text-red-800",
        "bg-blue-100",
        "text-blue-800",
        "bg-green-100",
        "text-green-800",
        "bg-gray-100",
        "text-gray-800"
    );

    // Update badge
    switch (status) {

        case "expired":

            badge.textContent = "Expired";

            badge.classList.add(
                "bg-red-100",
                "text-red-800"
            );

            break;


        case "running":

            badge.textContent = "Running";

            badge.classList.add(
                "bg-blue-100",
                "text-blue-800"
            );

            break;


        case "upcoming":

            badge.textContent = "Upcoming";

            badge.classList.add(
                "bg-green-100",
                "text-green-800"
            );

            break;


        default:

            badge.textContent = "Date Not Available";

            badge.classList.add(
                "bg-gray-100",
                "text-gray-800"
            );

    }

    // Save calculated status on the row for filtering
    row.dataset.podcastStatus = status;
}


/* =========================================================
   3. UPDATE ALL PODCAST STATUSES
========================================================= */

function updateAllPodcastStatuses() {

    const rows = document.querySelectorAll(".podcast-row");

    rows.forEach(function (row) {

        updatePodcastStatus(row);

    });

}


/* =========================================================
   4. INITIALIZE SEARCH
========================================================= */

function initializePodcastSearch() {

    const dateInput = document.getElementById("postedDate");

    const statusInput = document.getElementById("podcastStatus");

    if (dateInput) {

        dateInput.addEventListener("keydown", function (event) {

            if (event.key === "Enter") {
                event.preventDefault();
                searchVideos();
            }

        });

    }

    if (statusInput) {

        statusInput.addEventListener("keydown", function (event) {

            if (event.key === "Enter") {
                event.preventDefault();
                searchVideos();
            }

        });

    }

}


/* =========================================================
   5. SEARCH BY DATE AND STATUS
========================================================= */

function searchPodcasts() {

    const dateInput = document.getElementById("postedDate");

    const statusInput = document.getElementById("podcastStatus");

    const selectedDate = dateInput ? dateInput.value : "";

    const selectedStatus = statusInput
        ? statusInput.value.toLowerCase()
        : "";

    const rows = document.querySelectorAll(".podcast-row");

    const searchResult = document.getElementById("searchResult");

    const noResults = document.getElementById("filterNoResults");

    let visibleCount = 0;

    rows.forEach(function (row) {

        const podcastDate = row.dataset.podcastDate || "";

        const podcastStatus = row.dataset.podcastStatus || "unknown";


        // Date matching
        const dateMatches =
            selectedDate === "" ||
            podcastDate === selectedDate;


        // Status matching
        const statusMatches =
            selectedStatus === "" ||
            podcastStatus === selectedStatus;


        // Both filters must match
        const matches = dateMatches && statusMatches;

        if (matches) {

            row.style.display = "";

            visibleCount++;

        } else {

            row.style.display = "none";

        }

    });


    // Update result count
    if (searchResult) {

        searchResult.textContent =
            "Showing " + visibleCount +
            " of " + rows.length +
            " podcasts.";

    }


    // Show or hide no-result message
    if (noResults) {

        if (visibleCount === 0) {

            noResults.classList.remove("hidden");

        } else {

            noResults.classList.add("hidden");

        }

    }

}


/* =========================================================
   6. RESET SEARCH
========================================================= */

function resetPodcastSearch() {

    const dateInput = document.getElementById("postedDate");

    const statusInput = document.getElementById("podcastStatus");

    if (dateInput) {
        dateInput.value = "";
    }

    if (statusInput) {
        statusInput.value = "";
    }

    // Recalculate statuses before showing all rows
    updateAllPodcastStatuses();

    const rows = document.querySelectorAll(".podcast-row");

    rows.forEach(function (row) {

        row.style.display = "";

    });

    const searchResult = document.getElementById("searchResult");

    if (searchResult) {

        searchResult.textContent =
            "Showing all " + rows.length + " podcasts.";

    }

    const noResults = document.getElementById("filterNoResults");

    if (noResults) {
        noResults.classList.add("hidden");
    }

}
