package com.reveste.api.repository;

import com.reveste.api.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repositório JPA para a entidade User.
 * Implementa os princípios SOLID:
 * - Interface Segregation: Interface específica para operações de User
 * - Dependency Inversion: Abstração para acesso a dados
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Busca um usuário pelo username
     */
    Optional<User> findByUsername(String username);

    /**
     * Busca um usuário pelo email
     */
    Optional<User> findByEmail(String email);

    /**
     * Verifica se existe um usuário com o username informado
     */
    boolean existsByUsername(String username);

    /**
     * Verifica se existe um usuário com o email informado
     */
    boolean existsByEmail(String email);

    /**
     * Busca usuários por role
     */
    List<User> findByRole(User.Role role);

    /**
     * Busca usuários ativos
     */
    List<User> findByEnabledTrue();

    /**
     * Busca usuários por parte do nome completo (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.fullName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<User> findByFullNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Busca usuários por username ou email (case insensitive)
     */
    @Query("SELECT u FROM User u WHERE LOWER(u.username) = LOWER(:identifier) OR LOWER(u.email) = LOWER(:identifier)")
    Optional<User> findByUsernameOrEmailIgnoreCase(@Param("identifier") String identifier);

    /**
     * Conta usuários por role
     */
    long countByRole(User.Role role);

    /**
     * Conta usuários ativos
     */
    long countByEnabledTrue();
}

