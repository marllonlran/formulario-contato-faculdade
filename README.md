# Fale conosco — Faculdade Horizonte

Página de contato de uma faculdade fictícia, com Frontend em **HTML, CSS e JavaScript puros** (sem frameworks) e Backend em **Java com Spring Boot e MySQL**. O projeto começou como um exercício de Frontend para praticar marcação semântica, estilização responsiva e interatividade básica.

🔗 **Demonstração:** https://marllonlran.github.io/formulario-contato-faculdade/

> O GitHub Pages publica o Frontend; a API e o MySQL ficam hospedados no Railway.

## Funcionalidades

- Formulário dividido em duas seções: **Sobre você** e **Sua mensagem**
- Validação nativa do navegador (campos obrigatórios, formato de e-mail e tamanho mínimo)
- Mensagens de erro exibidas somente depois que o usuário interage com o campo, vinculadas a ele por `aria-describedby` para leitores de tela
- Seletor de perfil estilizado como "chips" (Futuro aluno, Aluno matriculado etc.)
- Contador de caracteres em tempo real no campo de mensagem
- Máscara automática de telefone no formato brasileiro: `(00) 00000-0000`
- Botão de envio muda para "Enviando…" para evitar envios duplicados
- Mensagens salvas no MySQL por uma API REST, com validação também no servidor
- Erro exibido na própria página quando o envio falha, sem perder o que foi digitado
- Página de administração com login para ler e gerenciar as mensagens
- Página de administração com login para ler e gerenciar as mensagens
- Página de agradecimento que cumprimenta o usuário pelo nome
- Layout responsivo (funciona bem em dispositivos móveis)
- Modo escuro automático, que acompanha o tema do sistema
- Respeita a configuração de acessibilidade "reduzir movimento"

## Tecnologias

| Tecnologia | Uso |
| --- | --- |
| HTML5 | Estrutura semântica e validação do formulário |
| CSS3 | Propriedades personalizadas, Grid, Flexbox, `clamp()`, media queries e pseudo-classes |
| JavaScript | Tratamento de eventos, manipulação do DOM, `fetch` e `sessionStorage` |
| Google Fonts | Fraunces (títulos) e Inter (texto) |
| Java 25 e Spring Boot 4.2 | API REST (Web MVC, Validation, Data JPA e Security) |
| MySQL | Banco de dados da aplicação |
| H2, JUnit e MockMvc | Testes automatizados, com banco em memória |
| Docker e Railway | Empacotamento e hospedagem do Backend |

## Estrutura do projeto

```
.
├── index.html        # Página do formulário de contato
├── obrigado.html     # Página exibida após o envio
├── css/
│   └── styles.css    # Todos os estilos
├── js/
│   └── main.js       # Contador, máscara de telefone, URL da API e envio
└── backend/          # API em Spring Boot
    └── src/
        ├── main/java/br/com/horizonte/contato/
        │   ├── config/      # CORS, login e segurança, login e segurança
        │   ├── controller/  # Endpoints e tratamento de erros
        │   ├── dto/         # Dados de entrada e saída da API
        │   ├── model/       # Entidade Contato
        │   └── repository/  # Acesso ao banco
        ├── main/resources/static/admin/  # Telas da administração
        ├── main/resources/static/admin/  # Telas da administração
        └── test/            # Testes com H2
```

## Como executar

### Requisitos

- JDK 25
- MySQL 8.4 (o Maven não precisa ser instalado: o projeto usa o Maven Wrapper)
- Um servidor local para o Frontend, como a extensão **Live Server** do VS Code

### 1. Clonar o repositório

```bash
git clone https://github.com/marllonlran/formulario-contato-faculdade.git
```

### 2. Criar o banco

No MySQL, conectado como `root`, crie o banco e um usuário só para a aplicação, trocando a senha do exemplo:

```sql
CREATE DATABASE contato_faculdade CHARACTER SET utf8mb4;
CREATE USER 'contato_app'@'localhost' IDENTIFIED BY 'troque-esta-senha';
GRANT ALL PRIVILEGES ON contato_faculdade.* TO 'contato_app'@'localhost';
```

A tabela `contatos` é criada automaticamente quando o Backend sobe.

### 3. Rodar o Backend

No PowerShell:

```powershell
cd backend
$env:DB_SENHA = "a-senha-que-você-criou"
$env:ADMIN_SENHA = "outra-senha-com-12-caracteres-ou-mais"
$env:ADMIN_SENHA = "outra-senha-com-12-caracteres-ou-mais"
.\mvnw.cmd spring-boot:run
```

Para conferir, abra http://localhost:8080/api/ping.

> `Access denied` no log indica que a `DB_SENHA` está errada ou não foi definida nesse terminal. `Communications link failure` indica que o MySQL não está rodando.

### 4. Abrir o Frontend

Abra o `index.html` com o **Live Server** (porta 5500). Abrir o arquivo com dois cliques não funciona para o envio, porque o CORS só libera os endereços configurados.

### Testes

Os testes usam H2 em memória, então não precisam do MySQL nem de variáveis de ambiente:

```powershell
cd backend
.\mvnw.cmd test
```

## Variáveis de ambiente

| Variável | Obrigatória | Valor padrão |
| --- | --- | --- |
| `DB_SENHA` | Sim | — |
| `ADMIN_SENHA` | Sim (mínimo de 12 caracteres) | — |
| `ADMIN_USUARIO` | Não | `admin` |
| `ADMIN_SENHA` | Sim (mínimo de 12 caracteres) | — |
| `ADMIN_USUARIO` | Não | `admin` |
| `DB_USUARIO` | Não | `contato_app` |
| `DB_URL` | Não | `jdbc:mysql://localhost:3306/contato_faculdade` |
| `CORS_ORIGENS` | Não | `http://localhost:5500,http://127.0.0.1:5500,https://marllonlran.github.io` |

No Frontend, o endereço da API publicada fica na constante `URL_API_PRODUCAO`, no início de `js/main.js`. Em `localhost`, o formulário usa sempre `http://localhost:8080`.

A porta da API também pode ser trocada pela variável `PORT` (padrão `8080`).

### Publicar uma nova versão da API

Com a CLI do Railway instalada e conectada ao projeto:

```powershell
cd backend
railway up . --path-as-root --service api
```

## Página de administração

Em `/admin`, no endereço do Backend, o administrador lê, responde, marca como lidas e exclui as mensagens.

- Login com Spring Security e senha definida só por variável de ambiente
- Bloqueio de 15 minutos após 5 senhas erradas do mesmo endereço
- Proteção contra CSRF e política de conteúdo (CSP) contra scripts injetados
- CORS liberado apenas para o envio do formulário; rotas não previstas são negadas

## Página de administração

Em `/admin`, no endereço do Backend, o administrador lê, responde, marca como lidas e exclui as mensagens.

- Login com Spring Security e senha definida só por variável de ambiente
- Bloqueio de 15 minutos após 5 senhas erradas do mesmo endereço
- Proteção contra CSRF e política de conteúdo (CSP) contra scripts injetados
- CORS liberado apenas para o envio do formulário; rotas não previstas são negadas

## Endpoints

| Método | Rota | Descrição | Respostas |
| --- | --- | --- | --- |
| `GET` | `/api/ping` | Verifica se a API está no ar | `200` |
| `POST` | `/api/contatos` | Valida e salva um contato | `201` ou `400` |
| `GET` | `/api/admin/contatos` | Lista os contatos 🔒 | `200` ou `401` |
| `PATCH` | `/api/admin/contatos/{id}` | Marca como lida ou não lida 🔒 | `200`, `400`, `401`, `403` ou `404` |
| `DELETE` | `/api/admin/contatos/{id}` | Exclui um contato 🔒 | `204`, `401`, `403` ou `404` |

🔒 Exige login de administrador.
| `GET` | `/api/admin/contatos` | Lista os contatos 🔒 | `200` ou `401` |
| `PATCH` | `/api/admin/contatos/{id}` | Marca como lida ou não lida 🔒 | `200`, `400`, `401`, `403` ou `404` |
| `DELETE` | `/api/admin/contatos/{id}` | Exclui um contato 🔒 | `204`, `401`, `403` ou `404` |

🔒 Exige login de administrador.

Exemplo de corpo para `POST /api/contatos` (só `telefone` é opcional):

```json
{
  "nome": "Ana",
  "sobrenome": "Silva",
  "email": "ana@exemplo.com",
  "telefone": "(83) 98888-7777",
  "perfil": "current-student",
  "setor": "registrar",
  "assunto": "Histórico escolar",
  "mensagem": "Gostaria de solicitar meu histórico escolar.",
  "consentimento": true
}
```

- `perfil`: `prospective-student`, `current-student`, `parent-guardian` ou `alumnus`
- `setor`: `admissions`, `tuition`, `registrar`, `internships-careers`, `it-support` ou `other`

Resposta `201`:

```json
{ "id": 1, "mensagem": "Contato salvo com sucesso." }
```

Resposta `400`:

```json
{
  "mensagem": "Confira os campos do formulário.",
  "erros": { "email": "Informe um e-mail válido." }
}
```

## O que aprendi

### HTML

- Estruturei o formulário com tags **semânticas**: `<main>`, `<form>`, `<fieldset>` e `<legend>` para agrupar campos relacionados.
- Vinculei cada `<label>` ao seu campo com `for` e `id`, o que melhora a acessibilidade e permite clicar no rótulo para focar o campo.
- Agrupei os chips de perfil em um `<fieldset>` próprio com `<legend>`, a forma nativa de rotular um grupo de botões de opção.
- Vinculei cada mensagem de erro ao seu campo com `aria-describedby`, para que os leitores de tela a anunciem.
- Usei os tipos de input corretos (`email`, `tel`, `radio`, `checkbox`) e atributos como `required`, `minlength`, `maxlength` e `autocomplete`, para que o próprio navegador valide os dados e ajude o usuário.
- Entendi a diferença entre usar `<br>` para espaçamento e deixar o espaçamento a cargo do CSS.

### CSS

- Organizei cores e tamanhos em **propriedades personalizadas** (`:root`), de modo que o tema pode ser alterado editando poucos valores.
- Implementei o **modo escuro** com `prefers-color-scheme`, redefinindo apenas essas variáveis, e desativei as transições com `prefers-reduced-motion`.
- Usei `:is()` para aplicar uma regra a vários seletores e `clamp()` para um título que se ajusta ao tamanho da tela.
- Usei **Grid** para posicionar campos lado a lado e **Flexbox** para alinhar rótulos, chips e a caixa de seleção.
- Deixei o layout **responsivo** com `@media`: no celular, os campos ficam em uma única coluna e o botão ocupa toda a largura.
- Estilizei os estados de interação: `:hover`, `:focus-visible`, `:checked` e `:user-invalid`.
- Transformei os botões de opção em chips ocultando visualmente o input e estilizando o `<span>` adjacente com o combinador `+`.
- **Um bug que me ensinou muito:** esqueci um `;` e uma `}` em uma regra, e todo o CSS abaixo dela parou de funcionar. Aprendi a conferir se as chaves estão fechadas corretamente e a prestar atenção aos avisos do editor.

### JavaScript

- Dividi o script em funções pequenas e com nomes claros (`formatarTelefone`, `salvarNome`, `recuperarNome`, `configurarFormulario`, `configurarPaginaAgradecimento`), cada uma com uma única responsabilidade.
- Selecionei elementos com `getElementById` e `form.elements` e tratei as ações do usuário com `addEventListener`.
- Criei um **contador de caracteres** atualizado no evento `input`.
- Criei uma **máscara de telefone** usando uma expressão regular (`/\D/g`) para manter apenas os dígitos antes de formatá-los.
- No envio, uso `event.preventDefault()`, desativo o botão e mando os dados para a API com `fetch`. Só depois de o contato ser salvo o nome vai para o `sessionStorage` e a página redireciona para o `action` do formulário.
- Usei `try/catch` para que a página continue funcionando mesmo se o navegador bloquear o armazenamento.
- Aprendi a usar **um único arquivo JS em duas páginas**, verificando se cada elemento existe antes de usá-lo.

## Próximos passos

- [x] Enviar os dados para um Backend em Java com Spring Boot e MySQL
- [x] Hospedar o Backend para que o envio funcione no site publicado
- [x] Adicionar modo escuro com `prefers-color-scheme`
- [x] Vincular as mensagens de erro aos campos com `aria-describedby`
- [x] Colocar o grupo de chips em um `<fieldset>` próprio
- [ ] Adicionar um botão para alternar manualmente entre os temas claro e escuro

## Autor

Desenvolvido por **Marllon Lorran** — [LinkedIn](https://www.linkedin.com/in/marllonlran/) · [GitHub](https://github.com/marllonlran)
