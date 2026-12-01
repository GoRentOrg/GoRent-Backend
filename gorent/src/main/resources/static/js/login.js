const loginForm = document.getElementById("login-form");
const verifyForm = document.getElementById("verify-form");
const progress = document.getElementById("progress");
const message = document.getElementById("message");
const csrfUrl = document.querySelector("main").dataset.csrfUrl;

// Fetched before every POST: Spring Security can issue a new token after login
async function getCsrf() {
    const response = await fetch(csrfUrl, {
        headers: { "Accept": "application/json" },
        credentials: "same-origin"
    });
    if (!response.ok) throw new Error("Could not get a security token. Please reload the page.");
    const body = await response.json();
    return { header: body.headerName || "X-CSRF-TOKEN", token: body.token };
}

async function post(url, data) {
    const csrf = await getCsrf();
    const headers = { "Accept": "application/json", [csrf.header]: csrf.token };
    if (data) headers["Content-Type"] = "application/json";

    const response = await fetch(url, {
        method: "POST",
        headers,
        body: data ? JSON.stringify(data) : undefined,
        credentials: "same-origin"
    });

    // A redirect here usually means Spring Security sent us to the login page
    if (!response.ok || response.redirected) {
        const error = await response.json().catch(() => ({}));
        throw new Error(error.message || "Request failed. Please try again.");
    }
}

// Disables the button while waiting, and only continues on success
async function submitStep(form, data, onSuccess) {
    const button = form.querySelector("button");
    const label = button.textContent;
    button.disabled = true;
    button.textContent = "Please wait...";
    message.textContent = "";

    try {
        await post(form.dataset.url, data);
        onSuccess();
    } catch (error) {
        // fetch throws TypeError when the server cannot be reached
        message.textContent = error instanceof TypeError
            ? "Cannot reach the server. Check your connection."
            : error.message;
    } finally {
        button.disabled = false;
        button.textContent = label;
    }
}

loginForm.addEventListener("submit", event => {
    event.preventDefault();
    const username = loginForm.elements.username.value.trim();
    const password = loginForm.elements.password.value;

    submitStep(loginForm, { username, password }, () => {
        loginForm.hidden = true;
        verifyForm.hidden = false;
        progress.textContent = "Step 2 of 2";
        verifyForm.querySelector("button").focus();
    });
});

verifyForm.addEventListener("submit", event => {
    event.preventDefault();
    submitStep(verifyForm, null,
        () => window.location.assign(verifyForm.dataset.successUrl));
});
