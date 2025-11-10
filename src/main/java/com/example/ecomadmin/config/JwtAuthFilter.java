package com.example.ecomadmin.config;

import com.example.ecomadmin.user.User;
import com.example.ecomadmin.user.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.security.Key;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final UserRepository users;
    private final String secret;

    public JwtAuthFilter(
        UserRepository users,
        @Value("${app.security.jwt.secret}") String secret
    ) {
        this.users = users;
        this.secret = secret;
    }

    private Key key() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest req,
                                    HttpServletResponse res,
                                    FilterChain chain) throws ServletException, IOException {
        String auth = req.getHeader("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            String token = auth.substring(7);
            try {
                Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key())
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

                String email = claims.getSubject();
                User u = users.findByEmail(email).orElse(null);
                if (u != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                    UserDetails ud = org.springframework.security.core.userdetails.User
                        .withUsername(u.getEmail())
                        .password(u.getPassword())
                        .authorities(u.getRole().name())
                        .build();

                    UsernamePasswordAuthenticationToken up =
                        new UsernamePasswordAuthenticationToken(ud, null, ud.getAuthorities());
                    up.setDetails(new WebAuthenticationDetailsSource().buildDetails(req));
                    SecurityContextHolder.getContext().setAuthentication(up);
                }
            } catch (Exception e) {
                //ignore
            }
        }
        chain.doFilter(req, res);
    }
}
