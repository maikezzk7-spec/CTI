package com.cti.provedor.service;

import com.cti.provedor.config.JwtService;
import com.cti.provedor.repository.TokenRevogadoRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RevogacaoTokenServiceTest {

    @Mock
    private TokenRevogadoRepository repository;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private RevogacaoTokenService service;

    // ======================================================
    // TESTE 1 - TOKEN INVÁLIDO
    // ======================================================

    @Test
    void deveConsiderarRevogadoQuandoTokenForInvalido() {

        String token = "jwt-invalido";

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.empty());

        assertTrue(
            service.estaRevogado(token)
        );

        verify(jwtService).dadosDoToken(token);

        verifyNoInteractions(repository);
    }

    // ======================================================
    // TESTE 2 - TOKEN NÃO REVOGADO
    // ======================================================

    @Test
    void devePermitirTokenValidoNaoRevogado() {

        String token = "jwt-valido";
        String jti = "123e4567-e89b-42d3-a456-426614174000";

        JwtService.DadosToken dados =
            new JwtService.DadosToken(
                jti,
                "admin@cti.com",
                Instant.now().plusSeconds(3600)
            );

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.of(dados));

        when(repository.existsById(jti))
            .thenReturn(false);

        assertFalse(
            service.estaRevogado(token)
        );

        verify(repository).existsById(jti);
    }

    // ======================================================
    // TESTE 3 - TOKEN REVOGADO
    // ======================================================

    @Test
    void deveBloquearTokenValidoJaRevogado() {

        String token = "jwt-revogado";
        String jti = "123e4567-e89b-42d3-a456-426614174001";

        JwtService.DadosToken dados =
            new JwtService.DadosToken(
                jti,
                "admin@cti.com",
                Instant.now().plusSeconds(3600)
            );

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.of(dados));

        when(repository.existsById(jti))
            .thenReturn(true);

        assertTrue(
            service.estaRevogado(token)
        );

        verify(repository).existsById(jti);
    }

    // ======================================================
    // TESTE 4 - REVOGAÇÃO DE TOKEN VÁLIDO
    // ======================================================

    @Test
    void deveSalvarRevogacaoDeTokenValido() {

        String token = "jwt-para-revogacao";
        String jti = "123e4567-e89b-42d3-a456-426614174002";

        Instant expiracao =
            Instant.now().plusSeconds(3600);

        JwtService.DadosToken dados =
            new JwtService.DadosToken(
                jti,
                "admin@cti.com",
                expiracao
            );

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.of(dados));

        service.revogar(token);

        verify(repository).inserirSeAusente(
            jti,
            expiracao
        );

        verify(repository, never())
            .existsById(anyString());
    }

    // ======================================================
    // TESTE 5 - REVOGAÇÃO INVÁLIDA
    // ======================================================

    @Test
    void deveRejeitarRevogacaoDeTokenInvalido() {

        String token = "jwt-invalido";

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.empty());

        IllegalArgumentException erro =
            assertThrows(
                IllegalArgumentException.class,
                () -> service.revogar(token)
            );

        assertEquals(
            "Token inválido.",
            erro.getMessage()
        );

        verifyNoInteractions(repository);
    }

    // ======================================================
    // TESTE 6 - TOKEN EXPIRADO
    // ======================================================

    @Test
    void naoDeveSalvarRevogacaoDeTokenExpirado() {

        String token = "jwt-expirado";
        String jti = "123e4567-e89b-42d3-a456-426614174003";

        JwtService.DadosToken dados =
            new JwtService.DadosToken(
                jti,
                "admin@cti.com",
                Instant.now().minusSeconds(3600)
            );

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.of(dados));

        service.revogar(token);

        verifyNoInteractions(repository);
    }

    // ======================================================
    // TESTE 7 - LIMPEZA AUTOMÁTICA
    // ======================================================

    @Test
    void deveExecutarLimpezaDeTokensExpirados() {

        when(repository.removerTokensExpirados(
            any(Instant.class)
        )).thenReturn(2);

        service.limparTokensExpirados();

        verify(repository).removerTokensExpirados(
            any(Instant.class)
        );

        verifyNoInteractions(jwtService);
    }

    // ======================================================
    // TESTE 8 - REVOGAÇÃO REPETIDA
    // ======================================================

    @Test
    void deveAceitarRevogacaoRepetidaSemErro() {

        String token = "jwt-repetido";
        String jti = "123e4567-e89b-42d3-a456-426614174004";

        Instant expiracao =
            Instant.now().plusSeconds(3600);

        JwtService.DadosToken dados =
            new JwtService.DadosToken(
                jti,
                "admin@cti.com",
                expiracao
            );

        when(jwtService.dadosDoToken(token))
            .thenReturn(Optional.of(dados));

        when(repository.inserirSeAusente(
            jti,
            expiracao
        )).thenReturn(1, 0);

        assertDoesNotThrow(
            () -> service.revogar(token)
        );

        assertDoesNotThrow(
            () -> service.revogar(token)
        );

        verify(repository, times(2))
            .inserirSeAusente(
                jti,
                expiracao
            );
    }
}