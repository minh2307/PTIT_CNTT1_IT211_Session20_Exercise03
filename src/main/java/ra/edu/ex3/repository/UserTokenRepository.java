package ra.edu.ex3.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ra.edu.ex3.entity.AppUser;
import ra.edu.ex3.entity.UserToken;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);
    List<UserToken> findByUserAndRevokedFalse(AppUser user);
}
