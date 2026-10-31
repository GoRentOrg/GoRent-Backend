/**
 * Web layer — REST controllers that expose the backend over HTTP.
 *
 * <p>This package is intentionally empty in the current skeleton. Controllers map
 * incoming requests to {@link com.gorent.service} calls and return
 * {@link com.gorent.dto} responses. They are the only place that deals with HTTP
 * (routes, status codes, request bodies); they contain no business logic.</p>
 *
 * <p><b>Expanding:</b> add one {@code @RestController} per area, mirroring the
 * service interfaces — for example {@code AuthController}, {@code VehicleController},
 * {@code RentController}. The flows these should expose are described in the SRS
 * (registration, login, add/edit/delete vehicle, browse/search, rent, return,
 * dashboard). Inject the service interface, validate request DTOs with
 * {@code @Valid}, and let {@link com.gorent.exception} translate errors to
 * responses.</p>
 */
package com.gorent.controller;
