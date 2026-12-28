javascript
function filterCandidates() {

    const searchInput = document
        .getElementById("candidateSearch")
        .value.toLowerCase();

    const statusFilter = document
        .getElementById("statusFilter")
        .value;

    const rows = document.querySelectorAll(
        ".candidates-section tbody tr"
    );

    let visibleCount = 0;

    rows.forEach(row => {

        const rowText = row.textContent.toLowerCase();

        const status = row.querySelector(".status");

        const matchesSearch = rowText.includes(searchInput);

        const matchesStatus =
            statusFilter === "" ||
            status.classList.contains(statusFilter);

        const visible = matchesSearch && matchesStatus;

        row.style.display = visible ? "" : "none";

        if (visible) {
            visibleCount++;
        }
    });

    const counter = document.getElementById("candidateCount");

    counter.textContent =
        visibleCount +
        (visibleCount === 1
            ? " candidat affiché"
            : " candidats affichés");
}

document.addEventListener("DOMContentLoaded", function () {

    const searchInput = document.getElementById("candidateSearch");
    const statusFilter = document.getElementById("statusFilter");

    searchInput.addEventListener("input", filterCandidates);
    statusFilter.addEventListener("change", filterCandidates);

    filterCandidates();
});
