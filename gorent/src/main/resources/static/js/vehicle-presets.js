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
    'Engine': { placeholder: 'e.g. 2.0L 4-cylinder' },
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
    'Engine': { placeholder: 'e.g. 2.0L 4-cylinder' },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  var BIKE = {
    'Seats': { options: ['1', '2'], numeric: true, start: '2' },
    'Transmission': { options: ['Manual', 'Automatic', 'Semi-automatic'], start: 'Manual' },
    'Fuel type': { options: ['Petrol', 'Electric'] },
    'Color': { options: COLORS },
    'Drive': { options: ['Chain', 'Belt', 'Shaft'] },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { placeholder: 'e.g. 150 cc single-cylinder' },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  var YESNO = ['Yes', 'No'];
  var BUS = {
    'Seats': { options: ['10', '12', '14', '15', '18', '20', '22', '25', '30', '35', '40', '45', '50', '55', '60'], numeric: true, start: '30' },
    'Transmission': { options: ['Manual', 'Automatic'], start: 'Manual' },
    'Driver': { options: ['Not included', 'Included'] },
    'Fuel type': { options: ['Diesel', 'Petrol', 'Hybrid', 'Electric'] },
    'Color': { options: COLORS },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { placeholder: 'e.g. 2.0L 4-cylinder' },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  var BICYCLE = {
    'Bike type': { options: ['City', 'Mountain', 'Road', 'Folding', 'Electric', 'Kids'], start: 'City' },
    'Frame size': { options: ['XS', 'S', 'M', 'L', 'XL'] },
    'Gears': { options: ['1', '3', '6', '7', '8', '18', '21', '24'], numeric: true },
    'Color': { options: COLORS },
    'Helmet included': { options: YESNO }
  };
  var ESCOOTER = {
    'Max speed': { unit: 'km/h', numeric: true },
    'Range': { unit: 'km', numeric: true },
    'Weight limit': { unit: 'kg', numeric: true },
    'Color': { options: COLORS },
    'Helmet included': { options: YESNO }
  };
  var OTHER = {
    'Vehicle type': {},
    'Seats': { options: ['1', '2', '3', '4', '5', '6', '7', '8', '9'], numeric: true },
    'Transmission': { options: ['Manual', 'Automatic', 'None (pedal)'] },
    'Fuel type': { options: ['Petrol', 'Diesel', 'Hybrid', 'Electric', 'None (pedal)'] },
    'Color': { options: COLORS },
    'Licence required': { options: YESNO },
    'Mileage': { unit: 'km', numeric: true },
    'Engine': { placeholder: 'e.g. 2.0L 4-cylinder' },
    'Horsepower': { unit: 'hp', numeric: true }
  };
  // The attributes every vehicle of that category must have (shown with a fixed label, cannot be removed).
  function fixed(set, names) { Object.defineProperty(set, 'fixed', { value: names, enumerable: false }); }
  fixed(CAR, ['Seats', 'Transmission']); fixed(TRUCK, ['Seats', 'Transmission']); fixed(BIKE, ['Seats', 'Transmission']);
  fixed(BUS, ['Seats', 'Transmission']); fixed(BICYCLE, ['Bike type']); fixed(ESCOOTER, ['Max speed']); fixed(OTHER, ['Vehicle type']);
  window.GR_PRESETS = {
    fixed: function (set) { return set.fixed || []; },
    forCategory: function (name) {
      var n = String(name || '').trim().toLowerCase();
      if (n.indexOf('scooter') >= 0) return ESCOOTER;
      if (n.indexOf('bicycle') >= 0 || n === 'bike' || n.indexOf('cycl') >= 0) return BICYCLE;
      if (n.indexOf('motor') >= 0) return BIKE;
      if (n.indexOf('bus') >= 0) return BUS;
      if (n.indexOf('truck') >= 0 || n.indexOf('van') >= 0) return TRUCK;
      if (n === 'other') return OTHER;
      return CAR;
    }
  };
})();
