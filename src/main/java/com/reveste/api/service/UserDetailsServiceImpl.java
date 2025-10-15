package com.reveste.api.service;

import com.reveste.api.entity.User;
import com.reveste.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementação do UserDetailsService para integração com Spring Security.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por carregar detalhes do usuário
 * - Interface Segregation: Implementa apenas UserDetailsService
 * - Dependency Inversion: Depende da abstração UserRepository
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Carrega um usuário pelo username para autenticação.
     * 
     * @param username o username do usuário
     * @return UserDetails do usuário encontrado
     * @throws UsernameNotFoundException se o usuário não for encontrado
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        log.debug("Tentando carregar usuário: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Usuário não encontrado: {}", username);
                    return new UsernameNotFoundException("Usuário não encontrado: " + username);
                });

        log.debug("Usuário carregado com sucesso: {} (ID: {})", username, user.getId());
        
        // Verifica se a conta está ativa
        if (!user.isEnabled()) {
            log.warn("Tentativa de login com conta desabilitada: {}", username);
            throw new UsernameNotFoundException("Conta desabilitada: " + username);
        }

        return user;
    }

    /**
     * Carrega um usuário pelo email (método auxiliar).
     * 
     * @param email o email do usuário
     * @return UserDetails do usuário encontrado
     * @throws UsernameNotFoundException se o usuário não for encontrado
     */
    @Transactional(readOnly = true)
    public UserDetails loadUserByEmail(String email) throws UsernameNotFoundException {
        log.debug("Tentando carregar usuário por email: {}", email);
        
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.warn("Usuário não encontrado por email: {}", email);
                    return new UsernameNotFoundException("Usuário não encontrado com email: " + email);
                });

        log.debug("Usuário carregado com sucesso por email: {} (ID: {})", email, user.getId());
        
        // Verifica se a conta está ativa
        if (!user.isEnabled()) {
            log.warn("Tentativa de login com conta desabilitada (email): {}", email);
            throw new UsernameNotFoundException("Conta desabilitada: " + email);
        }

        return user;
    }
}

