package com.fran.users_service.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.fran.users_service.app.dtos.AuthResponseDto;
import com.fran.users_service.app.dtos.LoginRequestDto;
import com.fran.users_service.app.dtos.RegisterRequestDto;
import com.fran.users_service.app.dtos.UpdateUserDTO;
import com.fran.users_service.app.dtos.UserDTO;
import com.fran.users_service.app.models.User;
import com.fran.users_service.app.repositories.IUserRepository;
import com.fran.users_service.app.services.JwtService;
import com.fran.users_service.app.services.UserService;

@ExtendWith(MockitoExtension.class)
class UsersServiceApplicationTests {

	@Mock
	private IUserRepository repository;

	@Mock
	private PasswordEncoder passwordEncoder;

	@Mock
	private JwtService jwtService;

	@InjectMocks
	private UserService userService;

	private User testUser;
	private final String ENCODE_PASS = "encodeHash1234";

	@BeforeEach
	void setUp() {
		testUser = new User();
		testUser.setId(1L);
		testUser.setName("Fran");
		testUser.setEmail("test@fran.com");
		testUser.setPhone("123456789");
		testUser.setPassword(ENCODE_PASS);
		testUser.setRol("USER");
	}

	@Test
	void register_ShouldCreateAndReturnToken_OnSucces() {
		RegisterRequestDto request = new RegisterRequestDto("New User", "new@test.com", "6546456456546",
				"plain_test_password");

		when(repository.existsByEmail(request.email())).thenReturn(false);
		when(passwordEncoder.encode(request.password())).thenReturn(ENCODE_PASS);
		when(repository.save(any(User.class))).thenReturn(testUser);
		when(jwtService.generateToken(testUser.getEmail(), testUser.getRol())).thenReturn("mock_jwt_token");

		AuthResponseDto response = userService.register(request);

		assertNotNull(response.token());
		assertEquals("mock_jwt_token", response.token());

		verify(repository, times(1)).existsByEmail("new@test.com");
		verify(passwordEncoder, times(1)).encode("plain_test_password");
		verify(repository, times(1)).save(any(User.class));
	}

	@Test
	void register_ShouldThrowException_WhenEmailExist() {
		RegisterRequestDto request = new RegisterRequestDto("Existing", "test@fran.com", "123", "password");
		when(repository.existsByEmail(request.email())).thenReturn(true);

		RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.register(request));
		assertEquals("El email ya esta en uso", exception.getMessage());
		verify(repository, never()).save(any(User.class));
	}

	@Test
	void login_ShouldReturnAuthResponse_WhenCredentialsAreCorrect() {
		// ARRANGE
		LoginRequestDto request = new LoginRequestDto("test@fran.com", "plain_password");

		when(repository.findByEmail(request.email())).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches(request.password(), testUser.getPassword())).thenReturn(true);
		when(jwtService.generateToken(testUser.getEmail(), testUser.getRol())).thenReturn("auth_token_ok");

		// ACT
		AuthResponseDto response = userService.login(request);

		// ASSERT
		assertEquals("auth_token_ok", response.token());
		verify(passwordEncoder, times(1)).matches("plain_password", ENCODE_PASS);
		verify(jwtService, times(1)).generateToken(testUser.getEmail(), testUser.getRol());
	}

	@Test
	void login_ShouldThrowException_WhenUserNotFound() {
		// ARRANGE
		LoginRequestDto request = new LoginRequestDto("unknown@test.com", "pass");
		when(repository.findByEmail(request.email())).thenReturn(Optional.empty());

		// ACT & ASSERT
		RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.login(request));
		assertEquals("Usuario no encontrado", exception.getMessage());
		verify(passwordEncoder, never()).matches(anyString(), anyString());
	}

	@Test
	void login_ShouldThrowException_WhenPasswordMismatch() {
		// ARRANGE
		LoginRequestDto request = new LoginRequestDto("test@fran.com", "wrong_password");

		when(repository.findByEmail(request.email())).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches(request.password(), testUser.getPassword())).thenReturn(false);

		// ACT & ASSERT
		RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.login(request));
		assertEquals("Usuario o contraseña incorrectos", exception.getMessage());
		verify(jwtService, never()).generateToken(anyString(), anyString());
	}

	// --- PRUEBAS DE OBTENCIÓN DE PERFIL ---
	@Test
	void getProfileByEmail_ShouldReturnUserDTO() {
		// ARRANGE
		UserDTO userDTO = new UserDTO(1L, "Test Fran", "test@fran.com", "123456789");
		when(repository.findUserDTOByEmail("test@fran.com")).thenReturn(Optional.of(userDTO));

		// ACT
		UserDTO result = userService.getProfileByEmail("test@fran.com");

		// ASSERT
		assertEquals("Test Fran", result.getName());
		assertEquals(1L, result.getId());
		verify(repository, times(1)).findUserDTOByEmail("test@fran.com");
	}

	// --- PRUEBAS DE ELIMINACIÓN (deleteUser) ---
	@Test
	void deleteUser_ShouldCallDelete_WhenUserExists() {
		// ARRANGE
		when(repository.findById(1L)).thenReturn(Optional.of(testUser));

		// ACT
		userService.deleteUser(1L);

		// ASSERT
		verify(repository, times(1)).findById(1L);
		verify(repository, times(1)).delete(testUser);
	}

	@Test
	void deleteUser_ShouldThrowException_WhenUserDoesNotExist() {
		// ARRANGE
		when(repository.findById(99L)).thenReturn(Optional.empty());

		// ACT & ASSERT
		RuntimeException exception = assertThrows(RuntimeException.class, () -> userService.deleteUser(99L));
		assertEquals("El user no existe", exception.getMessage());
		verify(repository, never()).delete(any(User.class));
	}

	// --- PRUEBAS DE ACTUALIZACIÓN DE PERFIL DE USUARIO (updateUserProfile) ---
	@Test
	void updateUserProfile_ShouldUpdateOnlyName() {
		// ARRANGE
		UpdateUserDTO updateDto = new UpdateUserDTO();
		updateDto.setName("New Name Only");

		when(repository.findById(1L)).thenReturn(Optional.of(testUser));
		when(repository.save(any(User.class))).thenReturn(testUser);

		// ACT
		User result = userService.updateUserProfile(1L, updateDto);

		// ASSERT
		assertEquals("New Name Only", result.getName());
		assertEquals(ENCODE_PASS, result.getPassword()); // Contraseña no debe cambiar
		verify(passwordEncoder, never()).matches(anyString(), anyString());
		verify(repository, times(1)).save(testUser);
	}

	@Test
	void updateUserProfile_ShouldUpdatePassword_WhenMatchIsCorrect() {
		// ARRANGE
		UpdateUserDTO updateDto = new UpdateUserDTO();
		updateDto.setCurrentPassword("currentPlainPass");
		updateDto.setNewPassword("newPlainPass");
		final String NEW_ENCODED_PASS = "newEncodedHash999";

		when(repository.findById(1L)).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches("currentPlainPass", ENCODE_PASS)).thenReturn(true);
		when(passwordEncoder.encode("newPlainPass")).thenReturn(NEW_ENCODED_PASS);
		when(repository.save(any(User.class))).thenReturn(testUser);

		// ACT
		User result = userService.updateUserProfile(1L, updateDto);

		// ASSERT
		assertEquals(NEW_ENCODED_PASS, result.getPassword());
		verify(passwordEncoder, times(1)).matches("currentPlainPass", ENCODE_PASS);
		verify(passwordEncoder, times(1)).encode("newPlainPass");
		verify(repository, times(1)).save(testUser);
	}

	@Test
	void updateUserProfile_ShouldThrowException_WhenCurrentPasswordMismatch() {
		// ARRANGE
		UpdateUserDTO updateDto = new UpdateUserDTO();
		updateDto.setCurrentPassword("wrongPass");
		updateDto.setNewPassword("newPass");

		when(repository.findById(1L)).thenReturn(Optional.of(testUser));
		when(passwordEncoder.matches("wrongPass", ENCODE_PASS)).thenReturn(false);

		// ACT & ASSERT
		RuntimeException exception = assertThrows(RuntimeException.class,
				() -> userService.updateUserProfile(1L, updateDto));

		assertEquals("La contraseña actual es incorrecta o esta vacia", exception.getMessage());
		verify(passwordEncoder, never()).encode(anyString());
		verify(repository, never()).save(any(User.class));
	}

	// --- PRUEBAS VARIAS ---
	@Test
	void findAll_ShouldReturnListOfUsers() {
		// ARRANGE
		List<User> expectedUsers = Arrays.asList(testUser, new User());
		when(repository.findAll()).thenReturn(expectedUsers);

		// ACT
		List<User> result = userService.findAll();

		// ASSERT
		assertEquals(2, result.size());
		verify(repository, times(1)).findAll();
	}

}
