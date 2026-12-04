const app = document.getElementById("app");
const grid = document.getElementById("grid");
const statusEl = document.getElementById("status");
const prevButton = document.getElementById("prev");
const nextButton = document.getElementById("next");
const pageLabel = document.getElementById("page-label");

const popup = document.getElementById("popup");
const popupTitle = document.getElementById("popup-title");
const popupStatus = document.getElementById("popup-status");
const popupBody = document.getElementById("popup-body");

const LIST_URL = app.dataset.listUrl;
const DETAIL_URL = app.dataset.detailUrl; // ends with "/", the id is appended

let page = 0;          // zero-based, as sent to the API (page=1 is the second page)
let listRequest = 0;   // used to ignore responses from outdated requests
let detailRequest = 0;

// ---------- Helpers ----------

function setStatus(element, text, isError = false) {
    element.textContent = text;
    element.classList.toggle("error", isError);
}

async function getJson(url) {
    let response;
    try {
        response = await fetch(url, {
            headers: { "Accept": "application/json" },
            credentials: "same-origin"
        });
    } catch {
        throw new Error("Cannot reach the server. Check your connection.");
    }

    // A redirect usually means Spring Security sent us to the login page
    if (!response.ok || response.redirected) {
        const body = await response.json().catch(() => ({}));
        throw new Error(body.message || `Request failed (${response.status}).`);
    }
    return response.json();
}

// "vehicleType" / "vehicle_type" -> "Vehicle Type"
function prettyKey(key) {
    return key
        .replace(/_/g, " ")
        .replace(/([a-z0-9])([A-Z])/g, "$1 $2")
        .replace(/^./, c => c.toUpperCase());
}

// Builds one label/value pair. Values are set with textContent, never as HTML.
function buildField(key, value) {
    const wrapper = document.createElement("div");
    wrapper.className = "field";

    const dt = document.createElement("dt");
    dt.textContent = prettyKey(key);

    const dd = document.createElement("dd");
    if (value === null || value === undefined || value === "") {
        dd.textContent = "—";
        dd.className = "empty";
    } else if (typeof value === "object") {
        const code = document.createElement("code");
        code.textContent = JSON.stringify(value, null, 2);
        dd.append(code);
    } else {
        dd.textContent = String(value);
    }

    wrapper.append(dt, dd);
    return wrapper;
}

function renderFields(container, object, skipKey) {
    container.replaceChildren();
    for (const [key, value] of Object.entries(object)) {
        if (key !== skipKey) container.append(buildField(key, value));
    }
}

// The list is expected in "contents"; a few common names are accepted as a fallback
function extractItems(data) {
    if (Array.isArray(data)) return data;
    for (const key of ["contents", "content", "items", "data"]) {
        if (Array.isArray(data?.[key])) return data[key];
    }
    return [];
}

// ---------- List ----------

function buildCard(item) {
    const card = document.createElement("button");
    card.type = "button";
    card.className = "card";

    const badge = document.createElement("span");
    badge.className = "card-id";
    badge.textContent = `#${item.id}`;

    const fields = document.createElement("dl");
    fields.className = "fields";
    renderFields(fields, item, "id");

    card.append(badge, fields);
    card.addEventListener("click", () => openDetails(item.id));
    return card;
}

function showSkeletons() {
    grid.replaceChildren(...Array.from({ length: 8 }, () => {
        const skeleton = document.createElement("div");
        skeleton.className = "skeleton";
        return skeleton;
    }));
}

function updatePager(data, itemCount) {
    const totalPages = data?.totalPages ?? data?.pages;
    let hasNext;

    if (Number.isInteger(totalPages)) {
        hasNext = page + 1 < totalPages;
        pageLabel.textContent = `Page ${page + 1} of ${Math.max(totalPages, 1)}`;
    } else {
        // No paging info in the response: assume more pages while a page has items
        hasNext = typeof data?.last === "boolean" ? !data.last : itemCount > 0;
        pageLabel.textContent = `Page ${page + 1}`;
    }

    prevButton.disabled = page === 0;
    nextButton.disabled = !hasNext;
}

async function loadPage() {
    const request = ++listRequest;
    setStatus(statusEl, "");
    showSkeletons();
    prevButton.disabled = true;
    nextButton.disabled = true;

    try {
        const data = await getJson(`${LIST_URL}?page=${page}`);
        if (request !== listRequest) return;

        const items = extractItems(data);
        grid.replaceChildren(...items.map(buildCard));
        if (items.length === 0) setStatus(statusEl, "No vehicles on this page.");
        updatePager(data, items.length);
    } catch (error) {
        if (request !== listRequest) return;
        grid.replaceChildren();
        setStatus(statusEl, error.message, true);
        prevButton.disabled = page === 0; // allow stepping back after an error
    }
}

prevButton.addEventListener("click", () => {
    if (page > 0) {
        page--;
        loadPage();
    }
});

nextButton.addEventListener("click", () => {
    page++;
    loadPage();
});

// ---------- Popup ----------

async function openDetails(id) {
    const request = ++detailRequest;
    popupTitle.textContent = `Vehicle #${id}`;
    popupBody.replaceChildren();
    setStatus(popupStatus, "Loading...");
    if (!popup.open) popup.showModal();

    try {
        const details = await getJson(`${DETAIL_URL}${encodeURIComponent(id)}`);
        if (request !== detailRequest) return;
        setStatus(popupStatus, "");
        renderFields(popupBody, details, null);
    } catch (error) {
        if (request !== detailRequest) return;
        setStatus(popupStatus, error.message, true);
    }
}

document.getElementById("popup-close").addEventListener("click", () => popup.close());

// Clicking the dark area outside the dialog closes it
popup.addEventListener("click", event => {
    if (event.target === popup) popup.close();
});

// A late response must not fill a popup that was closed
popup.addEventListener("close", () => detailRequest++);

loadPage();
