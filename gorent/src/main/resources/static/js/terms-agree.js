/* Blocks registration step 1 until the Terms of Service box is ticked. Runs before registration.js sees the submit. */
document.addEventListener('submit', function (event) {
  if (!event.target || event.target.id !== 'step-1-form') return;
  var box = document.getElementById('agree-terms');
  var note = document.getElementById('agree-terms-feedback');
  if (box && !box.checked) {
    event.preventDefault();
    event.stopImmediatePropagation();
    if (note) note.hidden = false;
    box.focus();
  } else if (note) {
    note.hidden = true;
  }
}, true);
document.addEventListener('change', function (event) {
  if (event.target && event.target.id === 'agree-terms') {
    var note = document.getElementById('agree-terms-feedback');
    if (note && event.target.checked) note.hidden = true;
  }
});
