(() => {
  'use strict';
  const form = document.getElementById('review-form');
  if (!form) return;
  const stars = [...form.querySelectorAll('[data-star]')];
  const submit = document.getElementById('review-submit');
  const err = document.getElementById('review-error');
  let rating = 0;
  const paint = (n) => stars.forEach((b) => b.classList.toggle('on', Number(b.dataset.star) <= n));
  stars.forEach((b) => {
    b.addEventListener('click', () => { rating = Number(b.dataset.star); paint(rating); submit.disabled = false; });
    b.addEventListener('mouseenter', () => paint(Number(b.dataset.star)));
    b.addEventListener('mouseleave', () => paint(rating));
  });
  form.addEventListener('submit', async (e) => {
    e.preventDefault();
    if (!rating) return;
    submit.disabled = true; err.hidden = true;
    try {
      const c = await (await fetch('/api/csrf', { credentials: 'same-origin' })).json();
      const res = await fetch('/api/review', {
        method: 'POST', credentials: 'same-origin',
        headers: { 'Content-Type': 'application/json', Accept: 'application/json', [c.headerName]: c.token },
        body: JSON.stringify({ requestId: Number(form.dataset.id), rating, comment: document.getElementById('review-comment').value })
      });
      if (!res.ok) {
        let d = null; try { d = await res.json(); } catch (x) { /* empty */ }
        throw new Error((d && (d.error || d.detail || d.message)) || 'Could not save your rating');
      }
      window.location.reload();
    } catch (ex) { err.textContent = ex.message; err.hidden = false; submit.disabled = false; }
  });
})();
