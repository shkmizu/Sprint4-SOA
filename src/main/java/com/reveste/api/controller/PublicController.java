package com.reveste.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller para endpoints públicos (não requerem autenticação).
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por endpoints públicos
 * - Open/Closed: Extensível para novos endpoints públicos
 */
@RestController
@RequestMapping("/public")
@Slf4j
@Tag(name = "Public", description = "Endpoints públicos que não requerem autenticação")
public class PublicController {

    @Value("${spring.application.name}")
    private String applicationName;

    /**
     * Endpoint de health check
     */
    @GetMapping("/health")
    @Operation(summary = "Health Check", description = "Verifica se a API está funcionando")
    @ApiResponse(responseCode = "200", description = "API funcionando corretamente")
    public ResponseEntity<Map<String, Object>> health() {
        log.debug("Health check requisitado");
        
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", LocalDateTime.now());
        health.put("application", applicationName);
        health.put("message", "API funcionando corretamente");
        
        return ResponseEntity.ok(health);
    }

    /**
     * Informações da API
     */
    @GetMapping("/info")
    @Operation(summary = "Informações da API", description = "Retorna informações básicas sobre a API")
    @ApiResponse(responseCode = "200", description = "Informações da API")
    public ResponseEntity<Map<String, Object>> info() {
        log.debug("Informações da API requisitadas");
        
        Map<String, Object> info = new HashMap<>();
        info.put("name", applicationName);
        info.put("version", "1.0.0");
        info.put("description", "Sistema SOA para Gestão Sustentável de Moda");
        info.put("timestamp", LocalDateTime.now());
        
        Map<String, String> features = new HashMap<>();
        features.put("authentication", "JWT Bearer Token");
        features.put("authorization", "Role-based (USER, MODERATOR, ADMIN)");
        features.put("security", "BCrypt password encryption");
        features.put("documentation", "OpenAPI 3.0 (Swagger)");
        features.put("validation", "Bean Validation (JSR-303)");
        features.put("database", "H2 (development) / PostgreSQL (production)");
        
        info.put("features", features);
        
        Map<String, String> endpoints = new HashMap<>();
        endpoints.put("documentation", "/swagger-ui.html");
        endpoints.put("api-docs", "/api-docs");
        endpoints.put("health", "/public/health");
        endpoints.put("authentication", "/auth/login");
        endpoints.put("registration", "/auth/register");
        
        info.put("endpoints", endpoints);
        
        return ResponseEntity.ok(info);
    }

    /**
     * Endpoint para demonstrar funcionalidades da API
     */
    @GetMapping("/demo")
    @Operation(summary = "Demonstração da API", description = "Demonstra as principais funcionalidades da API")
    @ApiResponse(responseCode = "200", description = "Informações de demonstração")
    public ResponseEntity<Map<String, Object>> demo() {
        log.debug("Demo da API requisitada");
        
        Map<String, Object> demo = new HashMap<>();
        demo.put("title", "ReVeste API - Demonstração");
        demo.put("timestamp", LocalDateTime.now());
        
        Map<String, Object> steps = new HashMap<>();
        steps.put("1", "Registre-se: POST /auth/register");
        steps.put("2", "Faça login: POST /auth/login");
        steps.put("3", "Use o token JWT nos headers: Authorization: Bearer <token>");
        steps.put("4", "Acesse endpoints protegidos: GET /users/profile");
        
        demo.put("howToUse", steps);
        
        Map<String, Object> examples = new HashMap<>();
        
        Map<String, Object> registerExample = new HashMap<>();
        registerExample.put("username", "usuario_demo");
        registerExample.put("email", "demo@reveste.com");
        registerExample.put("password", "senha123");
        registerExample.put("fullName", "Usuário Demonstração");
        registerExample.put("role", "USER");
        
        Map<String, Object> loginExample = new HashMap<>();
        loginExample.put("identifier", "usuario_demo");
        loginExample.put("password", "senha123");
        
        examples.put("register", registerExample);
        examples.put("login", loginExample);
        
        demo.put("examples", examples);
        
        return ResponseEntity.ok(demo);
    }

    /**
     * Endpoint para listar recursos disponíveis
     */
    @GetMapping("/resources")
    @Operation(summary = "Recursos disponíveis", description = "Lista todos os recursos e endpoints disponíveis na API")
    @ApiResponse(responseCode = "200", description = "Lista de recursos")
    public ResponseEntity<Map<String, Object>> resources() {
        log.debug("Recursos da API requisitados");
        
        Map<String, Object> resources = new HashMap<>();
        resources.put("timestamp", LocalDateTime.now());
        
        Map<String, Object> publicEndpoints = new HashMap<>();
        publicEndpoints.put("GET /public/health", "Health check da API");
        publicEndpoints.put("GET /public/info", "Informações da API");
        publicEndpoints.put("GET /public/demo", "Demonstração da API");
        publicEndpoints.put("GET /public/resources", "Lista de recursos");
        
        Map<String, Object> authEndpoints = new HashMap<>();
        authEndpoints.put("POST /auth/register", "Registro de usuário");
        authEndpoints.put("POST /auth/login", "Login de usuário");
        authEndpoints.put("POST /auth/logout", "Logout de usuário");
        authEndpoints.put("POST /auth/validate-token", "Validação de token");
        authEndpoints.put("GET /auth/me", "Informações do usuário atual");
        
        Map<String, Object> userEndpoints = new HashMap<>();
        userEndpoints.put("GET /users", "Listar usuários (ADMIN)");
        userEndpoints.put("POST /users", "Criar usuário (ADMIN)");
        userEndpoints.put("GET /users/{id}", "Buscar usuário por ID");
        userEndpoints.put("PUT /users/{id}", "Atualizar usuário");
        userEndpoints.put("DELETE /users/{id}", "Deletar usuário (ADMIN)");
        userEndpoints.put("GET /users/profile", "Perfil do usuário atual");
        
        resources.put("public", publicEndpoints);
        resources.put("authentication", authEndpoints);
        resources.put("users", userEndpoints);
        
        return ResponseEntity.ok(resources);
    }
}

