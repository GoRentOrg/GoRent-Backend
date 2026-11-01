/**
 * Domain model — the entities and enums that describe GoRent's data.
 *
 * <p>These classes are the "nouns" of the system ({@link com.gorent.gorent.model.User},
 * {@link com.gorent.gorent.model.Vehicle}, {@link com.gorent.gorent.model.RentRequest}, …) plus
 * the enums that capture their states. They currently hold fields only; JPA
 * mapping and accessors are added when persistence is implemented.</p>
 *
 * <p><b>Expanding:</b> add a new entity or enum here when the domain grows. Keep
 * these classes free of business logic — behaviour belongs in the
 * {@link com.gorent.gorent.service} layer — and never expose them directly over HTTP;
 * map to a {@link com.gorent.gorent.dto} first.</p>
 */
package com.gorent.gorent.model;
