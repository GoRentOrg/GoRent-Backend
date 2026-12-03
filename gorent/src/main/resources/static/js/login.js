const loginForm = document.getElementById("login-form");
const verifyForm = document.getElementById("verify-form");
const resendButton = document.getElementById("resend");
const progress = document.getElementById("progress");
const message = document.getElementById("message");
const csrfUrl = document.querySelector("main").dataset.csrfUrl;

const OTP_LENGTH = 6;

function setMessage(text, ok = false) {
    message.textContent = text;
    message.classList.toggle("ok", ok);
}

function errorText(error) {
    // fetch throws TypeError when the server cannot be reached
    return error instanceof TypeError
        ? "Cannot reach the server. Check your connection."
        : error.message;
}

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
    const button = form.querySelector('button[type="submit"]');
    const label = button.textContent;
    button.disabled = true;
    button.textContent = "Please wait...";
    setMessage("");

    try {
        await post(form.dataset.url, data);
        onSuccess();
    } catch (error) {
        setMessage(errorText(error));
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
        verifyForm.elements.otp.focus();
    });
});

verifyForm.addEventListener("submit", event => {
    event.preventDefault();
    const otp = verifyForm.elements.otp.value.trim();

    if (otp.length !== OTP_LENGTH) {
        setMessage(`The code must be ${OTP_LENGTH} characters.`);
        return;
    }

    submitStep(verifyForm, { otp },
        () => window.location.assign(verifyForm.dataset.successUrl));
});

resendButton.addEventListener("click", async () => {
    resendButton.disabled = true;
    setMessage("");

    try {
        await post(verifyForm.dataset.regenerateUrl, null);
        verifyForm.elements.otp.value = "";
        setMessage("A new code was sent to your email.", true);
    } catch (error) {
        setMessage(errorText(error));
    } finally {
        resendButton.disabled = false;
    }
});
