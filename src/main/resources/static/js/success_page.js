document.addEventListener('DOMContentLoaded', function() {
        let seconds = 5;
        const countdownElement = document.getElementById('countdown');

        setInterval(() => {
            seconds--;
            countdownElement.textContent = seconds;
            if(seconds <= 0) {
                window.location.href = "/login";
            }
        }, 1000);
    });