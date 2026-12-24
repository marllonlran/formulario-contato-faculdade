const CONTACTS_URL = "/api/admin/contacts";

const DEPARTMENTS = {
    "admissions": "Admissions and enrollment",
    "tuition": "Tuition and scholarships",
    "registrar": "Registrar's office",
    "internships-careers": "Internships and careers",
    "it-support": "IT support",
    "other": "Other",
};

const ROLES = {
    "prospective-student": "Prospective student",
    "current-student": "Current student",
    "parent-guardian": "Parent or guardian",
    "alumnus": "Alumnus",
};

const dateFormat = new Intl.DateTimeFormat("en-US", { dateStyle: "medium", timeStyle: "short" });

const list = document.getElementById("list");
const template = document.getElementById("message-template");
const summary = document.getElementById("summary");
const empty = document.getElementById("empty");
const filter = document.getElementById("unread-only");
const loadMoreButton = document.getElementById("load-more");

let page = 0;
let unread = 0;
let currentLoad = 0;

// Returns the response, or null when the action failed (the error is already shown on the page).
async function callApi(url, method, body) {
    showError("");

    try {
        const response = await sendRequest(url, method, body);

        if (response.status === 401) {
            window.location.replace("/admin/login");
            return null;
        }

        if (response.ok) {
            return response;
        }
    } catch {
        // No connection: falls through to the message below
    }

    showError("Couldn't complete the action. Refresh the page and try again.");
    return null;
}

function updateSummary(total) {
    unread = total;
    summary.textContent = total === 0 ? "All read" : `${total} unread`;
}

function updateEmpty() {
    empty.hidden = list.children.length > 0 || !loadMoreButton.hidden;
}

function buildReplyLink(contact) {
    const subject = encodeURIComponent(`Re: ${contact.subject}`);
    return `mailto:${encodeURIComponent(contact.email)}?subject=${subject}`;
}

// The data comes from visitors: always use textContent, never innerHTML.
function createMessage(contact) {
    const item = template.content.cloneNode(true).querySelector(".message");
    const fill = (selector, text) => {
        item.querySelector(selector).textContent = text;
    };

    fill(".name", `${contact.firstName} ${contact.lastName}`);
    fill("time", dateFormat.format(new Date(contact.createdAt)));
    fill(".subject", contact.subject);
    fill(".department", DEPARTMENTS[contact.department] ?? contact.department);
    fill(".body-text", contact.message);
    fill(".email", contact.email);
    fill(".phone", contact.phone ?? "Not provided");
    fill(".role", ROLES[contact.role] ?? contact.role);
    item.querySelector(".reply").href = buildReplyLink(contact);

    const readButton = item.querySelector(".toggle-read");

    const showState = () => {
        item.classList.toggle("unread", !contact.read);
        readButton.textContent = contact.read ? "Mark as unread" : "Mark as read";
    };

    showState();

    readButton.addEventListener("click", async () => {
        readButton.disabled = true;
        const read = !contact.read;

        if (await callApi(`${CONTACTS_URL}/${contact.id}`, "PATCH", { read })) {
            contact.read = read;
            showState();
            updateSummary(unread + (read ? -1 : 1));
        }

        readButton.disabled = false;
    });

    item.querySelector(".delete").addEventListener("click", async () => {
        if (!window.confirm(`Delete the message from ${contact.firstName}? This can't be undone.`)) {
            return;
        }

        if (await callApi(`${CONTACTS_URL}/${contact.id}`, "DELETE")) {
            load();
        }
    });

    return item;
}

async function load(nextPage = 0) {
    const thisLoad = ++currentLoad;
    const params = new URLSearchParams({ unreadOnly: filter.checked, page: nextPage });
    const response = await callApi(`${CONTACTS_URL}?${params}`);

    if (!response) {
        return;
    }

    const data = await response.json();

    // Ignores outdated responses, such as when the filter is clicked twice in a row
    if (thisLoad !== currentLoad) {
        return;
    }

    page = nextPage;

    if (page === 0) {
        list.replaceChildren();
    }

    list.append(...data.contacts.map(createMessage));
    loadMoreButton.hidden = !data.hasMore;
    updateSummary(data.unread);
    updateEmpty();
}

filter.addEventListener("change", () => load());
document.getElementById("refresh").addEventListener("click", () => load());
loadMoreButton.addEventListener("click", () => load(page + 1));

document.getElementById("log-out").addEventListener("click", async () => {
    if (await callApi("/admin/logout", "POST")) {
        window.location.replace("/admin/login");
    }
});

load();
