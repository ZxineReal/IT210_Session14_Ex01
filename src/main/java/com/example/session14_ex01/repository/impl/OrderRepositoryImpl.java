package com.example.session14_ex01.repository.impl;

import com.example.session14_ex01.model.Order;
import com.example.session14_ex01.model.Wallet;
import com.example.session14_ex01.repository.IOrderRepository;
import lombok.RequiredArgsConstructor;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.stereotype.Repository;

@Repository
@RequiredArgsConstructor
public class OrderRepositoryImpl implements IOrderRepository {
    private final SessionFactory sessionFactory;

    @Override
    public void ProcessPayment(Long orderId, Long walletId, double amount) {
        Session session = null;
        Transaction transaction = null;

        try {
            session = sessionFactory.openSession();
            transaction = session.beginTransaction();

            Order order = session.get(Order.class, orderId);
            if (order == null) {
                throw new RuntimeException("Không tìm thấy đơn hàng với ID: " + orderId);
            }

            Wallet wallet = session.get(Wallet.class, walletId);
            if (wallet == null) {
                throw new RuntimeException("Không tìm thấy ví với ID: " + walletId);
            }

            if (wallet.getBalance() < amount) {
                throw new RuntimeException("Số dư không đủ. Số dư hiện tại: " + wallet.getBalance() +
                        ", Cần thanh toán: " + amount);
            }

            order.setStatus("PAID");
            session.persist(order);

            double newBalance = wallet.getBalance() - amount;
            wallet.setBalance(newBalance);
            session.merge(wallet);

            transaction.commit();

            System.out.println("Thanh toán thành công! Đã trừ: " + amount +
                    ", Số dư mới của ví: " + newBalance);

        } catch (Exception e) {
            System.out.println("Lỗi khi xử lý thanh toán: " + e.getMessage());

            if (transaction != null) {
                transaction.rollback();
                System.out.println("Đã rollback giao dịch. Không có thay đổi nào được lưu.");
            }

            throw new RuntimeException("Thanh toán thất bại: " + e.getMessage(), e);

        } finally {
            if (session != null && session.isOpen()) {
                session.close();
            }
        }
    }
}