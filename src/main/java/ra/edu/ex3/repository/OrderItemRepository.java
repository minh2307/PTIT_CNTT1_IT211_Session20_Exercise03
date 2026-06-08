package ra.edu.ex3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex3.entity.OrderItem;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
}
