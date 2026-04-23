package org.example.java_web_session14_bai3;

import org.example.java_web_session14_bai3.model.Product;
import org.hibernate.Session;
import org.hibernate.Transaction;

public void buyNow(Long productId, Long userId) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction tx = null;

    try {
        tx = session.beginTransaction();

        Product product = session.get(Product.class, productId);

        if (product == null) {
            throw new RuntimeException("Sản phẩm không tồn tại");
        }

        // Check tồn kho
        if (product.getStock() <= 0) {
            throw new RuntimeException("Hết hàng");
        }

        // Tạo đơn hàng
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setQuantity(1);
        order.setStatus("PAID");

        session.save(order);

        // Trừ kho
        product.setStock(product.getStock() - 1);
        session.update(product);

        tx.commit();

        System.out.println("Mua hàng thành công!");

    } catch (org.hibernate.StaleObjectStateException
             | jakarta.persistence.OptimisticLockException e) {

        if (tx != null) tx.rollback();

        System.out.println("Hệ thống đang bận, vui lòng thử lại sau");

    } catch (Exception e) {

        if (tx != null) tx.rollback();

        System.out.println("Lỗi: " + e.getMessage());

    } finally {
        session.close();
    }
}