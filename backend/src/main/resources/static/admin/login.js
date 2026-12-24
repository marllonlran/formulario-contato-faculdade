const ERROR_MESSAGES = {
    401: "Incorrect username or password.",
    403: "The page has expired. Reload it and try again.",
    429: "Too many attempts. Wait 15 minutes and try again.",
};

const form = document.getElementById("login-form");
const button = form.querySelector("button");

form.addEventListener("submit", async (event) => {
    event.preventDefault();
    showError("");
    button.disabled = true;

    try {
        const response = await sendRequest("/admin/login", "POST", new URLSearchParams(new FormData(form)));

        if (response.ok) {
            window.location.replace("/admin");
            return;
        }

        showError(ERROR_MESSAGES[response.status] ?? "Couldn't log in. Try again.");
    } catch {
        showError("No connection to the server.");
    }

    button.disabled = false;
});
