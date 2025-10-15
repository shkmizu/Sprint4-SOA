package com.reveste.api.controller;

import com.reveste.api.dto.AuthDTO;
import com.reveste.api.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller para operações de autenticação.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por endpoints de autenticação
 * - Open/Closed: Extensível para novos endpoints de autenticação
 * - Dependency Inversion: Depende da abstração AuthService
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "Endpoints para autenticação e autorização")
public class AuthController {

    private final AuthService authService;

    /**
     * Endpoint para login de usuário
     */
    @PostMapping("/login")
    @Operation(summary = "Login de usuário", description = "Autentica um usuário e retorna um token JWT")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Login realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Credenciais inválidas"),
            @ApiResponse(responseCode = "401", description = "Não autorizado")
    })
    public ResponseEntity<AuthDTO.LoginResponse> login(@Valid @RequestBody AuthDTO.LoginRequest loginRequest) {
        log.info("Requisição de login recebida para: {}", loginRequest.getIdentifier());
        
        AuthDTO.LoginResponse response = authService.login(loginRequest);
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para registro de novo usuário
     */
    @PostMapping("/register")
    @Operation(summary = "Registro de usuário", description = "Registra um novo usuário no sistema")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário registrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou usuário já existe"),
            @ApiResponse(responseCode = "422", description = "Erro de validação")
    })
    public ResponseEntity<AuthDTO.RegisterResponse> register(@Valid @RequestBody AuthDTO.RegisterRequest registerRequest) {
        log.info("Requisição de registro recebida para: {}", registerRequest.getUsername());
        
        AuthDTO.RegisterResponse response = authService.register(registerRequest);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Endpoint para validação de token
     */
    @PostMapping("/validate-token")
    @Operation(summary = "Validação de token", description = "Valida se um token JWT é válido")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token validado"),
            @ApiResponse(responseCode = "400", description = "Token inválido")
    })
    public ResponseEntity<AuthDTO.TokenValidationResponse> validateToken(
            @Valid @RequestBody AuthDTO.TokenValidationRequest request) {
        log.debug("Requisição de validação de token recebida");
        
        AuthDTO.TokenValidationResponse response = authService.validateToken(request.getToken());
        
        return ResponseEntity.ok(response);
    }

    /**
     * Endpoint para logout
     */
    @PostMapping("/logout")
    @Operation(summary = "Logout de usuário", description = "Realiza logout do usuário (invalida o token)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout realizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Token inválido")
    })
    public ResponseEntity<String> logout(@RequestHeader("Authorization") String authHeader) {
        log.info("Requisição de logout recebida");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            authService.logout(token);
        }
        
        return ResponseEntity.ok("Logout realizado com sucesso");
    }

    /**
     * Endpoint para verificar se o usuário está autenticado
     */
    @GetMapping("/me")
    @Operation(summary = "Informações do usuário atual", description = "Retorna informações do usuário autenticado")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Informações do usuário"),
            @ApiResponse(responseCode = "401", description = "Não autenticado")
    })
    public ResponseEntity<String> getCurrentUser(@RequestHeader("Authorization") String authHeader) {
        log.debug("Requisição de informações do usuário atual");
        
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            AuthDTO.TokenValidationResponse validation = authService.validateToken(token);
            
            if (validation.isValid()) {
                return ResponseEntity.ok("Usuário autenticado: " + validation.getUsername());
            }
        }
        
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Não autenticado");
    }

    /**
     * Endpoint público para verificar status da API
     */
    @GetMapping("/status")
    @Operation(summary = "Status da API", description = "Verifica se a API de autenticação está funcionando")
    @ApiResponse(responseCode = "200", description = "API funcionando")
    public ResponseEntity<String> status() {
        return ResponseEntity.ok("API de Autenticação funcionando");
    }
}

