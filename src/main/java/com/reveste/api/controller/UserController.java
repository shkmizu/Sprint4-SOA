package com.reveste.api.controller;

import com.reveste.api.dto.UserDTO;
import com.reveste.api.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller para operações CRUD de usuários.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por endpoints de usuário
 * - Open/Closed: Extensível para novos endpoints
 * - Dependency Inversion: Depende da abstração UserService
 */
@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "Endpoints para gerenciamento de usuários")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final UserService userService;

    /**
     * Cria um novo usuário (apenas ADMIN)
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Criar usuário", description = "Cria um novo usuário no sistema (apenas ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Usuário criado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "409", description = "Usuário já existe")
    })
    public ResponseEntity<UserDTO> createUser(@Valid @RequestBody UserDTO.CreateUserDTO createUserDTO) {
        log.info("Requisição para criar usuário: {}", createUserDTO.getUsername());
        
        UserDTO createdUser = userService.createUser(createUserDTO);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
    }

    /**
     * Busca usuário por ID
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userService.findById(#id).username == authentication.name")
    @Operation(summary = "Buscar usuário por ID", description = "Retorna um usuário específico pelo ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário encontrado"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UserDTO> getUserById(
            @Parameter(description = "ID do usuário") @PathVariable Long id) {
        log.debug("Requisição para buscar usuário por ID: {}", id);
        
        UserDTO user = userService.findById(id);
        
        return ResponseEntity.ok(user);
    }

    /**
     * Lista todos os usuários com paginação (apenas ADMIN)
     */
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuários", description = "Lista todos os usuários com paginação (apenas ADMIN)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de usuários"),
            @ApiResponse(responseCode = "403", description = "Acesso negado")
    })
    public ResponseEntity<Page<UserDTO>> getAllUsers(
            @PageableDefault(size = 20) Pageable pageable) {
        log.debug("Requisição para listar usuários com paginação: {}", pageable);
        
        Page<UserDTO> users = userService.findAll(pageable);
        
        return ResponseEntity.ok(users);
    }

    /**
     * Lista usuários ativos (apenas ADMIN)
     */
    @GetMapping("/active")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar usuários ativos", description = "Lista apenas usuários ativos (apenas ADMIN)")
    @ApiResponse(responseCode = "200", description = "Lista de usuários ativos")
    public ResponseEntity<List<UserDTO>> getActiveUsers() {
        log.debug("Requisição para listar usuários ativos");
        
        List<UserDTO> activeUsers = userService.findActiveUsers();
        
        return ResponseEntity.ok(activeUsers);
    }

    /**
     * Busca usuários por nome (apenas ADMIN)
     */
    @GetMapping("/search")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Buscar usuários por nome", description = "Busca usuários por parte do nome (apenas ADMIN)")
    @ApiResponse(responseCode = "200", description = "Lista de usuários encontrados")
    public ResponseEntity<List<UserDTO>> searchUsersByName(
            @Parameter(description = "Nome a ser buscado") @RequestParam String name) {
        log.debug("Requisição para buscar usuários por nome: {}", name);
        
        List<UserDTO> users = userService.searchByName(name);
        
        return ResponseEntity.ok(users);
    }

    /**
     * Atualiza um usuário
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or @userService.findById(#id).username == authentication.name")
    @Operation(summary = "Atualizar usuário", description = "Atualiza dados de um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário atualizado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<UserDTO> updateUser(
            @Parameter(description = "ID do usuário") @PathVariable Long id,
            @Valid @RequestBody UserDTO.UpdateUserDTO updateUserDTO) {
        log.info("Requisição para atualizar usuário ID: {}", id);
        
        UserDTO updatedUser = userService.updateUser(id, updateUserDTO);
        
        return ResponseEntity.ok(updatedUser);
    }

    /**
     * Altera senha do usuário
     */
    @PatchMapping("/{id}/change-password")
    @PreAuthorize("hasRole('ADMIN') or @userService.findById(#id).username == authentication.name")
    @Operation(summary = "Alterar senha", description = "Altera a senha de um usuário")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Senha alterada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Senha atual incorreta ou dados inválidos"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<String> changePassword(
            @Parameter(description = "ID do usuário") @PathVariable Long id,
            @Valid @RequestBody UserDTO.ChangePasswordDTO changePasswordDTO) {
        log.info("Requisição para alterar senha do usuário ID: {}", id);
        
        userService.changePassword(id, changePasswordDTO);
        
        return ResponseEntity.ok("Senha alterada com sucesso");
    }

    /**
     * Desabilita um usuário (apenas ADMIN)
     */
    @PatchMapping("/{id}/disable")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Desabilitar usuário", description = "Desabilita um usuário (soft delete) - apenas ADMIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário desabilitado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<String> disableUser(
            @Parameter(description = "ID do usuário") @PathVariable Long id) {
        log.info("Requisição para desabilitar usuário ID: {}", id);
        
        userService.disableUser(id);
        
        return ResponseEntity.ok("Usuário desabilitado com sucesso");
    }

    /**
     * Habilita um usuário (apenas ADMIN)
     */
    @PatchMapping("/{id}/enable")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Habilitar usuário", description = "Habilita um usuário - apenas ADMIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Usuário habilitado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<String> enableUser(
            @Parameter(description = "ID do usuário") @PathVariable Long id) {
        log.info("Requisição para habilitar usuário ID: {}", id);
        
        userService.enableUser(id);
        
        return ResponseEntity.ok("Usuário habilitado com sucesso");
    }

    /**
     * Deleta um usuário permanentemente (apenas ADMIN)
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deletar usuário", description = "Deleta permanentemente um usuário - apenas ADMIN")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Usuário deletado com sucesso"),
            @ApiResponse(responseCode = "403", description = "Acesso negado"),
            @ApiResponse(responseCode = "404", description = "Usuário não encontrado")
    })
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "ID do usuário") @PathVariable Long id) {
        log.warn("Requisição para deletar permanentemente usuário ID: {}", id);
        
        userService.deleteUser(id);
        
        return ResponseEntity.noContent().build();
    }

    /**
     * Endpoint para obter perfil do usuário atual
     */
    @GetMapping("/profile")
    @Operation(summary = "Perfil do usuário atual", description = "Retorna o perfil do usuário autenticado")
    @ApiResponse(responseCode = "200", description = "Perfil do usuário")
    public ResponseEntity<UserDTO> getCurrentUserProfile(@RequestParam String username) {
        log.debug("Requisição para obter perfil do usuário: {}", username);
        
        UserDTO user = userService.findByUsername(username);
        
        return ResponseEntity.ok(user);
    }
}

