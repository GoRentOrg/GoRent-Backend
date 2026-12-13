// Ready-made attribute choices, depending on the vehicle's category (Car / Truck / Motorbike).
// Used by the Add vehicle page and the Edit vehicle dialog, so a motorbike never offers 9 seats or doors.
(function () {
  'use strict';
  var COLORS = ['White', 'Black', 'Silver', 'Gray', 'Red', 'Blue', 'Green', 'Brown', 'Gold', 'Beige', 'Orange', 'Yellow'];
  var CAR = {
    'Seats': { options: ['2', '3', '4', '5', '6', '7', '8', '9'], numeric: true, start: '5' },
    'Transmission': { options: ['Automatic', 'Manual'], start: 'Automatic' },
    'Fuel type': { options: ['Petrol', 'Diesel', 'Hybrid', 'Electric'] },
    'Color': { options: COLORS },
    'Doors': { options: ['2', '3', '4', '5'], numeric: true },
    'Drive': { options: ['FWD', 'RWD', 'AWD', '4WD'] },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { unit: 'L', numeric: true },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  var TRUCK = {
    'Seats': { options: ['2', '3', '4', '5', '6'], numeric: true, start: '2' },
    'Transmission': { options: ['Manual', 'Automatic'], start: 'Manual' },
    'Fuel type': { options: ['Diesel', 'Petrol', 'Hybrid', 'Electric'] },
    'Color': { options: COLORS },
    'Doors': { options: ['2', '3', '4'], numeric: true },
    'Drive': { options: ['4x2', '4x4', '6x4', '6x6'] },
    'Payload': { unit: 'kg', numeric: true },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { unit: 'L', numeric: true },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  var BIKE = {
    'Seats': { options: ['1', '2'], numeric: true, start: '2' },
    'Transmission': { options: ['Manual', 'Automatic', 'Semi-automatic'], start: 'Manual' },
    'Fuel type': { options: ['Petrol', 'Electric'] },
    'Color': { options: COLORS },
    'Drive': { options: ['Chain', 'Belt', 'Shaft'] },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { unit: 'cc', numeric: true },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  window.GR_PRESETS = {
    forCategory: function (name) {
      var n = String(name || '').trim().toLowerCase();
      if (n.indexOf('motor') >= 0 || n.indexOf('bike') >= 0 || n.indexOf('scooter') >= 0) return BIKE;
      if (n.indexOf('truck') >= 0 || n.indexOf('van') >= 0) return TRUCK;
      return CAR;
    }
  };
})();
