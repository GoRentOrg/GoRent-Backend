// Demo page script: calls the server's REST API from the browser with fetch().
// This is what ties the page layer (HTML) to the REST layer (JSON endpoints).

async function checkStatus() {
    const res = await fetch('/api/status');
    const data = await res.json();
    document.getElementById('statusOut').textContent = JSON.stringify(data, null, 2);
}

async function addMessage() {
    const input = document.getElementById('msgText');
    const text = input.value.trim();
    if (!text) return;
    await fetch('/api/messages', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ text })
    });
    input.value = '';
    listMessages();
}

async function listMessages() {
    const res = await fetch('/api/messages');
    const messages = await res.json();
    const list = document.getElementById('msgList');
    list.innerHTML = '';
    for (const m of messages) {
        const li = document.createElement('li');
        li.textContent = `#${m.id}: ${m.text} `;
        const del = document.createElement('button');
        del.textContent = 'Delete';
        del.addEventListener('click', async () => {
            await fetch(`/api/messages/${m.id}`, { method: 'DELETE' });
            listMessages();
        });
        li.appendChild(del);
        list.appendChild(li);
    }
}

document.getElementById('statusBtn').addEventListener('click', checkStatus);
document.getElementById('addBtn').addEventListener('click', addMessage);
document.getElementById('listBtn').addEventListener('click', listMessages);
