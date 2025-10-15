package com.reveste.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode; // Importado para resolver o warning

/**
 * DTOs para operações de autenticação.
 */
public class AuthDTO {

    /**
     * DTO para requisição de login
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LoginRequest {

        @NotBlank(message = "Username ou email é obrigatório")
        private String identifier; // Pode ser username ou email

        @NotBlank(message = "Password é obrigatório")
        private String password;
    }

    /**
     * DTO para resposta de login
     */
    @Data
    @NoArgsConstructor
    public static class LoginResponse {

        private String token;
        private String type = "Bearer"; // Correção de 'private private'
        private UserDTO user;
        private Long expiresIn; // Em milissegundos

        // Construtor completo com todos os campos
        public LoginResponse(String token, String type, UserDTO user, Long expiresIn) {
            this.token = token;
            this.type = type;
            this.user = user;
            this.expiresIn = expiresIn;
        }

        // Construtor com 3 argumentos
        public LoginResponse(String token, UserDTO user, Long expiresIn) {
            this.token = token;
            this.user = user;
            this.expiresIn = expiresIn;
        }
    }

    /**
     * DTO para requisição de registro
     */
    @Data
    @EqualsAndHashCode(callSuper = true) // CORREÇÃO: Resolve o warning do Lombok
    @AllArgsConstructor
    // NoArgsConstructor removido na correção anterior para resolver duplicação
    public static class RegisterRequest extends UserDTO.CreateUserDTO {
        // Herda todos os campos de CreateUserDTO
    }

    /**
     * DTO para resposta de registro
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RegisterResponse {

        private String message;
        private UserDTO user;
    }

    /**
     * DTO para validação de token (Resposta)
     */
    @Data
    @NoArgsConstructor
    public static class TokenValidationResponse {

        private boolean valid;
        private String username;
        private Long expiresIn;
        private String message;

        // Construtor com 4 argumentos
        public TokenValidationResponse(boolean valid, String username, Long expiresIn, String message) {
            this.valid = valid;
            this.username = username;
            this.expiresIn = expiresIn;
            this.message = message;
        }

        // Construtor com 2 argumentos
        public TokenValidationResponse(boolean valid, String message) {
            this.valid = valid;
            this.message = message;
        }

        // Construtor com 3 argumentos
        public TokenValidationResponse(boolean valid, String username, Long expiresIn) {
            this.valid = valid;
            this.username = username;
            this.expiresIn = expiresIn;
        }
    }

    /**
     * DTO para validação de token (Requisição)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TokenValidationRequest {
        @NotBlank(message = "Token é obrigatório")
        private String token;
    }

    /**
     * DTO para refresh token
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshTokenRequest {
        @NotBlank(message = "Refresh token é obrigatório")
        private String refreshToken;
    }

    /**
     * DTO para resposta de refresh token
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RefreshTokenResponse {
        private String accessToken;
        private String refreshToken;
        private Long expiresIn;
    }
}