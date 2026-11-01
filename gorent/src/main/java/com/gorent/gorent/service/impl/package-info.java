/**
 * Service implementations — the concrete {@code @Service} beans behind the
 * contracts in {@link com.gorent.gorent.service}.
 *
 * <p>This package is intentionally empty in the current skeleton. Each interface
 * in {@link com.gorent.gorent.service} gets exactly one implementation here, named after
 * it (e.g. {@code AuthServiceImpl implements AuthService}), holding the real
 * business logic and orchestrating {@link com.gorent.gorent.repository} calls.</p>
 *
 * <p><b>Expanding:</b> implement one service at a time. Annotate the class with
 * {@code @Service}, inject the repositories it needs via the constructor, and put
 * transactional boundaries ({@code @Transactional}) on the methods that mutate
 * data. Keep HTTP concerns out — those live in {@link com.gorent.gorent.controller}.</p>
 */
package com.gorent.gorent.service.impl;
