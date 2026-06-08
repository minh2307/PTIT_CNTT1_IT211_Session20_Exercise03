package ra.edu.ex3.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;
import ra.edu.ex3.repository.AppUserRepository;
import ra.edu.ex3.repository.UserTokenRepository;

import java.io.IOException;
import java.util.List;

public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtProvider jwtProvider;
    private final AppUserRepository userRepository;
    private final UserTokenRepository tokenRepository;

    public JwtAuthFilter(JwtProvider jwtProvider, AppUserRepository userRepository, UserTokenRepository tokenRepository) {
        this.jwtProvider = jwtProvider;
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        var header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            var token = header.substring(7);
            if (jwtProvider.isValid(token)) {
                var username = jwtProvider.extractUsername(token);
                var user = userRepository.findByUsername(username).orElse(null);
                var validToken = user != null && tokenRepository.findByUserAndRevokedFalse(user).stream().anyMatch(t -> !t.isExpired());
                if (validToken && SecurityContextHolder.getContext().getAuthentication() == null) {
                    var principal = new User(username, "", List.of(new SimpleGrantedAuthority("ROLE_USER")));
                    var auth = new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities());
                    auth.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }
        filterChain.doFilter(request, response);
    }
}
