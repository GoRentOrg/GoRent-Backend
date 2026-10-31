/**
 * Web layer — REST controllers that expose the backend over HTTP.
 *
 * <p>Each controller maps a group of endpoints to one {@link com.gorent.gorent.service}
 * interface, mirroring the functional areas of the SRS: authentication, account
 * management, vehicles, discovery, renting, returning and the dashboard.
 * Controllers deal only with HTTP (routes, status codes, request/response
 * bodies); all behaviour lives behind the injected service.</p>
 *
 * <p><b>Current limitations (to revisit):</b></p>
 * <ul>
 *   <li><b>Acting user.</b> Methods take the acting user's id as a path variable
 *       or request parameter for now. Once Spring Security is configured, this
 *       should come from the authenticated principal instead of the request.</li>
 *   <li><b>Responses.</b> Several endpoints return domain entities directly;
 *       these should be mapped to response DTOs in {@link com.gorent.gorent.dto}
 *       so internal fields are never exposed.</li>
 *   <li><b>Wiring.</b> The services are still interfaces without implementations,
 *       so the application will not fully start until {@code @Service} beans exist
 *       in {@link com.gorent.gorent.service.impl}. The controllers compile and
 *       define the HTTP contract in the meantime.</li>
 * </ul>
 */
package com.gorent.gorent.controller;
