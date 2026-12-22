const MENSAGENS_DE_ERRO = {
    401: "Usuário ou senha incorretos.",
    403: "A página expirou. Recarregue e tente de novo.",
    429: "Muitas tentativas. Aguarde 15 minutos e tente de novo.",
};

const formulario = document.getElementById("formulario-login");
const botao = formulario.querySelector("button");

formulario.addEventListener("submit", async (evento) => {
    evento.preventDefault();
    mostrarErro("");
    botao.disabled = true;

    try {
        const resposta = await requisitar("/admin/login", "POST", new URLSearchParams(new FormData(formulario)));

        if (resposta.ok) {
            window.location.replace("/admin");
            return;
        }

        mostrarErro(MENSAGENS_DE_ERRO[resposta.status] ?? "Não foi possível entrar. Tente de novo.");
    } catch {
        mostrarErro("Sem conexão com o servidor.");
    }

    botao.disabled = false;
});
