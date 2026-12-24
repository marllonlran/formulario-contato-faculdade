// The server rejects changes that do not include this token (CSRF protection)
function readCsrfToken() {
    const cookie = document.cookie.split("; ").find((item) => item.startsWith("XSRF-TOKEN="));
    return cookie ? decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) : "";
}

function sendRequest(url, method = "GET", body) {
    const options = { method, headers: {} };

    if (method !== "GET") {
        options.headers["X-XSRF-TOKEN"] = readCsrfToken();
    }

    if (body instanceof URLSearchParams) {
        options.body = body;
    } else if (body) {
        options.headers["Content-Type"] = "application/json";
        options.body = JSON.stringify(body);
    }

    return fetch(url, options);
}

function showError(text) {
    const error = document.getElementById("error");
    error.textContent = text;
    error.hidden = !text;
}
