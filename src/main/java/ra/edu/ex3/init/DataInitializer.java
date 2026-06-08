package ra.edu.ex3.init;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ra.edu.ex3.entity.*;
import ra.edu.ex3.repository.AppUserRepository;
import ra.edu.ex3.repository.ProductRepository;
import ra.edu.ex3.repository.PurchaseOrderRepository;

@Component
@Profile("!test")
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository userRepository;
    private final ProductRepository productRepository;
    private final PurchaseOrderRepository orderRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository userRepository, ProductRepository productRepository, PurchaseOrderRepository orderRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.findByUsername("user1").isPresent()) {
            return;
        }
        var user = new AppUser();
        user.setUsername("user1");
        user.setPassword(passwordEncoder.encode("123456"));
        user.setEmail("user1@gmail.com");
        user = userRepository.save(user);

        var p1 = new Product(); p1.setName("Laptop"); p1.setPrice(20000.0);
        var p2 = new Product(); p2.setName("Mouse"); p2.setPrice(200.0);
        var p3 = new Product(); p3.setName("Keyboard"); p3.setPrice(500.0);
        productRepository.save(p1);
        productRepository.save(p2);
        productRepository.save(p3);

        var o1 = new PurchaseOrder(); o1.setUser(user); o1.setStatus(OrderStatus.COMPLETED);
        var i1 = new OrderItem(); i1.setOrder(o1); i1.setProduct(p1); i1.setQuantity(1); i1.setUnitPrice(20000.0);
        var i2 = new OrderItem(); i2.setOrder(o1); i2.setProduct(p2); i2.setQuantity(2); i2.setUnitPrice(200.0);
        o1.getItems().add(i1); o1.getItems().add(i2);

        var o2 = new PurchaseOrder(); o2.setUser(user); o2.setStatus(OrderStatus.PENDING);
        var i3 = new OrderItem(); i3.setOrder(o2); i3.setProduct(p3); i3.setQuantity(1); i3.setUnitPrice(500.0);
        o2.getItems().add(i3);

        var o3 = new PurchaseOrder(); o3.setUser(user); o3.setStatus(OrderStatus.COMPLETED);
        var i4 = new OrderItem(); i4.setOrder(o3); i4.setProduct(p3); i4.setQuantity(3); i4.setUnitPrice(500.0);
        o3.getItems().add(i4);

        orderRepository.save(o1);
        orderRepository.save(o2);
        orderRepository.save(o3);
    }
}
