console.log("script loaded")

let currentTheme = getTheme();

// Initial setup (apply theme + button text)
document.querySelector('html').classList.add(currentTheme);

const changeThemeButton = document.querySelector('#theme-change-button');
changeThemeButton.querySelector('span').textContent = currentTheme === 'light' ? 'Dark' : 'Light';

// Add listener ONCE — not inside changeTheme()
changeThemeButton.addEventListener("click", changeTheme);

function changeTheme() {
    const oldTheme = currentTheme;
    
    // Toggle theme
    currentTheme = currentTheme === "dark" ? "light" : "dark";
    
    // Update localStorage
    setTheme(currentTheme);
    
    // Update DOM classes
    document.querySelector('html').classList.remove(oldTheme);
    document.querySelector('html').classList.add(currentTheme);
    
    // Update button text
    changeThemeButton.querySelector('span').textContent = currentTheme === 'light' ? 'Dark' : 'Light';
}

// set theme to localStorage
function setTheme(theme) {
    localStorage.setItem("theme", theme);
}

// get theme from localStorage
function getTheme() {
    return localStorage.getItem("theme") || "light";
}