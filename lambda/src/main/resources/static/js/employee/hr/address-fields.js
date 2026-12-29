
document.addEventListener("DOMContentLoaded", async function () {

    const stateSelect = document.getElementById("state");
    const districtSelect = document.getElementById("district");

    if (!stateSelect || !districtSelect) {
        return;
    }

    // Preserve existing values for edit forms
    const currentState = stateSelect.dataset.currentState || stateSelect.value;
    const currentDistrict = districtSelect.dataset.currentDistrict || districtSelect.value;

    try {

        const response = await fetch("/data/india-state-districts.json");

        if (!response.ok) {
            throw new Error("Unable to load state and district data");
        }

        const states = await response.json();

        // Populate states
        states.forEach(state => {

            const option = document.createElement("option");

            option.value = state.stateName;
            option.textContent = state.stateName;

            stateSelect.appendChild(option);

        });

        // Restore selected state
        if (currentState) {
            stateSelect.value = currentState;
        }

        function loadDistricts(selectedDistrict = "") {

            districtSelect.innerHTML =
                '<option value="">Select District</option>';

            const selectedState = states.find(
                state => state.stateName === stateSelect.value
            );

            if (!selectedState) {
                districtSelect.disabled = true;
                return;
            }

            selectedState.districts.forEach(district => {

                const option = document.createElement("option");

                option.value = district.name;
                option.textContent = district.name;

                districtSelect.appendChild(option);

            });

            districtSelect.disabled = false;

            // Restore selected district on edit
            if (selectedDistrict) {
                districtSelect.value = selectedDistrict;
            }
        }

        // Load districts for existing state
        loadDistricts(currentDistrict);

        // Change district list when state changes
        stateSelect.addEventListener("change", function () {

            loadDistricts();

        });

    } catch (error) {

        console.error("Address dropdown error:", error);

        stateSelect.innerHTML =
            '<option value="">Unable to load states</option>';

        districtSelect.innerHTML =
            '<option value="">Unable to load districts</option>';

    }

});
