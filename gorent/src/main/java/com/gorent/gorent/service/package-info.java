/**
 * Service layer — the backend's business contracts, one interface per functional
 * area of the system (auth, account, vehicle, search, rent, return, dashboard).
 *
 * <p>These interfaces define <em>what</em> the backend does, independent of how
 * it is delivered or stored. Controllers depend on these interfaces, not on
 * concrete classes, which keeps the HTTP layer decoupled and the logic testable.</p>
 *
 * <p><b>Expanding:</b> add a new interface here for a new area of behaviour, then
 * provide its implementation in {@link com.gorent.gorent.service.impl}. Keep method
 * signatures in terms of ids and domain types; translate to/from
 * {@link com.gorent.gorent.dto} objects in the controller, not here.</p>
 */
package com.gorent.gorent.service;
