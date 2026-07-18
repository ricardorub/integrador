package com.example.peloteros.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.peloteros.dao.UsuarioRepository;
import com.example.peloteros.model.Usuario;

@ExtendWith(MockitoExtension.class)
public class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    private UsuarioService usuarioService;

    @BeforeEach
    void setUp() {
        usuarioService = new UsuarioService(usuarioRepository, passwordEncoder);
    }

    @Test
    void testRegistrarUsuario_Exitoso() {
        // Arrange
        Usuario usuarioInput = new Usuario();
        usuarioInput.setNombre("Carlos Perez");
        usuarioInput.setEmail("carlos@example.com");
        usuarioInput.setPassword("miPassword123");

        Usuario usuarioSaved = new Usuario();
        usuarioSaved.setId(1L);
        usuarioSaved.setNombre("Carlos Perez");
        usuarioSaved.setEmail("carlos@example.com");
        usuarioSaved.setPassword("encodedPassword123");
        usuarioSaved.setRoles("ROLE_USER");

        when(passwordEncoder.encode("miPassword123")).thenReturn("encodedPassword123");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(usuarioSaved);

        // Act
        Usuario resultado = usuarioService.registrarUsuario(usuarioInput);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("encodedPassword123", resultado.getPassword());
        assertEquals("ROLE_USER", resultado.getRoles());
        
        verify(passwordEncoder, times(1)).encode("miPassword123");
        verify(usuarioRepository, times(1)).save(any(Usuario.class));
    }

    @Test
    void testObtenerUsuarioPorEmail_Exitoso() {
        // Arrange
        String email = "carlos@example.com";
        Usuario usuario = new Usuario();
        usuario.setEmail(email);
        usuario.setNombre("Carlos");

        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.of(usuario));

        // Act
        Optional<Usuario> resultadoOpt = usuarioService.obtenerUsuarioPorEmail(email);

        // Assert
        assertTrue(resultadoOpt.isPresent());
        assertEquals("Carlos", resultadoOpt.get().getNombre());
        verify(usuarioRepository, times(1)).findByEmail(email);
    }

    @Test
    void testObtenerUsuarioPorEmail_NoEncontrado() {
        // Arrange
        String email = "inexistente@example.com";
        when(usuarioRepository.findByEmail(email)).thenReturn(Optional.empty());

        // Act
        Optional<Usuario> resultadoOpt = usuarioService.obtenerUsuarioPorEmail(email);

        // Assert
        assertTrue(resultadoOpt.isEmpty());
        verify(usuarioRepository, times(1)).findByEmail(email);
    }
}
