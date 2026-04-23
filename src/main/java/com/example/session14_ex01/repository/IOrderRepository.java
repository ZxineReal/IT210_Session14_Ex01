package com.example.session14_ex01.repository;

public interface IOrderRepository {
    void ProcessPayment(Long orderId, Long walletId, double amount);
}
