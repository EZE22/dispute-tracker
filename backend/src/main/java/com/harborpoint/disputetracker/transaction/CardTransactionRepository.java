package com.harborpoint.disputetracker.transaction;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repository pattern: the one place the app asks for card transactions.
 *
 * <p>We write no implementation. Spring Data creates it at startup and gives us findById, findAll,
 * count and more, each turned into SQL by Hibernate. Callers never see SQL or tables, so the
 * storage could change without changing them.
 *
 * <p>The two type arguments are the entity class and the type of its id.
 */
public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {}
