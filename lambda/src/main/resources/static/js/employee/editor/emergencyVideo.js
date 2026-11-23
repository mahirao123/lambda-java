document.addEventListener("DOMContentLoaded", function () {

    console.log("Video Dashboard Loaded");

    initializeVideoSearch();

    initializeEmergencyVideos();

});


/* =========================================================
   VIDEO SEARCH
========================================================= */

function initializeVideoSearch() {

    const dateInput = document.getElementById("postedDate");
    const typeInput = document.getElementById("videoType");
    const statusInput = document.getElementById("videoStatus");

    if (!dateInput || !typeInput || !statusInput) {
        console.error("Video search filters not found.");
        return;
    }

    // Search when pressing Enter in date field
    dateInput.addEventListener("keydown", function (event) {

        if (event.key === "Enter") {

            event.preventDefault();

            searchVideos();

        }

    });

}


/* =========================================================
   SEARCH VIDEOS
========================================================= */

function searchVideos() {

    const selectedDate =
        document.getElementById("postedDate").value;

    const selectedType =
        document.getElementById("videoType").value;

    const selectedStatus =
        document.getElementById("videoStatus").value;

    const rows =
        document.querySelectorAll(".video-row");

    const searchResult =
        document.getElementById("searchResult");

    const noResults =
        document.getElementById("filterNoResults");

    let visibleCount = 0;

    rows.forEach(function (row) {

        const registerDate =
            row.dataset.registerDate || "";

        const hasEmergency =
            row.dataset.hasEmergency === "true";

        const hasYoutube =
            row.dataset.hasYoutube === "true";

        const hasInstagram =
            row.dataset.hasInstagram === "true";

        const hasFacebook =
            row.dataset.hasFacebook === "true";


        /* =====================================================
           DATE FILTER
        ===================================================== */

        const dateMatches =
            !selectedDate ||
            registerDate === selectedDate;


        /* =====================================================
           VIDEO TYPE FILTER
        ===================================================== */

        let typeMatches = true;

        switch (selectedType) {

            case "emergencyVideo":

                typeMatches = hasEmergency;

                break;

            case "youtube":

                typeMatches = hasYoutube;

                break;

            case "instagram":

                typeMatches = hasInstagram;

                break;

            case "facebook":

                typeMatches = hasFacebook;

                break;

            case "noVideo":

                typeMatches =
                    !hasEmergency &&
                    !hasYoutube &&
                    !hasInstagram &&
                    !hasFacebook;

                break;

            default:

                typeMatches = true;

        }


        /* =====================================================
           VIDEO STATUS FILTER
        ===================================================== */

        const hasAnyVideo =
            hasEmergency ||
            hasYoutube ||
            hasInstagram ||
            hasFacebook;

        let statusMatches = true;

        if (selectedStatus === "available") {

            statusMatches = hasAnyVideo;

        }

        else if (selectedStatus === "unavailable") {

            statusMatches = !hasAnyVideo;

        }


        /* =====================================================
           FINAL RESULT
        ===================================================== */

        const matches =
            dateMatches &&
            typeMatches &&
            statusMatches;


        if (matches) {

            row.style.display = "";

            visibleCount++;

        }

        else {

            row.style.display = "none";

            // Pause videos in hidden rows
            row.querySelectorAll("video").forEach(function (video) {

                video.pause();

            });

        }

    });


    /* =====================================================
       SEARCH RESULT MESSAGE
    ===================================================== */

    if (searchResult) {

        searchResult.textContent =
            "Showing " + visibleCount +
            " of " + rows.length +
            " videos.";

    }


    /* =====================================================
       NO RESULTS MESSAGE
    ===================================================== */

    if (noResults) {

        if (visibleCount === 0) {

            noResults.classList.remove("hidden");

        }

        else {

            noResults.classList.add("hidden");

        }

    }

}


/* =========================================================
   RESET SEARCH
========================================================= */

function resetVideoSearch() {

    document.getElementById("postedDate").value = "";

    document.getElementById("videoType").value = "";

    document.getElementById("videoStatus").value = "";


    const rows =
        document.querySelectorAll(".video-row");

    rows.forEach(function (row) {

        row.style.display = "";

    });


    const searchResult =
        document.getElementById("searchResult");

    if (searchResult) {

        searchResult.textContent =
            "Showing all " + rows.length + " videos.";

    }


    const noResults =
        document.getElementById("filterNoResults");

    if (noResults) {

        noResults.classList.add("hidden");

    }

}


/* =========================================================
   EMERGENCY VIDEO INITIALIZATION
========================================================= */

function initializeEmergencyVideos() {

    const videos =
        document.querySelectorAll(".emergency-video");


    videos.forEach(function (video) {

        const container =
            video.closest(".emergency-video-container");

        const playButton =
            container.querySelector(".emergency-play-button");


        // Never autoplay
        video.pause();

        video.currentTime = 0;


        /* VIDEO PLAY EVENT */

        video.addEventListener("play", function () {

            playButton.classList.add("hidden");

        });


        /* VIDEO PAUSE EVENT */

        video.addEventListener("pause", function () {

            playButton.classList.remove("hidden");

        });


        /* VIDEO ENDED EVENT */

        video.addEventListener("ended", function () {

            playButton.classList.remove("hidden");

        });

    });

}


/* =========================================================
   PLAY / PAUSE EMERGENCY VIDEO
========================================================= */

function toggleEmergencyVideo(button) {

    const container =
        button.closest(".emergency-video-container");

    if (!container) {
        return;
    }

    const video =
        container.querySelector(".emergency-video");

    if (!video) {
        return;
    }


    /* =====================================================
       PAUSE OTHER VIDEOS
    ===================================================== */

    document.querySelectorAll(".emergency-video").forEach(function (otherVideo) {

        if (otherVideo !== video) {

            otherVideo.pause();

        }

    });


    /* =====================================================
       TOGGLE CURRENT VIDEO
    ===================================================== */

    if (video.paused) {

        video.play()
            .then(function () {

                button.classList.add("hidden");

            })
            .catch(function (error) {

                console.error("Unable to play emergency video:", error);

                button.classList.remove("hidden");

                alert(
                    "Unable to play this video. " +
                    "Please check the video URL or browser permissions."
                );

            });

    }

    else {

        video.pause();

        button.classList.remove("hidden");

    }

}


/* =========================================================
   OPTIONAL: STOP ALL EMERGENCY VIDEOS
========================================================= */

function stopAllEmergencyVideos() {

    document.querySelectorAll(".emergency-video").forEach(function (video) {

        video.pause();

        video.currentTime = 0;

    });

}

