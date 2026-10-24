package com.valoragroup.infraestructura.seguridad;

import java.io.IOException;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioDetallesService usuarioDetallesService;
    private final TokenBlacklistService tokenBlacklistService;

    public JwtAuthenticationFilter(JwtService jwtService, UsuarioDetallesService usuarioDetallesService, TokenBlacklistService tokenBlacklistService) {
        this.jwtService = jwtService;
        this.usuarioDetallesService = usuarioDetallesService;
        this.tokenBlacklistService = tokenBlacklistService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String encabezado = request.getHeader("Authorization");

        if (encabezado == null || !encabezado.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = encabezado.substring(7);

        if (tokenBlacklistService.estaRevocado(token)) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
                response.getWriter().write("""
                    {"mensaje": "Token inválido o expirado.", "codigoEstado": 401}
                """);
                return;
        }

        try {
            
            String correo = jwtService.extraerCorreo(token);

            if(correo != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails usuarioDetalles = usuarioDetallesService.loadUserByUsername(correo);

                if (jwtService.esTokenValido(token, usuarioDetalles.getUsername())){
                    
                    if (!usuarioDetalles.isEnabled()){
                        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                        response.setContentType("application/json");
                        response.getWriter().write("""
                                {"mensaje": "Usuario inactivo. Contacte a un administrador.", "codigoEstado": 403}
                        """);
                        return;
                    }

                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(usuarioDetalles, null, usuarioDetalles.getAuthorities());
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                        
                    UsuarioPrincipal usuarioPrincipal = (UsuarioPrincipal) usuarioDetalles;

                    if (usuarioPrincipal.getUsuario().isRequiereCambioContrasena()) {
                        String uri = request.getRequestURI();
                        boolean esRutaPermitida = uri.equals("/api/v1/auth/cambiar-contrasena") || uri.startsWith("/swagger-ui") || uri.startsWith("/v3/api-docs");

                        if (!esRutaPermitida) {
                            response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                            response.setContentType("application/json");
                            response.getWriter().write("""
                                    {"mensaje": "Se requiere cambiar la contraseña antes de continuar.", "codigoEstado": 403}
                            """);
                            return;
                        }
                    }
                }
            }
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("""
                    {"mensaje": "Token inválido o expirado.", "codigoEstado": 401}
            """);
            return;
        }

        filterChain.doFilter(request, response);
    }
}