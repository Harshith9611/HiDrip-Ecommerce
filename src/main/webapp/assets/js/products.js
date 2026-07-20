/**
 * HiDrip Product Catalog Engine
 * Handles page submissions, search catalog submissions, and pagination routing.
 */

function submitDiscoveryForm() {
    document.getElementById("discoveryForm").submit();
}

function changePage(pageNum) {
    const pageField = document.getElementById("pageField");
    if (pageField) {
        pageField.value = pageNum;
        document.getElementById("discoveryForm").submit();
    }
}