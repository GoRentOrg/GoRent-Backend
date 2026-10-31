/**
 * Application configuration — Spring {@code @Configuration} classes and beans
 * that wire the application together.
 *
 * <p>This package is intentionally empty in the current skeleton. It is the home
 * for cross-cutting setup that isn't tied to a single feature.</p>
 *
 * <p><b>Expanding — what belongs here:</b></p>
 * <ul>
 *   <li><b>Security</b> — a {@code SecurityConfig} defining the Spring Security
 *       filter chain, an Argon2id {@code PasswordEncoder} bean (SRS §2.5.4),
 *       session handling and the two-factor/OTP flow.</li>
 *   <li><b>Web</b> — CORS, JSON serialization, and any interceptors.</li>
 *   <li><b>Beans</b> — shared infrastructure beans (clock, mail sender, etc.).</li>
 * </ul>
 *
 * <p>Keep configuration declarative; business rules stay in
 * {@link com.gorent.gorent.service.impl}.</p>
 */
package com.gorent.gorent.config;
