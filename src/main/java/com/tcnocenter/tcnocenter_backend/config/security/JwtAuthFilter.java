package com.tcnocenter.tcnocenter_backend.config.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthFilter extends OncePerRequestFilter {
    private final JwtService jwt;
    private final UsuarioDetailsService usuarios;

    public JwtAuthFilter(JwtService jwt, UsuarioDetailsService usuarios) {
        this.jwt = jwt;
        this.usuarios = usuarios;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String cabecera = request.getHeader("Authorization");
        if (cabecera != null && cabecera.startsWith("Bearer ")
                && SecurityContextHolder.getContext().getAuthentication() == null) {
            autenticar(cabecera.substring(7));
        }
        chain.doFilter(request, response);
    }

    private void autenticar(String token) {
        try {
            String correo = jwt.leerCorreo(token);
            if (correo == null || correo.isBlank()) {
                return;
            }
            var usuario = usuarios.loadUserByUsername(correo);
            if (usuario.isEnabled()) {
                var sesion = UsernamePasswordAuthenticationToken.authenticated(
                        usuario, null, usuario.getAuthorities());
                var contexto = SecurityContextHolder.createEmptyContext();
                contexto.setAuthentication(sesion);
                SecurityContextHolder.setContext(contexto);
            }
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException ex) {
            SecurityContextHolder.clearContext();
        }
    }
}

