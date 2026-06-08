package ra.edu.ex3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex3.entity.AppUser;
import ra.edu.ex3.entity.PurchaseOrder;

import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findAllByUser(AppUser user);
}
