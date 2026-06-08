package ra.edu.ex3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex3.entity.AppUser;

import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByUsername(String username);
    Optional<AppUser> findByEmail(String email);
}
