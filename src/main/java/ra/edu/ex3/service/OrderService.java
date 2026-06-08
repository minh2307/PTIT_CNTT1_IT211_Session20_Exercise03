package ra.edu.ex3.service;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import ra.edu.ex3.dto.OrderSummaryDTO;
import ra.edu.ex3.entity.OrderStatus;
import ra.edu.ex3.repository.AppUserRepository;
import ra.edu.ex3.repository.PurchaseOrderRepository;

import java.util.List;

@Service
public class OrderService {
    private final AppUserRepository userRepository;
    private final PurchaseOrderRepository orderRepository;

    public OrderService(AppUserRepository userRepository, PurchaseOrderRepository orderRepository) {
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    public OrderSummaryDTO mySummary() {
        var username = SecurityContextHolder.getContext().getAuthentication().getName();
        var user = userRepository.findByUsername(username).orElseThrow();
        var orders = orderRepository.findAllByUser(user);
        var completedOrders = orders.stream().filter(order -> order.getStatus() == OrderStatus.COMPLETED).toList();
        var totalSpent = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .mapToDouble(item -> item.getQuantity() * item.getUnitPrice())
                .sum();
        var purchasedItems = completedOrders.stream()
                .flatMap(order -> order.getItems().stream())
                .map(item -> item.getProduct().getName())
                .distinct()
                .toList();
        return new OrderSummaryDTO(totalSpent, purchasedItems);
    }
}
