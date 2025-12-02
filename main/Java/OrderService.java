package com.bookstore.service;

import com.bookstore.model.Order;
import com.bookstore.util.CSVUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class OrderService {

    @Autowired
    private CSVUtil csvUtil;

    @Autowired
    private BookService bookService;

    public List<Order> getAllOrders() {
        return csvUtil.readOrders();
    }

    public Optional<Order> getOrderById(Long id) {
        return csvUtil.readOrders().stream()
                .filter(order -> order.getId().equals(id))
                .findFirst();
    }

    public Order createOrder(Order order) {
        List<Order> orders = csvUtil.readOrders();
        order.setId(csvUtil.getNextOrderId());
        order.setOrderDate(LocalDateTime.now());
        order.setStatus("PENDING");
        
        // Update book stock
        order.getItems().forEach(item -> {
            bookService.updateStock(item.getBookId(), item.getQuantity());
        });
        
        orders.add(order);
        csvUtil.writeOrders(orders);
        return order;
    }

    public Order updateOrderStatus(Long id, String status) {
        List<Order> orders = csvUtil.readOrders();
        for (int i = 0; i < orders.size(); i++) {
            if (orders.get(i).getId().equals(id)) {
                Order order = orders.get(i);
                order.setStatus(status);
                orders.set(i, order);
                csvUtil.writeOrders(orders);
                return order;
            }
        }
        return null;
    }
}