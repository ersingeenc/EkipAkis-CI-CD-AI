package com.ekipakis.auth.service;

import com.ekipakis.auth.dto.AuthResponse;
import com.ekipakis.auth.dto.LoginRequest;
import com.ekipakis.auth.dto.RegisterRequest;
import com.ekipakis.auth.dto.RegisterResponse;
import com.ekipakis.auth.entity.Role;
import com.ekipakis.auth.entity.User;
import com.ekipakis.auth.exception.AuthenticationException;
import com.ekipakis.auth.exception.BusinessException;
import com.ekipakis.auth.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void yeniKullaniciKaydedilir() {
        RegisterRequest request = new RegisterRequest();
        request.setName("Test Kullanıcı");
        request.setEmail("test@example.com");
        request.setPassword("sifre123");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setName("Test Kullanıcı");
        savedUser.setEmail("test@example.com");
        savedUser.setRole(Role.UYE);

        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordEncoder.encode("sifre123")).thenReturn("sifreli-deger");
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        RegisterResponse result = authService.register(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User kaydedilenKullanici = userCaptor.getValue();

        assertEquals("sifreli-deger", kaydedilenKullanici.getPassword());
        assertEquals(Role.UYE, kaydedilenKullanici.getRole());
        assertEquals(1L, result.getId());
    }

    @Test
    void kayitliEpostaTekrarKullanilamaz() {
        RegisterRequest request = new RegisterRequest();
        request.setEmail("test@example.com");
        when(userRepository.existsByEmail("test@example.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> authService.register(request));

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(passwordEncoder);
    }

    @Test
    void dogruBilgilerleGirisYapilir() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("sifre123");

        User user = new User();
        user.setId(1L);
        user.setName("Test Kullanıcı");
        user.setEmail("test@example.com");
        user.setPassword("sifreli-deger");
        user.setRole(Role.UYE);

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("sifre123", "sifreli-deger")).thenReturn(true);
        when(jwtService.generateToken(1L, "test@example.com", "UYE")).thenReturn("ornek-token");

        AuthResponse result = authService.login(request);

        assertEquals("ornek-token", result.getToken());
        assertEquals("UYE", result.getRole());
    }

    @Test
    void yanlisSifreyleGirisYapilamaz() {
        LoginRequest request = new LoginRequest();
        request.setEmail("test@example.com");
        request.setPassword("yanlis-sifre");

        User user = new User();
        user.setPassword("sifreli-deger");

        when(userRepository.findByEmail("test@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("yanlis-sifre", "sifreli-deger")).thenReturn(false);

        assertThrows(AuthenticationException.class, () -> authService.login(request));
        verifyNoInteractions(jwtService);
    }

    @Test
    void bulunmayanKullaniciGirisYapamaz() {
        LoginRequest request = new LoginRequest();
        request.setEmail("yok@example.com");
        when(userRepository.findByEmail("yok@example.com")).thenReturn(Optional.empty());

        assertThrows(AuthenticationException.class, () -> authService.login(request));
        verifyNoInteractions(passwordEncoder, jwtService);
    }
}
