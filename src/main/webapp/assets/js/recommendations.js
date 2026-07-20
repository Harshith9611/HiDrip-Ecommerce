/**
 * HiDrip Recommendations Carousel Engine
 * Vanilla JS touch-enabled carousel with smooth scrolling and auto-hiding arrows.
 */
document.addEventListener("DOMContentLoaded", () => {
    const wrappers = document.querySelectorAll(".carousel-wrapper");

    wrappers.forEach(wrapper => {
        const track = wrapper.querySelector(".carousel-track");
        const prevBtn = wrapper.querySelector(".carousel-btn-prev");
        const nextBtn = wrapper.querySelector(".carousel-btn-next");

        if (!track) return;

        // Auto-hide arrows based on scroll position
        const updateArrows = () => {
            if (!prevBtn || !nextBtn) return;
            const scrollLeft = track.scrollLeft;
            const maxScroll = track.scrollWidth - track.clientWidth;

            // Prevent showing prev arrow at the very beginning
            if (scrollLeft <= 5) {
                prevBtn.classList.add("hidden");
            } else {
                prevBtn.classList.remove("hidden");
            }

            // Prevent showing next arrow at the very end
            if (scrollLeft >= maxScroll - 5) {
                nextBtn.classList.add("hidden");
            } else {
                nextBtn.classList.remove("hidden");
            }
        };

        // Scroll listeners for buttons
        if (prevBtn) {
            prevBtn.addEventListener("click", () => {
                const item = track.firstElementChild;
                const scrollStep = item ? (item.clientWidth + 24) * 2 : 300;
                track.scrollBy({ left: -scrollStep, behavior: "smooth" });
            });
        }

        if (nextBtn) {
            nextBtn.addEventListener("click", () => {
                const item = track.firstElementChild;
                const scrollStep = item ? (item.clientWidth + 24) * 2 : 300;
                track.scrollBy({ left: scrollStep, behavior: "smooth" });
            });
        }

        // Add scroll track events
        track.addEventListener("scroll", updateArrows);
        window.addEventListener("resize", updateArrows);

        // Touch Swipe / Mouse Drag Scrolling Physics
        let isDown = false;
        let startX;
        let startScrollLeft;

        track.addEventListener("mousedown", (e) => {
            isDown = true;
            track.classList.add("active");
            startX = e.pageX - track.offsetLeft;
            startScrollLeft = track.scrollLeft;
            track.style.scrollBehavior = "auto";
        });

        track.addEventListener("mouseleave", () => {
            isDown = false;
            track.classList.remove("active");
            track.style.scrollBehavior = "smooth";
        });

        track.addEventListener("mouseup", () => {
            isDown = false;
            track.classList.remove("active");
            track.style.scrollBehavior = "smooth";
        });

        track.addEventListener("mousemove", (e) => {
            if (!isDown) return;
            e.preventDefault();
            const x = e.pageX - track.offsetLeft;
            const walk = (x - startX) * 1.5;
            track.scrollLeft = startScrollLeft - walk;
        });

        // Initialize arrow visibility
        setTimeout(updateArrows, 200);
    });
});
