const URL_CONTATOS = "/api/admin/contatos";

const SETORES = {
    "admissions": "Admissão e matrícula",
    "tuition": "Mensalidades e bolsas",
    "registrar": "Secretaria acadêmica",
    "internships-careers": "Estágios e carreiras",
    "it-support": "Suporte de TI",
    "other": "Outro",
};

const PERFIS = {
    "prospective-student": "Futuro aluno",
    "current-student": "Aluno matriculado",
    "parent-guardian": "Pai, mãe ou responsável",
    "alumnus": "Ex-aluno",
};

const formatoData = new Intl.DateTimeFormat("pt-BR", { dateStyle: "short", timeStyle: "short" });

const lista = document.getElementById("lista");
const modelo = document.getElementById("modelo-mensagem");
const resumo = document.getElementById("resumo");
const vazio = document.getElementById("vazio");
const filtro = document.getElementById("somente-nao-lidas");
const botaoMais = document.getElementById("carregar-mais");

let pagina = 0;
let naoLidas = 0;
let carregamentoAtual = 0;

// Devolve a resposta ou null quando a ação falhou (o erro já aparece na página).
async function chamarApi(url, metodo, corpo) {
    mostrarErro("");

    try {
        const resposta = await requisitar(url, metodo, corpo);

        if (resposta.status === 401) {
            window.location.replace("/admin/login");
            return null;
        }

        if (resposta.ok) {
            return resposta;
        }
    } catch {
        // Sem conexão: cai na mensagem abaixo
    }

    mostrarErro("Não foi possível concluir a ação. Atualize a página e tente de novo.");
    return null;
}

function atualizarResumo(total) {
    naoLidas = total;
    resumo.textContent = total === 0 ? "Tudo lido" : `${total} não ${total === 1 ? "lida" : "lidas"}`;
}

function atualizarVazio() {
    vazio.hidden = lista.children.length > 0 || !botaoMais.hidden;
}

function montarLinkResposta(contato) {
    const assunto = encodeURIComponent(`Re: ${contato.assunto}`);
    return `mailto:${encodeURIComponent(contato.email)}?subject=${assunto}`;
}

// Os dados vêm de visitantes: use sempre textContent, nunca innerHTML.
function criarMensagem(contato) {
    const item = modelo.content.cloneNode(true).querySelector(".mensagem");
    const preencher = (seletor, texto) => {
        item.querySelector(seletor).textContent = texto;
    };

    preencher(".nome", `${contato.nome} ${contato.sobrenome}`);
    preencher("time", formatoData.format(new Date(contato.criadoEm)));
    preencher(".assunto", contato.assunto);
    preencher(".setor", SETORES[contato.setor] ?? contato.setor);
    preencher(".texto", contato.mensagem);
    preencher(".email", contato.email);
    preencher(".telefone", contato.telefone ?? "Não informado");
    preencher(".perfil", PERFIS[contato.perfil] ?? contato.perfil);
    item.querySelector(".responder").href = montarLinkResposta(contato);

    const botaoLida = item.querySelector(".alternar-lida");

    const mostrarEstado = () => {
        item.classList.toggle("nao-lida", !contato.lida);
        botaoLida.textContent = contato.lida ? "Marcar como não lida" : "Marcar como lida";
    };

    mostrarEstado();

    botaoLida.addEventListener("click", async () => {
        botaoLida.disabled = true;
        const lida = !contato.lida;

        if (await chamarApi(`${URL_CONTATOS}/${contato.id}`, "PATCH", { lida })) {
            contato.lida = lida;
            mostrarEstado();
            atualizarResumo(naoLidas + (lida ? -1 : 1));
        }

        botaoLida.disabled = false;
    });

    item.querySelector(".excluir").addEventListener("click", async () => {
        if (!window.confirm(`Excluir a mensagem de ${contato.nome}? Não dá para desfazer.`)) {
            return;
        }

        if (await chamarApi(`${URL_CONTATOS}/${contato.id}`, "DELETE")) {
            carregar();
        }
    });

    return item;
}

async function carregar(proximaPagina = 0) {
    const carregamento = ++carregamentoAtual;
    const parametros = new URLSearchParams({ somenteNaoLidas: filtro.checked, pagina: proximaPagina });
    const resposta = await chamarApi(`${URL_CONTATOS}?${parametros}`);

    if (!resposta) {
        return;
    }

    const dados = await resposta.json();

    // Ignora respostas antigas, como ao clicar no filtro duas vezes seguidas
    if (carregamento !== carregamentoAtual) {
        return;
    }

    pagina = proximaPagina;

    if (pagina === 0) {
        lista.replaceChildren();
    }

    lista.append(...dados.contatos.map(criarMensagem));
    botaoMais.hidden = !dados.temMais;
    atualizarResumo(dados.naoLidas);
    atualizarVazio();
}

filtro.addEventListener("change", () => carregar());
document.getElementById("atualizar").addEventListener("click", () => carregar());
botaoMais.addEventListener("click", () => carregar(pagina + 1));

document.getElementById("sair").addEventListener("click", async () => {
    if (await chamarApi("/admin/sair", "POST")) {
        window.location.replace("/admin/login");
    }
});

carregar();
