/* Region picker: choosing a region shows only the cities of that region in the city list.
   Markup: <select data-region-for="cityId"> ... and city <option data-region-id="..">.
   Without this script the city list simply shows every city, so forms keep working. */
(() => {
  'use strict';
  const syncers = [];
  document.querySelectorAll('select[data-region-for]').forEach((region) => {
    const city = document.getElementById(region.dataset.regionFor);
    if (!city) return;
    const hasBlank = !!city.querySelector('option[value=""]');

    function apply(userChanged) {
      const r = region.value;
      Array.from(city.options).forEach((o) => {
        if (!o.value) { o.hidden = false; o.disabled = false; return; }
        const ok = !r || o.dataset.regionId === r;
        o.hidden = !ok; o.disabled = !ok;
      });
      if (!userChanged) return;
      const cur = city.selectedOptions[0];
      if (cur && cur.value && cur.disabled) {
        if (hasBlank) city.value = '';
        else { const first = Array.from(city.options).find((o) => !o.disabled); if (first) city.value = first.value; }
        city.dispatchEvent(new Event('change', { bubbles: true }));
      }
    }

    region.addEventListener('change', () => apply(true));
    city.addEventListener('change', () => {
      const o = city.selectedOptions[0];
      if (o && o.value && o.dataset.regionId && !region.value) { region.value = o.dataset.regionId; apply(false); }
    });
    function sync() {
      const o = city.selectedOptions[0];
      if (o && o.value && o.dataset.regionId && !region.value) region.value = o.dataset.regionId;
      apply(false);
    }
    syncers.push(sync);
    sync();
  });
  window.GoRentRegionSync = () => syncers.forEach((f) => f());
})();
