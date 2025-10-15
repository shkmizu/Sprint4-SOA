package com.reveste.api.service;

import com.reveste.api.dto.UserDTO;
import com.reveste.api.entity.User;
import com.reveste.api.exception.BusinessException;
import com.reveste.api.exception.ResourceNotFoundException;
import com.reveste.api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Serviço para operações relacionadas a usuários.
 * Implementa os princípios SOLID:
 * - Single Responsibility: Responsável apenas por lógica de negócio de usuários
 * - Open/Closed: Extensível através de herança ou composição
 * - Liskov Substitution: Pode ser substituído por implementações alternativas
 * - Interface Segregation: Métodos específicos para operações de usuário
 * - Dependency Inversion: Depende de abstrações (UserRepository, PasswordEncoder)
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final ModelMapper modelMapper;

    /**
     * Cria um novo usuário
     */
    public UserDTO createUser(UserDTO.CreateUserDTO createUserDTO) {
        log.info("Criando novo usuário: {}", createUserDTO.getUsername());

        // Validações de negócio
        validateUserCreation(createUserDTO);

        // Converte DTO para entidade
        User user = modelMapper.map(createUserDTO, User.class);
        
        // Criptografa a senha
        user.setPassword(passwordEncoder.encode(createUserDTO.getPassword()));

        // Salva o usuário
        User savedUser = userRepository.save(user);
        
        log.info("Usuário criado com sucesso: {} (ID: {})", savedUser.getUsername(), savedUser.getId());
        
        return modelMapper.map(savedUser, UserDTO.class);
    }

    /**
     * Busca usuário por ID
     */
    @Transactional(readOnly = true)
    public UserDTO findById(Long id) {
        log.debug("Buscando usuário por ID: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));
        
        return modelMapper.map(user, UserDTO.class);
    }

    /**
     * Busca usuário por username
     */
    @Transactional(readOnly = true)
    public UserDTO findByUsername(String username) {
        log.debug("Buscando usuário por username: {}", username);
        
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + username));
        
        return modelMapper.map(user, UserDTO.class);
    }

    /**
     * Lista todos os usuários com paginação
     */
    @Transactional(readOnly = true)
    public Page<UserDTO> findAll(Pageable pageable) {
        log.debug("Listando usuários com paginação: {}", pageable);
        
        return userRepository.findAll(pageable)
                .map(user -> modelMapper.map(user, UserDTO.class));
    }

    /**
     * Lista usuários ativos
     */
    @Transactional(readOnly = true)
    public List<UserDTO> findActiveUsers() {
        log.debug("Listando usuários ativos");
        
        return userRepository.findByEnabledTrue()
                .stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    /**
     * Atualiza um usuário
     */
    public UserDTO updateUser(Long id, UserDTO.UpdateUserDTO updateUserDTO) {
        log.info("Atualizando usuário ID: {}", id);

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        // Validações de negócio para atualização
        validateUserUpdate(existingUser, updateUserDTO);

        // Atualiza apenas os campos não nulos
        updateUserFields(existingUser, updateUserDTO);

        User updatedUser = userRepository.save(existingUser);
        
        log.info("Usuário atualizado com sucesso: {} (ID: {})", updatedUser.getUsername(), updatedUser.getId());
        
        return modelMapper.map(updatedUser, UserDTO.class);
    }

    /**
     * Altera senha do usuário
     */
    public void changePassword(Long userId, UserDTO.ChangePasswordDTO changePasswordDTO) {
        log.info("Alterando senha do usuário ID: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + userId));

        // Valida senha atual
        if (!passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())) {
            throw new BusinessException("Senha atual incorreta");
        }

        // Valida confirmação da nova senha
        if (!changePasswordDTO.getNewPassword().equals(changePasswordDTO.getConfirmNewPassword())) {
            throw new BusinessException("Nova senha e confirmação não coincidem");
        }

        // Atualiza a senha
        user.setPassword(passwordEncoder.encode(changePasswordDTO.getNewPassword()));
        userRepository.save(user);

        log.info("Senha alterada com sucesso para usuário ID: {}", userId);
    }

    /**
     * Desabilita um usuário (soft delete)
     */
    public void disableUser(Long id) {
        log.info("Desabilitando usuário ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        user.setEnabled(false);
        userRepository.save(user);

        log.info("Usuário desabilitado com sucesso: {} (ID: {})", user.getUsername(), user.getId());
    }

    /**
     * Habilita um usuário
     */
    public void enableUser(Long id) {
        log.info("Habilitando usuário ID: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado com ID: " + id));

        user.setEnabled(true);
        userRepository.save(user);

        log.info("Usuário habilitado com sucesso: {} (ID: {})", user.getUsername(), user.getId());
    }

    /**
     * Deleta um usuário permanentemente
     */
    public void deleteUser(Long id) {
        log.warn("Deletando permanentemente usuário ID: {}", id);

        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("Usuário não encontrado com ID: " + id);
        }

        userRepository.deleteById(id);
        log.warn("Usuário deletado permanentemente: ID {}", id);
    }

    /**
     * Busca usuários por nome
     */
    @Transactional(readOnly = true)
    public List<UserDTO> searchByName(String name) {
        log.debug("Buscando usuários por nome: {}", name);
        
        return userRepository.findByFullNameContainingIgnoreCase(name)
                .stream()
                .map(user -> modelMapper.map(user, UserDTO.class))
                .collect(Collectors.toList());
    }

    // Métodos privados para validação e atualização

    private void validateUserCreation(UserDTO.CreateUserDTO createUserDTO) {
        if (userRepository.existsByUsername(createUserDTO.getUsername())) {
            throw new BusinessException("Username já existe: " + createUserDTO.getUsername());
        }

        if (userRepository.existsByEmail(createUserDTO.getEmail())) {
            throw new BusinessException("Email já existe: " + createUserDTO.getEmail());
        }
    }

    private void validateUserUpdate(User existingUser, UserDTO.UpdateUserDTO updateUserDTO) {
        if (updateUserDTO.getUsername() != null && 
            !updateUserDTO.getUsername().equals(existingUser.getUsername()) &&
            userRepository.existsByUsername(updateUserDTO.getUsername())) {
            throw new BusinessException("Username já existe: " + updateUserDTO.getUsername());
        }

        if (updateUserDTO.getEmail() != null && 
            !updateUserDTO.getEmail().equals(existingUser.getEmail()) &&
            userRepository.existsByEmail(updateUserDTO.getEmail())) {
            throw new BusinessException("Email já existe: " + updateUserDTO.getEmail());
        }
    }

    private void updateUserFields(User existingUser, UserDTO.UpdateUserDTO updateUserDTO) {
        if (updateUserDTO.getUsername() != null) {
            existingUser.setUsername(updateUserDTO.getUsername());
        }
        if (updateUserDTO.getEmail() != null) {
            existingUser.setEmail(updateUserDTO.getEmail());
        }
        if (updateUserDTO.getFullName() != null) {
            existingUser.setFullName(updateUserDTO.getFullName());
        }
        if (updateUserDTO.getRole() != null) {
            existingUser.setRole(updateUserDTO.getRole());
        }
        if (updateUserDTO.getEnabled() != null) {
            existingUser.setEnabled(updateUserDTO.getEnabled());
        }
    }
}

