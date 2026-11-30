package com.example.Bookhub_EP3.service;

import com.example.Bookhub_EP3.model.Rol;
import com.example.Bookhub_EP3.model.Usuario;
import com.example.Bookhub_EP3.security.JwtService;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** Pruebas unitarias de generación y verificación de JWT (sin Spring ni base de datos). */
class JwtServiceTest {

    private JwtService jwtService;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(jwtService, "secretKey", "DgXlr+OQSGSBY4/UpAI8OXoszSLWiwLuLvU8wkPRg/Q=");
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 900000L);
        ReflectionTestUtils.setField(jwtService, "refreshExpiration", 604800000L);

        usuario = Usuario.builder()
                .idUsuario(1).nombre("Admin").email("admin@bookhub.cl").clave("hash")
                .rol(Rol.builder().idRol(3).nombre("admin").build())
                .build();
    }

    @Test
    void generateToken_ContieneUsuarioYEsValido() {
        String token = jwtService.generateToken(Map.of("rol", "admin"), usuario);

        assertEquals("admin@bookhub.cl", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, usuario));
        assertFalse(jwtService.isRefreshToken(token));
    }

    @Test
    void generateRefreshToken_EsIdentificadoComoRefresh() {
        String refresh = jwtService.generateRefreshToken(usuario);

        assertTrue(jwtService.isRefreshToken(refresh));
        assertEquals("admin@bookhub.cl", jwtService.extractUsername(refresh));
    }

    @Test
    void tokenExpirado_LanzaExcepcion() {
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", -1000L);
        String token = jwtService.generateToken(usuario);

        assertThrows(JwtException.class, () -> jwtService.extractUsername(token));
    }

    @Test
    void tokenManipulado_LanzaExcepcion() {
        String token = jwtService.generateToken(usuario);
        String manipulado = token.substring(0, token.length() - 2) + "xx";

        assertThrows(JwtException.class, () -> jwtService.extractUsername(manipulado));
    }
}
