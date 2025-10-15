package com.reveste.api.service;

import com.reveste.api.dto.AuthDTO;
import com.reveste.api.dto.UserDTO;
import com.reveste.api.entity.User;
import com.reveste.api.exception.BusinessException;
import com.reveste.api.repository.UserRepository;
import com.reveste.api.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// REMOVIDO: import java.util.Optional (Não é mais necessário no topo)

/**
 * Serviço para operações de autenticação e autorização.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    
    // CORREÇÃO: Silencia o warning de campo não utilizado
    @SuppressWarnings("unused") 
    private final PasswordEncoder passwordEncoder; 
    
    private final JwtUtil jwtUtil;
    private final ModelMapper modelMapper;
    private final UserService userService;

    @Value("${jwt.expiration}")
    private Long jwtExpiration;

    /**
     * Realiza login do usuário
     */
    public AuthDTO.LoginResponse login(AuthDTO.LoginRequest loginRequest) {
        log.info("Tentativa de login para: {}", loginRequest.getIdentifier());

        try {
            // Busca o usuário por username ou email
            User user = findUserByIdentifier(loginRequest.getIdentifier());
            
            // Autentica o usuário
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            user.getUsername(), // Sempre usa username para autenticação
                            loginRequest.getPassword()
                    )
            );

            // Gera o token JWT
            UserDetails userDetails = (UserDetails) authentication.getPrincipal();
            String token = jwtUtil.generateToken(userDetails);

            // Converte para DTO
            UserDTO userDTO = modelMapper.map(user, UserDTO.class);

            log.info("Login realizado com sucesso para usuário: {} (ID: {})", user.getUsername(), user.getId());

            return new AuthDTO.LoginResponse(token, userDTO, jwtExpiration);

        } catch (BadCredentialsException e) {
            log.warn("Tentativa de login com credenciais inválidas para: {}", loginRequest.getIdentifier());
            throw new BusinessException("Credenciais inválidas");
        } catch (BusinessException e) {
            // Repassa exceções de "Usuário não encontrado"
            throw e;
        } catch (Exception e) {
            log.error("Erro durante login para {}: {}", loginRequest.getIdentifier(), e.getMessage());
            throw new BusinessException("Erro interno durante autenticação");
        }
    }

    /**
     * Registra um novo usuário
     */
    public AuthDTO.RegisterResponse register(AuthDTO.RegisterRequest registerRequest) {
        log.info("Registrando novo usuário: {}", registerRequest.getUsername());

        try {
            // Cria o usuário usando o UserService
            UserDTO.CreateUserDTO createUserDTO = modelMapper.map(registerRequest, UserDTO.CreateUserDTO.class);
            UserDTO createdUser = userService.createUser(createUserDTO);

            log.info("Usuário registrado com sucesso: {} (ID: {})", createdUser.getUsername(), createdUser.getId());

            return new AuthDTO.RegisterResponse("Usuário registrado com sucesso", createdUser);

        } catch (BusinessException e) {
            log.warn("Erro ao registrar usuário {}: {}", registerRequest.getUsername(), e.getMessage());
            throw e;
        } catch (Exception e) {
            log.error("Erro interno ao registrar usuário {}: {}", registerRequest.getUsername(), e.getMessage());
            throw new BusinessException("Erro interno durante registro");
        }
    }

    /**
     * Valida um token JWT
     */
    public AuthDTO.TokenValidationResponse validateToken(String token) {
        log.debug("Validando token JWT");

        try {
            if (jwtUtil.isTokenValid(token)) {
                String username = jwtUtil.extractUsername(token);
                
                // Verifica se o usuário ainda existe e está ativo
                User user = userRepository.findByUsername(username)
                        .orElseThrow(() -> new BusinessException("Usuário não encontrado"));

                if (!user.isEnabled()) {
                    return new AuthDTO.TokenValidationResponse(false, "Usuário desabilitado");
                }

                // Calcula tempo restante de expiração
                Long expiresIn = jwtUtil.extractExpiration(token).getTime() - System.currentTimeMillis();

                log.debug("Token válido para usuário: {}", username);
                return new AuthDTO.TokenValidationResponse(true, username, expiresIn);

            } else {
                log.debug("Token JWT inválido ou expirado");
                return new AuthDTO.TokenValidationResponse(false, "Token inválido ou expirado");
            }

        } catch (Exception e) {
            log.error("Erro ao validar token: {}", e.getMessage());
            return new AuthDTO.TokenValidationResponse(false, "Erro na validação do token");
        }
    }

    /**
     * Logout do usuário (invalidação do token seria implementada com blacklist)
     */
    public void logout(String token) {
        log.info("Logout realizado para token");
        
        try {
            String username = jwtUtil.extractUsername(token);
            log.info("Logout realizado para usuário: {}", username);
        } catch (Exception e) {
            log.warn("Logout com token inválido: {}", e.getMessage());
        }
    }
    
    /**
     * Gera um token JWT para um usuário específico.
     */
    @Transactional(readOnly = true)
    public String generateTokenForUser(String username) {
        log.debug("Gerando token para usuário: {}", username);

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> {
                    log.warn("Tentativa de gerar token para usuário não encontrado: {}", username);
                    return new BusinessException("Usuário não encontrado");
                });

        if (!user.isEnabled()) {
            log.warn("Tentativa de gerar token para usuário desabilitado: {}", username);
            throw new BusinessException("Usuário desabilitado");
        }

        return jwtUtil.generateToken(user);
    }

    /**
     * Verifica se o usuário tem permissão para uma operação
     */
    public boolean hasPermission(String username, String permission) {
        log.debug("Verificando permissão '{}' para usuário: {}", permission, username);

        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new BusinessException("Usuário não encontrado"));

            // Lógica simples baseada em roles
            switch (permission) {
                case "ADMIN":
                    return user.getRole() == User.Role.ADMIN;
                case "MODERATOR":
                    return user.getRole() == User.Role.ADMIN || user.getRole() == User.Role.MODERATOR;
                case "USER":
                    return user.isEnabled();
                default:
                    return false;
            }

        } catch (Exception e) {
            log.error("Erro ao verificar permissão para {}: {}", username, e.getMessage());
            return false;
        }
    }

    /**
     * Busca usuário por username ou email
     */
    private User findUserByIdentifier(String identifier) {
        return userRepository.findByUsernameOrEmailIgnoreCase(identifier)
                .orElseThrow(() -> {
                    log.warn("Usuário não encontrado: {}", identifier);
                    throw new BusinessException("Usuário não encontrado");
                });
    }
}