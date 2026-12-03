const startForm = document.getElementById("start-form");
const verifyForm = document.getElementById("verify-form");
const finishForm = document.getElementById("finish-form");
const resendButton = document.getElementById("resend");
const progress = document.getElementById("progress");
const message = document.getElementById("message");

const csrfToken = document.querySelector('meta[name="_csrf"]')?.content;
const csrfHeader = document.querySelector('meta[name="_csrf_header"]')?.content;

// At least 8 characters: lowercase, uppercase, digit, and a symbol
const PASSWORD_RULE = /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[^\p{L}\p{N}\s]).{8,}$/u;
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

async function post(url, data) {
    const headers = { "Accept": "application/json" };
    if (csrfToken && csrfHeader) headers[csrfHeader] = csrfToken;
    if (data) headers["Content-Type"] = "application/json";

    const response = await fetch(url, {
        method: "POST",
        headers,
        body: data ? JSON.stringify(data) : undefined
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

function showStep(form, number) {
    [startForm, verifyForm, finishForm].forEach(f => f.hidden = f !== form);
    progress.textContent = `Step ${number} of 3`;
    form.querySelector("input, button").focus();
}

startForm.addEventListener("submit", event => {
    event.preventDefault();
    const username = startForm.elements.username.value.trim();
    const email = startForm.elements.email.value.trim();

    if (username.length < 3 || username.length > 30) {
        setMessage("Username must be 3 to 30 characters.");
        return;
    }

    submitStep(startForm, { username, email }, () => showStep(verifyForm, 2));
});

verifyForm.addEventListener("submit", event => {
    event.preventDefault();
    const otp = verifyForm.elements.otp.value.trim();

    if (otp.length !== OTP_LENGTH) {
        setMessage(`The code must be ${OTP_LENGTH} characters.`);
        return;
    }

    submitStep(verifyForm, { otp }, () => showStep(finishForm, 3));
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

finishForm.addEventListener("submit", event => {
    event.preventDefault();
    const password = finishForm.elements.password.value;

    if (!PASSWORD_RULE.test(password)) {
        setMessage("Password does not meet the requirements.");
        return;
    }

    submitStep(finishForm, { password },
        () => window.location.assign(finishForm.dataset.successUrl));
});
