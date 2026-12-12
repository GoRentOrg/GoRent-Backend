/* Region -> City -> Street picker for a vehicle's location.
   <div data-location-picker> with selects marked data-loc="region" | "city" | "street".
   City options carry data-region-id, street options carry data-city-id. */
(() => {
  'use strict';
  document.querySelectorAll('[data-location-picker]').forEach((box) => {
    const region = box.querySelector('[data-loc="region"]');
    const city = box.querySelector('[data-loc="city"]');
    const street = box.querySelector('[data-loc="street"]');
    if (!region || !city || !street) return;

    const blank = (sel) => Array.from(sel.options).find((o) => !o.value);
    function show(opt, ok) { opt.hidden = !ok; opt.disabled = !ok; }

    function filterCities() {
      Array.from(city.options).forEach((o) => { if (o.value) show(o, !region.value || o.dataset.regionId === region.value); });
      const cur = city.selectedOptions[0];
      if (cur && cur.value && cur.disabled) city.value = '';
    }
    function filterStreets() {
      Array.from(street.options).forEach((o) => { if (o.value) show(o, !!city.value && o.dataset.cityId === city.value); });
      const cur = street.selectedOptions[0];
      if (cur && cur.value && cur.disabled) street.value = '';
      street.disabled = !city.value;
      const b = blank(street); if (b) b.textContent = city.value ? 'Select a street' : 'Select a city first';
    }

    region.addEventListener('change', () => { filterCities(); filterStreets(); autoStreet(); });
    city.addEventListener('change', () => {
      const o = city.selectedOptions[0];
      if (o && o.value && o.dataset.regionId && region.value !== o.dataset.regionId) region.value = o.dataset.regionId;
      filterCities(); filterStreets(); autoStreet();
    });

    function init() {
      const s = street.selectedOptions[0];
      if (s && s.value && s.dataset.cityId) city.value = s.dataset.cityId;
      const c = city.selectedOptions[0];
      if (c && c.value && c.dataset.regionId) region.value = c.dataset.regionId;
      filterCities(); filterStreets(); autoStreet();
    }
    // the street is not asked from the user: quietly use one of the chosen city's streets
    function autoStreet() {
      if (!city.value) return;
      const cur = street.selectedOptions[0];
      if (cur && cur.value && !cur.disabled) return;
      const first = Array.from(street.options).find((o) => o.value && !o.disabled && !o.hidden);
      if (first) street.value = first.value;
    }
    box.addEventListener('location-reset', init);
    init();
  });
})();
