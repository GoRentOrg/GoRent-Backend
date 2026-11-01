/**
 * Data Transfer Objects — the request and response shapes exchanged over HTTP.
 *
 * <p>DTOs decouple the API from the {@link com.gorent.gorent.model} entities: they
 * expose only the fields an endpoint needs, and keep sensitive or internal fields
 * (password hashes, archive payloads) from being serialized to clients. They are
 * implemented as immutable {@code record}s.</p>
 *
 * <p>This package currently holds the <em>request</em> bodies the controllers
 * accept (e.g. {@link com.gorent.gorent.dto.RegisterRequest},
 * {@link com.gorent.gorent.dto.CreateRentRequest}) plus
 * {@link com.gorent.gorent.dto.LoginResponse}.</p>
 *
 * <p><b>Expanding:</b> add response DTOs so controllers stop returning entities
 * directly (e.g. a {@code VehicleResponse} that omits internal fields), and add
 * Bean Validation annotations ({@code @NotBlank}, {@code @Email}, …) to request
 * records once {@code spring-boot-starter-validation} is on the classpath.</p>
 */
package com.gorent.gorent.dto;
