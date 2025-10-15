package com.reveste.api.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro de autenticação JWT que intercepta requisições HTTP.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por filtrar e autenticar requisições JWT
 * - Open/Closed: Extensível através de herança do OncePerRequestFilter
 * - Dependency Inversion: Depende de abstrações (UserDetailsService, JwtUtil)
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtil jwtUtil;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        final String authHeader = request.getHeader("Authorization");
        final String jwt;
        final String username;

        // Verifica se o header Authorization está presente e tem o formato correto
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            log.debug("Header Authorization ausente ou inválido para: {}", request.getRequestURI());
            filterChain.doFilter(request, response);
            return;
        }

        // Extrai o token JWT do header
        jwt = authHeader.substring(7);
        
        try {
            username = jwtUtil.extractUsername(jwt);
            log.debug("Token JWT extraído para usuário: {}", username);

            // Se o username foi extraído e não há autenticação no contexto
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                // Carrega os detalhes do usuário
                UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
                
                // Valida o token JWT
                if (jwtUtil.validateToken(jwt, userDetails)) {
                    log.debug("Token JWT válido para usuário: {}", username);
                    
                    // Cria o token de autenticação
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
                    
                    // Define detalhes da autenticação
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    
                    // Define a autenticação no contexto de segurança
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    
                    log.info("Usuário autenticado com sucesso: {} para URI: {}", 
                            username, request.getRequestURI());
                } else {
                    log.warn("Token JWT inválido para usuário: {}", username);
                }
            }
        } catch (Exception e) {
            log.error("Erro durante autenticação JWT: {}", e.getMessage());
            // Limpa o contexto de segurança em caso de erro
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }

    /**
     * Define quais requisições devem ser filtradas.
     * Por padrão, filtra todas as requisições exceto algumas específicas.
     */
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        
        // Não filtra endpoints públicos
        return path.startsWith("/api/auth/") ||
               path.startsWith("/api/public/") ||
               path.startsWith("/api-docs") ||
               path.startsWith("/swagger-ui") ||
               path.startsWith("/h2-console") ||
               path.equals("/api/health") ||
               path.equals("/api/actuator/health");
    }
}

