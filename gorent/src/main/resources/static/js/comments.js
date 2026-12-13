(() => {
  'use strict';
  const sec = document.getElementById('comments');
  if (!sec) return;
  const vehicleId = Number(sec.dataset.vehicleId);
  async function post(url, body) {
    const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json();
    const res = await fetch(url, {
      method: 'POST', credentials: 'same-origin',
      headers: { 'Content-Type': 'application/json', Accept: 'application/json', [c.headerName]: c.token },
      body: JSON.stringify(body)
    });
    if (!res.ok) {
      let d = null; try { d = await res.json(); } catch (x) { /* empty */ }
      throw new Error((d && (d.error || d.detail || d.message)) || 'Something went wrong');
    }
  }
  const form = document.getElementById('comment-form');
  if (form) form.addEventListener('submit', async (e) => {
    e.preventDefault();
    const err = document.getElementById('comment-error'); err.hidden = true;
    const btn = form.querySelector('button[type=submit]'); btn.disabled = true;
    try {
      await post('/api/comment/add', { vehicleId, text: document.getElementById('comment-text').value });
      window.location.hash = 'comments'; window.location.reload();
    } catch (ex) { err.textContent = ex.message; err.hidden = false; btn.disabled = false; }
  });
  sec.addEventListener('click', async (e) => {
    const rb = e.target.closest('.comment-reply-btn');
    if (rb) {
      const item = rb.closest('.comment-item');
      const open = item.querySelector(':scope > .reply-form');
      if (open) { open.remove(); return; }
      const f = document.createElement('form');
      f.className = 'reply-form';
      f.innerHTML = '<textarea maxlength="500" rows="2" placeholder="Write a reply…"></textarea><p class="field-error" role="alert" hidden></p><button type="submit" class="primary-button">Post reply</button>';
      f.addEventListener('submit', async (ev) => {
        ev.preventDefault();
        const err = f.querySelector('.field-error'); err.hidden = true;
        const btn = f.querySelector('button'); btn.disabled = true;
        try { await post('/api/comment/add', { vehicleId, parentId: Number(rb.dataset.parentId), text: f.querySelector('textarea').value }); window.location.hash = 'comments'; window.location.reload(); }
        catch (ex) { err.textContent = ex.message; err.hidden = false; btn.disabled = false; }
      });
      rb.after(f); f.querySelector('textarea').focus();
      return;
    }
    const b = e.target.closest('.comment-delete'); if (!b) return;
    if (!window.confirm(window.GoRentTr ? window.GoRentTr('Delete this comment?') : 'Delete this comment?')) return;
    b.disabled = true;
    try { await post('/api/comment/delete', { id: Number(b.dataset.commentId) }); window.location.hash = 'comments'; window.location.reload(); }
    catch (ex) { window.alert(ex.message); b.disabled = false; }
  });
})();
