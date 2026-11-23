

/* =========================================================
   EPAPER NAVIGATION
   Works with <button class="section-btn">
   First subcategory selected by default
   ========================================================= */

document.addEventListener("DOMContentLoaded", function () {

    const pages = Array.from(
        document.querySelectorAll(".epaper-page")
    );

    const buttons = Array.from(
        document.querySelectorAll(
            "#sectionNavigation .section-btn"
        )
    );

    const previousButton =
        document.getElementById("previousPage");

    const nextButton =
        document.getElementById("nextPage");

    const pageNumber =
        document.getElementById("pageNumber");

    if (!buttons.length) {
        console.warn("No subcategory buttons found.");
        return;
    }

    // =====================================================
    // FIND THE FIRST SUBCATEGORY ID
    // =====================================================

    const firstSubCategoryId =
        buttons[0].dataset.subcategoryId;

    // =====================================================
    // DETERMINE CURRENT PAGE
    // Prefer the server-selected subcategory.
    // Otherwise, select the first subcategory.
    // =====================================================

    let currentPage = -1;

    const serverSelectedButton = buttons.find(button =>
        button.classList.contains("active-section")
    );

    const selectedSubCategoryId = serverSelectedButton
        ? serverSelectedButton.dataset.subcategoryId
        : firstSubCategoryId;

    // Select the corresponding ePaper page by subcategory ID.
    currentPage = pages.findIndex(page =>
        String(page.dataset.subcategoryId) ===
        String(selectedSubCategoryId)
    );

    // Fall back to the server-rendered active page.
    if (currentPage < 0) {
        currentPage = pages.findIndex(page =>
            page.classList.contains("active-page")
        );
    }

    // Final fallback: first page.
    if (currentPage < 0) {
        currentPage = 0;
    }

    // =====================================================
    // SHOW PAGE AND UPDATE BUTTON COLORS
    // =====================================================

    function showPage(index) {

        if (!pages.length) {
            return;
        }

        currentPage =
            (index + pages.length) % pages.length;

        const currentPageElement = pages[currentPage];

        const currentSubCategoryId =
            currentPageElement.dataset.subcategoryId;

        // Show only the selected page.
        pages.forEach(function (page, i) {

            const isActive = i === currentPage;

            page.classList.toggle("hidden", !isActive);
            page.classList.toggle("active-page", isActive);
        });

        // Update the selected category button.
        let matchingButton = buttons.find(button =>
            String(button.dataset.subcategoryId) ===
            String(currentSubCategoryId)
        );

        // If no page ID matches, use the first button.
        if (!matchingButton) {
            matchingButton = buttons[0];
        }

        buttons.forEach(function (button) {

            button.classList.toggle(
                "active-section",
                button === matchingButton
            );
        });

        // Update page number.
        if (pageNumber) {
            pageNumber.textContent =
                `${currentPage + 1} / ${pages.length}`;
        }
    }

    // =====================================================
    // CATEGORY BUTTON CLICK
    // =====================================================

    buttons.forEach(function (button, index) {

        button.addEventListener("click", function () {

            const subCategoryId =
                this.dataset.subcategoryId;

            // Find page using subcategory ID.
            const pageIndex = pages.findIndex(page =>
                String(page.dataset.subcategoryId) ===
                String(subCategoryId)
            );

            if (pageIndex >= 0) {
                showPage(pageIndex);
            } else {
                // Still highlight the clicked button if
                // no corresponding page exists.
                buttons.forEach(function (item) {
                    item.classList.toggle(
                        "active-section",
                        item === button
                    );
                });

                console.warn(
                    "No ePaper page found for subcategory:",
                    subCategoryId
                );
            }
        });
    });

    // =====================================================
    // NEXT PAGE
    // =====================================================

    if (nextButton) {
        nextButton.addEventListener("click", function () {
            showPage(currentPage + 1);
        });
    }

    // =====================================================
    // PREVIOUS PAGE
    // =====================================================

    if (previousButton) {
        previousButton.addEventListener("click", function () {
            showPage(currentPage - 1);
        });
    }

    // =====================================================
    // KEYBOARD NAVIGATION
    // =====================================================

    document.addEventListener("keydown", function (event) {

        if (
            ["INPUT", "TEXTAREA", "SELECT"].includes(
                event.target.tagName
            ) ||
            event.target.isContentEditable
        ) {
            return;
        }

        if (event.key === "ArrowRight") {
            showPage(currentPage + 1);
        }

        if (event.key === "ArrowLeft") {
            showPage(currentPage - 1);
        }
    });

    // =====================================================
    // INITIALIZE FIRST OR SERVER-SELECTED SUBCATEGORY
    // =====================================================

    showPage(currentPage);

});

/* =========================================================
   ADVERTISEMENT VIDEO SOUND
   ========================================================= */

function toggleAdSound(button) {

    const wrapper = button.closest(".paper-ad-video-wrapper");

    if (!wrapper) {
        return;
    }

    const video = wrapper.querySelector("video");
    const icon = button.querySelector("i");

    if (!video || !icon) {
        return;
    }

    video.muted = !video.muted;

    if (video.muted) {

        icon.classList.remove("fa-volume-high");
        icon.classList.add("fa-volume-xmark");

        button.setAttribute(
            "aria-label",
            "Unmute advertisement"
        );

    } else {

        icon.classList.remove("fa-volume-xmark");
        icon.classList.add("fa-volume-high");

        button.setAttribute(
            "aria-label",
            "Mute advertisement"
        );
    }

    if (video.paused) {
        video.play().catch(error => {
            console.error("Video playback failed:", error);
        });
    }
}
