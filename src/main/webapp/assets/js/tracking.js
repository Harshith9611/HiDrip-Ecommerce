// HiDrip Order Tracking Timeline Interactions

document.addEventListener("DOMContentLoaded", function () {
    const steps = document.querySelectorAll(".tracking-step");
    const fillBar = document.querySelector(".tracking-progress-fill");

    if (!fillBar) return;

    // Calculate progress percentage
    let activeIndex = -1;
    let isCancelled = false;

    steps.forEach((step, index) => {
        if (step.classList.contains("active")) {
            activeIndex = index;
        } else if (step.classList.contains("completed") && activeIndex < index) {
            activeIndex = index;
        }
        if (step.classList.contains("cancelled")) {
            isCancelled = true;
            activeIndex = index;
        }
    });

    // Set progress bar fill width
    if (isCancelled) {
        // Fill up to the cancelled step
        const percentage = (activeIndex / (steps.length - 1)) * 100;
        fillBar.style.width = percentage + "%";
        fillBar.style.background = "#ef4444";
    } else if (activeIndex !== -1) {
        const percentage = (activeIndex / (steps.length - 1)) * 100;
        fillBar.style.width = percentage + "%";
    } else {
        fillBar.style.width = "0%";
    }

    // Add mouse hover interactive micro-effects on history items
    const historyItems = document.querySelectorAll(".history-item");
    historyItems.forEach(item => {
        item.addEventListener("mouseenter", function () {
            this.style.transform = "translateX(5px)";
            this.style.transition = "transform 0.2s ease";
        });
        item.addEventListener("mouseleave", function () {
            this.style.transform = "translateX(0px)";
        });
    });
});
