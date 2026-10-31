/**
 * Data Transfer Objects — the request and response shapes exchanged over HTTP.
 *
 * <p>This package is intentionally empty in the current skeleton. DTOs decouple
 * the API from the {@link com.gorent.model} entities: they expose only the fields
 * a given endpoint needs, carry validation constraints on input, and keep
 * sensitive or internal fields (password hashes, archive payloads) from ever
 * being serialized to clients.</p>
 *
 * <p><b>Expanding:</b> add a small record/class per request and response, named
 * for its use (e.g. {@code RegisterRequest}, {@code VehicleResponse},
 * {@code RentRequestView}). Put Bean Validation annotations
 * ({@code @NotBlank}, {@code @Email}, …) on request DTOs. Map between DTOs and
 * entities in the controller or a dedicated mapper — not inside entities.</p>
 */
package com.gorent.dto;
