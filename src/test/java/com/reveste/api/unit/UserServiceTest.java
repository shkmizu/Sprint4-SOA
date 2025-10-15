package com.reveste.api.unit;

import com.reveste.api.dto.UserDTO;
import com.reveste.api.entity.User;
import com.reveste.api.exception.BusinessException;
import com.reveste.api.exception.ResourceNotFoundException;
import com.reveste.api.repository.UserRepository;
import com.reveste.api.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para UserService.
 * Testa a lógica de negócio isoladamente usando mocks.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("UserService - Testes Unitários")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private ModelMapper modelMapper;

    @InjectMocks
    private UserService userService;

    private User user;
    private UserDTO userDTO;
    private UserDTO.CreateUserDTO createUserDTO;

    @BeforeEach
    void setUp() {
        // Setup de dados de teste
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFullName("Test User");
        user.setRole(User.Role.USER);
        user.setEnabled(true);
        user.setCreatedAt(LocalDateTime.now());
        user.setUpdatedAt(LocalDateTime.now());

        userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername("testuser");
        userDTO.setEmail("test@example.com");
        userDTO.setFullName("Test User");
        userDTO.setRole(User.Role.USER);
        userDTO.setEnabled(true);

        createUserDTO = new UserDTO.CreateUserDTO();
        createUserDTO.setUsername("testuser");
        createUserDTO.setEmail("test@example.com");
        createUserDTO.setPassword("password123");
        createUserDTO.setFullName("Test User");
        createUserDTO.setRole(User.Role.USER);
    }

    @Test
    @DisplayName("Deve criar usuário com sucesso")
    void shouldCreateUserSuccessfully() {
        // Given
        when(userRepository.existsByUsername(createUserDTO.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(createUserDTO.getEmail())).thenReturn(false);
        when(modelMapper.map(createUserDTO, User.class)).thenReturn(user);
        when(passwordEncoder.encode(createUserDTO.getPassword())).thenReturn("encodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        UserDTO result = userService.createUser(createUserDTO);

        // Then
        assertNotNull(result);
        assertEquals(userDTO.getUsername(), result.getUsername());
        assertEquals(userDTO.getEmail(), result.getEmail());
        
        verify(userRepository).existsByUsername(createUserDTO.getUsername());
        verify(userRepository).existsByEmail(createUserDTO.getEmail());
        verify(passwordEncoder).encode(createUserDTO.getPassword());
        verify(userRepository).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar usuário com username existente")
    void shouldThrowExceptionWhenUsernameExists() {
        // Given
        when(userRepository.existsByUsername(createUserDTO.getUsername())).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.createUser(createUserDTO));
        
        assertEquals("Username já existe: " + createUserDTO.getUsername(), exception.getMessage());
        
        verify(userRepository).existsByUsername(createUserDTO.getUsername());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar usuário com email existente")
    void shouldThrowExceptionWhenEmailExists() {
        // Given
        when(userRepository.existsByUsername(createUserDTO.getUsername())).thenReturn(false);
        when(userRepository.existsByEmail(createUserDTO.getEmail())).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.createUser(createUserDTO));
        
        assertEquals("Email já existe: " + createUserDTO.getEmail(), exception.getMessage());
        
        verify(userRepository).existsByUsername(createUserDTO.getUsername());
        verify(userRepository).existsByEmail(createUserDTO.getEmail());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void shouldFindUserByIdSuccessfully() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        UserDTO result = userService.findById(userId);

        // Then
        assertNotNull(result);
        assertEquals(userDTO.getId(), result.getId());
        assertEquals(userDTO.getUsername(), result.getUsername());
        
        verify(userRepository).findById(userId);
        verify(modelMapper).map(user, UserDTO.class);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar usuário inexistente por ID")
    void shouldThrowExceptionWhenUserNotFoundById() {
        // Given
        Long userId = 999L;
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> userService.findById(userId));
        
        assertEquals("Usuário não encontrado com ID: " + userId, exception.getMessage());
        
        verify(userRepository).findById(userId);
        verify(modelMapper, never()).map(any(), eq(UserDTO.class));
    }

    @Test
    @DisplayName("Deve buscar usuário por username com sucesso")
    void shouldFindUserByUsernameSuccessfully() {
        // Given
        String username = "testuser";
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        UserDTO result = userService.findByUsername(username);

        // Then
        assertNotNull(result);
        assertEquals(userDTO.getUsername(), result.getUsername());
        
        verify(userRepository).findByUsername(username);
        verify(modelMapper).map(user, UserDTO.class);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar usuário inexistente por username")
    void shouldThrowExceptionWhenUserNotFoundByUsername() {
        // Given
        String username = "nonexistent";
        when(userRepository.findByUsername(username)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> userService.findByUsername(username));
        
        assertEquals("Usuário não encontrado: " + username, exception.getMessage());
        
        verify(userRepository).findByUsername(username);
        verify(modelMapper, never()).map(any(), eq(UserDTO.class));
    }

    @Test
    @DisplayName("Deve alterar senha com sucesso")
    void shouldChangePasswordSuccessfully() {
        // Given
        Long userId = 1L;
        UserDTO.ChangePasswordDTO changePasswordDTO = new UserDTO.ChangePasswordDTO();
        changePasswordDTO.setCurrentPassword("currentPassword");
        changePasswordDTO.setNewPassword("newPassword");
        changePasswordDTO.setConfirmNewPassword("newPassword");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())).thenReturn(true);
        when(passwordEncoder.encode(changePasswordDTO.getNewPassword())).thenReturn("newEncodedPassword");
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        assertDoesNotThrow(() -> userService.changePassword(userId, changePasswordDTO));

        // Then
        verify(userRepository).findById(userId);
        verify(passwordEncoder).matches(changePasswordDTO.getCurrentPassword(), user.getPassword());
        verify(passwordEncoder).encode(changePasswordDTO.getNewPassword());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve lançar exceção ao alterar senha com senha atual incorreta")
    void shouldThrowExceptionWhenCurrentPasswordIsIncorrect() {
        // Given
        Long userId = 1L;
        UserDTO.ChangePasswordDTO changePasswordDTO = new UserDTO.ChangePasswordDTO();
        changePasswordDTO.setCurrentPassword("wrongPassword");
        changePasswordDTO.setNewPassword("newPassword");
        changePasswordDTO.setConfirmNewPassword("newPassword");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())).thenReturn(false);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.changePassword(userId, changePasswordDTO));
        
        assertEquals("Senha atual incorreta", exception.getMessage());
        
        verify(userRepository).findById(userId);
        verify(passwordEncoder).matches(changePasswordDTO.getCurrentPassword(), user.getPassword());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção quando confirmação de senha não confere")
    void shouldThrowExceptionWhenPasswordConfirmationDoesNotMatch() {
        // Given
        Long userId = 1L;
        UserDTO.ChangePasswordDTO changePasswordDTO = new UserDTO.ChangePasswordDTO();
        changePasswordDTO.setCurrentPassword("currentPassword");
        changePasswordDTO.setNewPassword("newPassword");
        changePasswordDTO.setConfirmNewPassword("differentPassword");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(changePasswordDTO.getCurrentPassword(), user.getPassword())).thenReturn(true);

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> userService.changePassword(userId, changePasswordDTO));
        
        assertEquals("Nova senha e confirmação não coincidem", exception.getMessage());
        
        verify(userRepository).findById(userId);
        verify(passwordEncoder).matches(changePasswordDTO.getCurrentPassword(), user.getPassword());
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve desabilitar usuário com sucesso")
    void shouldDisableUserSuccessfully() {
        // Given
        Long userId = 1L;
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        assertDoesNotThrow(() -> userService.disableUser(userId));

        // Then
        assertFalse(user.isEnabled());
        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve habilitar usuário com sucesso")
    void shouldEnableUserSuccessfully() {
        // Given
        Long userId = 1L;
        user.setEnabled(false); // Usuário inicialmente desabilitado
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenReturn(user);

        // When
        assertDoesNotThrow(() -> userService.enableUser(userId));

        // Then
        assertTrue(user.isEnabled());
        verify(userRepository).findById(userId);
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve deletar usuário com sucesso")
    void shouldDeleteUserSuccessfully() {
        // Given
        Long userId = 1L;
        when(userRepository.existsById(userId)).thenReturn(true);

        // When
        assertDoesNotThrow(() -> userService.deleteUser(userId));

        // Then
        verify(userRepository).existsById(userId);
        verify(userRepository).deleteById(userId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar usuário inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        // Given
        Long userId = 999L;
        when(userRepository.existsById(userId)).thenReturn(false);

        // When & Then
        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class, 
            () -> userService.deleteUser(userId));
        
        assertEquals("Usuário não encontrado com ID: " + userId, exception.getMessage());
        
        verify(userRepository).existsById(userId);
        verify(userRepository, never()).deleteById(any());
    }
}

