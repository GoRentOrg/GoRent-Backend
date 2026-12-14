(function () {
  'use strict';
  var btn = document.getElementById('share-btn');
  if (!btn) return;
  var label = btn.querySelector('span');
  var timer;

  function tr(t) { return window.GoRentTr ? window.GoRentTr(t) : t; }

  function flash(text) {
    label.textContent = tr(text);
    clearTimeout(timer);
    timer = setTimeout(function () { label.textContent = tr('Share'); }, 2000);
  }

  function legacyCopy(url) {
    var ta = document.createElement('textarea');
    ta.value = url;
    ta.setAttribute('readonly', '');
    ta.style.position = 'fixed';
    ta.style.opacity = '0';
    document.body.appendChild(ta);
    ta.select();
    var ok = false;
    try { ok = document.execCommand('copy'); } catch (e) { ok = false; }
    document.body.removeChild(ta);
    return ok;
  }

  btn.addEventListener('click', function () {
    var url = location.origin + location.pathname;
    var title = btn.getAttribute('data-title') || document.title;
    if (navigator.share) {
      navigator.share({ title: title, text: title + ' on GoRent', url: url }).catch(function () {});
      return;
    }
    if (navigator.clipboard && navigator.clipboard.writeText) {
      navigator.clipboard.writeText(url).then(function () { flash('Link copied'); },
        function () { flash(legacyCopy(url) ? 'Link copied' : 'Copy failed'); });
    } else {
      flash(legacyCopy(url) ? 'Link copied' : 'Copy failed');
    }
  });
})();
