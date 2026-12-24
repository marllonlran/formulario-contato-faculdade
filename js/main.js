// API address used by the published site.
// If left empty, submitting from the published site shows an error message.
const PRODUCTION_API_URL = "https://api-production-4a282670.up.railway.app";
const LOCAL_API_URL = "http://localhost:8080";

const IS_LOCAL = ["localhost", "127.0.0.1"].includes(window.location.hostname);
const API_URL = IS_LOCAL ? LOCAL_API_URL : PRODUCTION_API_URL;

const GENERIC_ERROR = "We couldn't send your message. Please try again in a few minutes.";
const VALIDATION_ERROR = "Please check the form fields and try again.";
const STORAGE_KEY = "contact-name";

// Field names expected by the API
const API_FIELDS = {
    firstName: "nome",
    lastName: "sobrenome",
    email: "email",
    phone: "telefone",
    role: "perfil",
    department: "setor",
    subject: "assunto",
    message: "mensagem",
};

function formatPhone(value) {
    const digits = value.replace(/\D/g, "").slice(0, 11);
    const areaCode = digits.slice(0, 2);
    const number = digits.slice(2);

    if (digits.length > 6) {
        return `(${areaCode}) ${number.slice(0, -4)}-${number.slice(-4)}`;
    }

    if (digits.length > 2) {
        return `(${areaCode}) ${number}`;
    }

    return digits ? `(${digits}` : "";
}

function saveName(name) {
    try {
        sessionStorage.setItem(STORAGE_KEY, name);
    } catch {
        return;
    }
}

function retrieveName() {
    try {
        const name = sessionStorage.getItem(STORAGE_KEY) ?? "";
        sessionStorage.removeItem(STORAGE_KEY);
        return name;
    } catch {
        return "";
    }
}

function readContact(form) {
    const contact = {};

    for (const [field, apiField] of Object.entries(API_FIELDS)) {
        contact[apiField] = form.elements[field].value.trim();
    }

    contact.consentimento = form.elements["consent"].checked;
    return contact;
}

// Returns null when the contact was saved, or the error text when it was not.
async function sendContact(contact) {
    if (!API_URL) {
        return GENERIC_ERROR;
    }

    try {
        const response = await fetch(`${API_URL}/api/contatos`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify(contact),
        });

        if (response.status === 201) {
            return null;
        }

        return response.status === 400 ? VALIDATION_ERROR : GENERIC_ERROR;
    } catch {
        return GENERIC_ERROR;
    }
}

function setUpForm(form) {
    const { message, phone, firstName } = form.elements;
    const counter = document.getElementById("counter");
    const submitButton = form.querySelector('button[type="submit"]');
    const buttonText = submitButton.textContent;
    const submitError = document.getElementById("submit-error");

    const updateCounter = () => {
        counter.textContent = `${message.value.length} / ${message.maxLength}`;
    };

    message.addEventListener("input", updateCounter);
    updateCounter();

    phone.addEventListener("input", () => {
        phone.value = formatPhone(phone.value);
    });

    form.addEventListener("submit", async (event) => {
        event.preventDefault();

        submitError.hidden = true;
        submitButton.disabled = true;
        submitButton.textContent = "Sending…";

        const error = await sendContact(readContact(form));

        if (error) {
            submitError.textContent = error;
            submitError.hidden = false;
            submitButton.disabled = false;
            submitButton.textContent = buttonText;
            return;
        }

        saveName(firstName.value.trim());
        window.location.href = form.action;
    });
}

function setUpThankYouPage(nameSlot) {
    const name = retrieveName();

    if (name) {
        nameSlot.textContent = `, ${name}`;
    }
}

const contactForm = document.getElementById("contact-form");
const successName = document.getElementById("success-name");

if (contactForm) {
    setUpForm(contactForm);
}

if (successName) {
    setUpThankYouPage(successName);
}
