/**
 * Data-access layer — Spring Data JPA repositories, one per persisted entity.
 *
 * <p>Each interface extends {@code JpaRepository}, so CRUD comes for free and
 * Spring generates the implementation at runtime from the method names; there is
 * no hand-written persistence code here.</p>
 *
 * <p><b>Expanding:</b> add a repository interface when you add a persisted
 * entity. Prefer derived query methods ({@code findByOwnerId}); for anything a
 * method name can't express (e.g. filtering on advanced attributes for search),
 * add a {@code @Query} or a JPA {@code Specification}. Repositories are called
 * only from the {@link com.gorent.gorent.service} layer, never from controllers.</p>
 */
package com.gorent.gorent.repository;
