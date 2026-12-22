// Endereço da API quando o site está publicado (ex.: "https://minha-api.exemplo.com").
// Enquanto estiver vazio, o envio pelo site publicado mostra uma mensagem de erro.
const URL_API_PRODUCAO = "";
const URL_API_LOCAL = "http://localhost:8080";

const EM_AMBIENTE_LOCAL = ["localhost", "127.0.0.1"].includes(window.location.hostname);
const URL_API = EM_AMBIENTE_LOCAL ? URL_API_LOCAL : URL_API_PRODUCAO;

const ERRO_GENERICO = "Não foi possível enviar sua mensagem. Tente novamente em alguns minutos.";
const CHAVE_ARMAZENAMENTO = "nome-contato";

function formatarTelefone(valor) {
    const digitos = valor.replace(/\D/g, "").slice(0, 11);
    const ddd = digitos.slice(0, 2);
    const numero = digitos.slice(2);

    if (digitos.length > 6) {
        return `(${ddd}) ${numero.slice(0, -4)}-${numero.slice(-4)}`;
    }

    if (digitos.length > 2) {
        return `(${ddd}) ${numero}`;
    }

    return digitos ? `(${digitos}` : "";
}

function salvarNome(nome) {
    try {
        sessionStorage.setItem(CHAVE_ARMAZENAMENTO, nome);
    } catch {
        return;
    }
}

function recuperarNome() {
    try {
        const nome = sessionStorage.getItem(CHAVE_ARMAZENAMENTO) ?? "";
        sessionStorage.removeItem(CHAVE_ARMAZENAMENTO);
        return nome;
    } catch {
        return "";
    }
}

function lerDados(formulario) {
    const dados = Object.fromEntries(new FormData(formulario));

    for (const campo in dados) {
        dados[campo] = dados[campo].trim();
    }

    dados.consentimento = formulario.elements["consentimento"].checked;
    return dados;
}

// Devolve null quando o contato foi salvo ou o texto do erro quando não foi.
async function enviarContato(dados) {
    if (!URL_API) {
        return ERRO_GENERICO;
    }

    try {
        const resposta = await fetch(`${URL_API}/api/contatos`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(dados),
        });

        if (resposta.status === 201) {
            return null;
        }

        if (resposta.status === 400) {
            const { mensagem, erros } = await resposta.json();
            return [mensagem, ...Object.values(erros)].join(" ");
        }

        return ERRO_GENERICO;
    } catch {
        return ERRO_GENERICO;
    }
}

function configurarFormulario(formulario) {
    const { mensagem, telefone } = formulario.elements;
    const contador = document.getElementById("contador");
    const botaoEnviar = formulario.querySelector('button[type="submit"]');
    const textoBotao = botaoEnviar.textContent;
    const erroEnvio = document.getElementById("erro-envio");

    const atualizarContador = () => {
        contador.textContent = `${mensagem.value.length} / ${mensagem.maxLength}`;
    };

    mensagem.addEventListener("input", atualizarContador);
    atualizarContador();

    telefone.addEventListener("input", () => {
        telefone.value = formatarTelefone(telefone.value);
    });

    formulario.addEventListener("submit", async (evento) => {
        evento.preventDefault();

        erroEnvio.hidden = true;
        botaoEnviar.disabled = true;
        botaoEnviar.textContent = "Enviando…";

        const dados = lerDados(formulario);
        const erro = await enviarContato(dados);

        if (erro) {
            erroEnvio.textContent = erro;
            erroEnvio.hidden = false;
            botaoEnviar.disabled = false;
            botaoEnviar.textContent = textoBotao;
            return;
        }

        salvarNome(dados.nome);
        window.location.href = formulario.action;
    });
}

function configurarPaginaAgradecimento(espacoNome) {
    const nome = recuperarNome();

    if (nome) {
        espacoNome.textContent = `, ${nome}`;
    }
}

const formularioContato = document.getElementById("formulario-contato");
const nomeSucesso = document.getElementById("nome-sucesso");

if (formularioContato) {
    configurarFormulario(formularioContato);
}

if (nomeSucesso) {
    configurarPaginaAgradecimento(nomeSucesso);
}
