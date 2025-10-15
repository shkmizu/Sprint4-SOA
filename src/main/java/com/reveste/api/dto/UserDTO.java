package com.reveste.api.dto;

import com.reveste.api.entity.User;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO para transferência de dados do usuário.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por transferir dados do usuário
 * - Open/Closed: Extensível através de herança
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {

    private Long id;

    @NotBlank(message = "Username é obrigatório")
    @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
    private String username;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ter formato válido")
    private String email;

    @NotBlank(message = "Nome completo é obrigatório")
    @Size(max = 100, message = "Nome completo deve ter no máximo 100 caracteres")
    private String fullName;

    private User.Role role;
    private boolean enabled;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /**
     * DTO para criação de usuário (inclui senha)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateUserDTO {

        @NotBlank(message = "Username é obrigatório")
        @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
        private String username;

        @NotBlank(message = "Email é obrigatório")
        @Email(message = "Email deve ter formato válido")
        private String email;

        @NotBlank(message = "Password é obrigatório")
        @Size(min = 6, message = "Password deve ter pelo menos 6 caracteres")
        private String password;

        @NotBlank(message = "Nome completo é obrigatório")
        @Size(max = 100, message = "Nome completo deve ter no máximo 100 caracteres")
        private String fullName;

        private User.Role role = User.Role.USER;
    }

    /**
     * DTO para atualização de usuário (sem senha)
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateUserDTO {

        @Size(min = 3, max = 50, message = "Username deve ter entre 3 e 50 caracteres")
        private String username;

        @Email(message = "Email deve ter formato válido")
        private String email;

        @Size(max = 100, message = "Nome completo deve ter no máximo 100 caracteres")
        private String fullName;

        private User.Role role;
        private Boolean enabled;
    }

    /**
     * DTO para alteração de senha
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordDTO {

        @NotBlank(message = "Senha atual é obrigatória")
        private String currentPassword;

        @NotBlank(message = "Nova senha é obrigatória")
        @Size(min = 6, message = "Nova senha deve ter pelo menos 6 caracteres")
        private String newPassword;

        @NotBlank(message = "Confirmação da nova senha é obrigatória")
        private String confirmNewPassword;
    }
}

