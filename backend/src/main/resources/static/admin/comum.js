// O servidor recusa alterações que não tragam este token (proteção contra CSRF)
function lerTokenCsrf() {
    const cookie = document.cookie.split("; ").find((item) => item.startsWith("XSRF-TOKEN="));
    return cookie ? decodeURIComponent(cookie.slice("XSRF-TOKEN=".length)) : "";
}

function requisitar(url, metodo = "GET", corpo) {
    const opcoes = { method: metodo, headers: {} };

    if (metodo !== "GET") {
        opcoes.headers["X-XSRF-TOKEN"] = lerTokenCsrf();
    }

    if (corpo instanceof URLSearchParams) {
        opcoes.body = corpo;
    } else if (corpo) {
        opcoes.headers["Content-Type"] = "application/json";
        opcoes.body = JSON.stringify(corpo);
    }

    return fetch(url, opcoes);
}

function mostrarErro(texto) {
    const erro = document.getElementById("erro");
    erro.textContent = texto;
    erro.hidden = !texto;
}
