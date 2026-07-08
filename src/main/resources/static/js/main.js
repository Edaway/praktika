document.addEventListener("DOMContentLoaded", function() {
    initTableAnimations();
    initBadgesAnimations();
    initParticles();
    initCardAnimations();
    initButtonsAnimation();
    initInputsAnimation();
});

function initTableAnimations() {
    var rows = document.querySelectorAll("table tr:not(:first-child)");
    rows.forEach(function(row, index) {
        row.style.opacity = "0";
        row.style.transform = "translateY(20px)";
        row.style.transition = "all 0.4s ease-out";
        setTimeout(function() {
            row.style.opacity = "1";
            row.style.transform = "translateY(0)";
        }, index * 100);
    });
}

function initBadgesAnimations() {
    var badges = document.querySelectorAll(".badge, .status-badge, .status-badge-detail");
    badges.forEach(function(badge) {
        badge.addEventListener("mouseenter", function() {
            this.style.transform = "scale(1.1)";
            this.style.transition = "transform 0.2s cubic-bezier(0.175, 0.885, 0.32, 1.275)";
        });
        badge.addEventListener("mouseleave", function() {
            this.style.transform = "scale(1)";
        });
    });
}

function initParticles() {
    var container = document.body;
    var count = 15;
    for (var i = 0; i < count; i++) {
        var particle = document.createElement("div");
        var size = Math.random() * 6 + 4;
        var x = Math.random() * 100;
        var y = Math.random() * 100;
        var speedX = (Math.random() - 0.5) * 0.5;
        var speedY = (Math.random() - 0.5) * 0.5;

        particle.style.position = "fixed";
        particle.style.width = size + "px";
        particle.style.height = size + "px";
        particle.style.background = "rgba(26, 86, 219, 0.12)";
        particle.style.borderRadius = "50%";
        particle.style.left = x + "vw";
        particle.style.top = y + "vh";
        particle.style.pointerEvents = "none";
        particle.style.zIndex = "-1";

        container.appendChild(particle);

        animateParticle(particle, speedX, speedY, x, y);
    }
}

function animateParticle(el, speedX, speedY, posX, posY) {
    function move() {
        posX += speedX;
        posY += speedY;
        if (posX < 0 || posX > 100) speedX *= -1;
        if (posY < 0 || posY > 100) speedY *= -1;
        el.style.left = posX + "vw";
        el.style.top = posY + "vh";
        requestAnimationFrame(move);
    }
    move();
}

function initCardAnimations() {
    var cards = document.querySelectorAll(".card, .main-card, .detail-card, .login-card");
    cards.forEach(function(card) {
        card.addEventListener("mouseenter", function() {
            this.style.transition = "transform 0.3s ease, box-shadow 0.3s ease";
        });
    });
}

function initButtonsAnimation() {
    var buttons = document.querySelectorAll(".btn, .btn-action, .btn-back, .btn-small");
    buttons.forEach(function(button) {
        button.addEventListener("mouseenter", function() {
            this.style.transition = "all 0.3s cubic-bezier(0.175, 0.885, 0.32, 1.275)";
        });
    });
}

function initInputsAnimation() {
    var inputs = document.querySelectorAll("input, select");
    inputs.forEach(function(input) {
        input.addEventListener("focus", function() {
            this.parentElement.style.transition = "all 0.3s ease";
        });
    });
}

function showError(message) {
    var errorDiv = document.querySelector(".error");
    if (errorDiv) {
        errorDiv.style.display = "block";
        errorDiv.innerHTML = message;
        errorDiv.style.animation = "none";
        setTimeout(function() {
            errorDiv.style.animation = "fadeIn 0.4s ease";
        }, 10);
    }
}
