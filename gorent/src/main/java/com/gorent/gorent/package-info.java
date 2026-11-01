/**
 * Root package of the GoRent backend.
 *
 * <p>GoRent is a peer-to-peer vehicle rental service. This backend is organised
 * in conventional Spring Boot layers, each in its own sub-package, so new
 * functionality has an obvious home:</p>
 *
 * <pre>
 *   com.gorent.gorent
 *   ├── config        Spring / security / web configuration
 *   ├── controller    REST controllers (the HTTP surface)
 *   ├── dto           request & response objects exchanged over HTTP
 *   ├── exception     custom exceptions + global error handling
 *   ├── model         domain entities & enums (the data design)
 *   ├── repository    Spring Data JPA data-access interfaces
 *   └── service       service contracts (interfaces) ...
 *       └── impl       ... and their implementations
 * </pre>
 *
 * <p>Request flow, once wired up:
 * {@code controller → service (interface) → service.impl → repository → model}.
 * DTOs cross the controller boundary; entities stay behind the service layer.</p>
 *
 * <p><b>Status:</b> skeleton. Only {@code model}, {@code repository} and the
 * {@code service} interfaces are populated so far; the other packages hold
 * {@code package-info} signposts describing what belongs in them. See
 * {@code docs/LAYOUT.md} for how to expand the project.</p>
 */
package com.gorent.gorent;
