const dialog = document.getElementById("clearDialog");
const openButton = document.getElementById("openClearDialog");
const cancelButton = document.getElementById("cancelClear");

openButton.addEventListener("click", () => {
    dialog.hidden = false;
    cancelButton.focus();
});

cancelButton.addEventListener("click", () => {
    dialog.hidden = true;
    openButton.focus();
});

dialog.addEventListener("click", event => {
    if (event.target === dialog) {
        dialog.hidden = true;
        openButton.focus();
    }
});

document.addEventListener("keydown", event => {
    if (event.key === "Escape" && !dialog.hidden) {
        dialog.hidden = true;
        openButton.focus();
    }
});
