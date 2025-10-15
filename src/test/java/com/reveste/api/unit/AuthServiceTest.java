package com.reveste.api.unit;

import com.reveste.api.dto.AuthDTO;
import com.reveste.api.dto.UserDTO;
import com.reveste.api.entity.User;
import com.reveste.api.exception.BusinessException;
import com.reveste.api.repository.UserRepository;
import com.reveste.api.security.JwtUtil;
import com.reveste.api.service.AuthService;
import com.reveste.api.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Date;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para AuthService.
 * Testa a lógica de autenticação e autorização isoladamente.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("AuthService - Testes Unitários")
class AuthServiceTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtil jwtUtil;

    @Mock
    private ModelMapper modelMapper;

    @Mock
    private UserService userService;

    @Mock
    private Authentication authentication;

    @InjectMocks
    private AuthService authService;

    private User user;
    private UserDTO userDTO;
    private AuthDTO.LoginRequest loginRequest;
    private AuthDTO.RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {
        // Configura propriedade JWT expiration
        ReflectionTestUtils.setField(authService, "jwtExpiration", 86400000L);

        // Setup de dados de teste
        user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPassword("encodedPassword");
        user.setFullName("Test User");
        user.setRole(User.Role.USER);
        user.setEnabled(true);

        userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setUsername("testuser");
        userDTO.setEmail("test@example.com");
        userDTO.setFullName("Test User");
        userDTO.setRole(User.Role.USER);
        userDTO.setEnabled(true);

        loginRequest = new AuthDTO.LoginRequest();
        loginRequest.setIdentifier("testuser");
        loginRequest.setPassword("password123");

        registerRequest = new AuthDTO.RegisterRequest();
        registerRequest.setUsername("newuser");
        registerRequest.setEmail("newuser@example.com");
        registerRequest.setPassword("password123");
        registerRequest.setFullName("New User");
        registerRequest.setRole(User.Role.USER);
    }

    @Test
    @DisplayName("Deve fazer login com sucesso usando username")
    void shouldLoginSuccessfullyWithUsername() {
        // Given
        String token = "jwt.token.here";
        when(userRepository.findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier()))
                .thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);
        when(jwtUtil.generateToken(user)).thenReturn(token);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        AuthDTO.LoginResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals(token, response.getToken());
        assertEquals("Bearer", response.getType());
        assertEquals(userDTO.getUsername(), response.getUser().getUsername());
        assertEquals(86400000L, response.getExpiresIn());

        verify(userRepository).findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil).generateToken(user);
    }

    @Test
    @DisplayName("Deve fazer login com sucesso usando email")
    void shouldLoginSuccessfullyWithEmail() {
        // Given
        loginRequest.setIdentifier("test@example.com");
        String token = "jwt.token.here";
        
        when(userRepository.findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier()))
                .thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(user);
        when(jwtUtil.generateToken(user)).thenReturn(token);
        when(modelMapper.map(user, UserDTO.class)).thenReturn(userDTO);

        // When
        AuthDTO.LoginResponse response = authService.login(loginRequest);

        // Then
        assertNotNull(response);
        assertEquals(token, response.getToken());
        assertEquals(userDTO.getEmail(), response.getUser().getEmail());

        verify(userRepository).findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier());
    }

    @Test
    @DisplayName("Deve lançar exceção ao fazer login com usuário inexistente")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userRepository.findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier()))
                .thenReturn(Optional.empty());

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginRequest));
        
        assertEquals("Usuário não encontrado", exception.getMessage());
        
        verify(userRepository).findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier());
        verify(authenticationManager, never()).authenticate(any());
    }

    @Test
    @DisplayName("Deve lançar exceção ao fazer login com credenciais inválidas")
    void shouldThrowExceptionWhenBadCredentials() {
        // Given
        when(userRepository.findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier()))
                .thenReturn(Optional.of(user));
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.login(loginRequest));
        
        assertEquals("Credenciais inválidas", exception.getMessage());
        
        verify(userRepository).findByUsernameOrEmailIgnoreCase(loginRequest.getIdentifier());
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    @DisplayName("Deve registrar usuário com sucesso")
    void shouldRegisterUserSuccessfully() {
        // Given
        UserDTO.CreateUserDTO createUserDTO = new UserDTO.CreateUserDTO();
        when(modelMapper.map(registerRequest, UserDTO.CreateUserDTO.class)).thenReturn(createUserDTO);
        when(userService.createUser(createUserDTO)).thenReturn(userDTO);

        // When
        AuthDTO.RegisterResponse response = authService.register(registerRequest);

        // Then
        assertNotNull(response);
        assertEquals("Usuário registrado com sucesso", response.getMessage());
        assertEquals(userDTO.getUsername(), response.getUser().getUsername());

        verify(modelMapper).map(registerRequest, UserDTO.CreateUserDTO.class);
        verify(userService).createUser(createUserDTO);
    }

    @Test
    @DisplayName("Deve propagar exceção de negócio ao registrar usuário")
    void shouldPropagateBusinessExceptionWhenRegisteringUser() {
        // Given
        UserDTO.CreateUserDTO createUserDTO = new UserDTO.CreateUserDTO();
        when(modelMapper.map(registerRequest, UserDTO.CreateUserDTO.class)).thenReturn(createUserDTO);
        when(userService.createUser(createUserDTO)).thenThrow(new BusinessException("Username já existe"));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.register(registerRequest));
        
        assertEquals("Username já existe", exception.getMessage());
        
        verify(userService).createUser(createUserDTO);
    }

    @Test
    @DisplayName("Deve validar token com sucesso")
    void shouldValidateTokenSuccessfully() {
        // Given
        String token = "valid.jwt.token";
        String username = "testuser";
        Date expirationDate = new Date(System.currentTimeMillis() + 3600000); // 1 hora
        
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractUsername(token)).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(jwtUtil.extractExpiration(token)).thenReturn(expirationDate);

        // When
        AuthDTO.TokenValidationResponse response = authService.validateToken(token);

        // Then
        assertNotNull(response);
        assertTrue(response.isValid());
        assertEquals(username, response.getUsername());
        assertTrue(response.getExpiresIn() > 0);

        verify(jwtUtil).isTokenValid(token);
        verify(jwtUtil).extractUsername(token);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Deve retornar token inválido quando token está expirado")
    void shouldReturnInvalidWhenTokenExpired() {
        // Given
        String token = "expired.jwt.token";
        when(jwtUtil.isTokenValid(token)).thenReturn(false);

        // When
        AuthDTO.TokenValidationResponse response = authService.validateToken(token);

        // Then
        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals("Token inválido ou expirado", response.getMessage());

        verify(jwtUtil).isTokenValid(token);
        verify(jwtUtil, never()).extractUsername(any());
    }

    @Test
    @DisplayName("Deve retornar inválido quando usuário está desabilitado")
    void shouldReturnInvalidWhenUserDisabled() {
        // Given
        String token = "valid.jwt.token";
        String username = "testuser";
        user.setEnabled(false);
        
        when(jwtUtil.isTokenValid(token)).thenReturn(true);
        when(jwtUtil.extractUsername(token)).thenReturn(username);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When
        AuthDTO.TokenValidationResponse response = authService.validateToken(token);

        // Then
        assertNotNull(response);
        assertFalse(response.isValid());
        assertEquals("Usuário desabilitado", response.getMessage());

        verify(jwtUtil).isTokenValid(token);
        verify(jwtUtil).extractUsername(token);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Deve verificar permissão ADMIN corretamente")
    void shouldCheckAdminPermissionCorrectly() {
        // Given
        String username = "adminuser";
        user.setRole(User.Role.ADMIN);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When
        boolean hasPermission = authService.hasPermission(username, "ADMIN");

        // Then
        assertTrue(hasPermission);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Deve verificar permissão USER corretamente")
    void shouldCheckUserPermissionCorrectly() {
        // Given
        String username = "testuser";
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When
        boolean hasPermission = authService.hasPermission(username, "USER");

        // Then
        assertTrue(hasPermission);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Deve negar permissão para usuário desabilitado")
    void shouldDenyPermissionForDisabledUser() {
        // Given
        String username = "testuser";
        user.setEnabled(false);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When
        boolean hasPermission = authService.hasPermission(username, "USER");

        // Then
        assertFalse(hasPermission);
        verify(userRepository).findByUsername(username);
    }

    @Test
    @DisplayName("Deve gerar token para usuário com sucesso")
    void shouldGenerateTokenForUserSuccessfully() {
        // Given
        String username = "testuser";
        String token = "generated.jwt.token";
        
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));
        when(jwtUtil.generateToken(user)).thenReturn(token);

        // When
        String result = authService.generateTokenForUser(username); // ESTE MÉTODO AGORA EXISTE

        // Then
        assertEquals(token, result);
        verify(userRepository).findByUsername(username);
        verify(jwtUtil).generateToken(user);
    }

    @Test
    @DisplayName("Deve lançar exceção ao gerar token para usuário desabilitado")
    void shouldThrowExceptionWhenGeneratingTokenForDisabledUser() {
        // Given
        String username = "testuser";
        user.setEnabled(false);
        when(userRepository.findByUsername(username)).thenReturn(Optional.of(user));

        // When & Then
        BusinessException exception = assertThrows(BusinessException.class, 
            () -> authService.generateTokenForUser(username)); // ESTE MÉTODO AGORA EXISTE
        
        assertEquals("Usuário desabilitado", exception.getMessage());
        
        verify(userRepository).findByUsername(username);
        verify(jwtUtil, never()).generateToken(any());
    }
}