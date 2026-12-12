/* The street is no longer asked from the user. When a city is chosen, quietly pick one of its streets
   (the street is only stored for the database). Markup: <select data-auto-street data-city-select="cityId">. */
(() => {
  'use strict';
  document.querySelectorAll('select[data-auto-street]').forEach((street) => {
    const city = document.getElementById(street.dataset.citySelect);
    if (!city) return;
    function pick() {
      if (!city.value) return;
      const cur = street.selectedOptions[0];
      if (cur && cur.value && !cur.disabled && !cur.hidden) return;
      const first = Array.from(street.options).find((o) => o.value && !o.disabled && !o.hidden);
      if (first) { street.value = first.value; street.dispatchEvent(new Event('change', { bubbles: true })); }
    }
    city.addEventListener('change', () => setTimeout(pick, 0));
    setTimeout(pick, 0);
    setTimeout(pick, 300);
  });
})();
