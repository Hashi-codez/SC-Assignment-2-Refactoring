package com.uet.legacy.repository;

/** Abstraction for saving a completed order (file today, database tomorrow). */
public interface OrderRepository {
    void save(String email, double payableAmount, String status);
}
