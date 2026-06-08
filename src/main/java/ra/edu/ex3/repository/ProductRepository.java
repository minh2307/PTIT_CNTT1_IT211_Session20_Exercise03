package ra.edu.ex3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex3.entity.Product;

public interface ProductRepository extends JpaRepository<Product, Long> {
}
