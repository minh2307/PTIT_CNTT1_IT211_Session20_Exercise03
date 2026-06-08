package ra.edu.ex3.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ra.edu.ex3.dto.OrderSummaryDTO;
import ra.edu.ex3.service.OrderService;

@RestController
@RequestMapping("/api/inventory/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/my-summary")
    public OrderSummaryDTO mySummary() {
        return orderService.mySummary();
    }
}
