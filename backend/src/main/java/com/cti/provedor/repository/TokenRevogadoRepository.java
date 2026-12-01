package com.cti.provedor.repository;

import com.cti.provedor.model.TokenRevogado;

import java.time.Instant;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface TokenRevogadoRepository
        extends JpaRepository<TokenRevogado, String> {

    // ======================================================
    // REVOGAÇÃO ATÔMICA
    // ======================================================

    @Modifying
    @Query(
        value = """
            INSERT INTO token_revogado (
                jti,
                expira_em
            )
            VALUES (
                :jti,
                :expiraEm
            )
            ON CONFLICT (jti) DO NOTHING
            """,
        nativeQuery = true
    )
    int inserirSeAusente(
        @Param("jti") String jti,
        @Param("expiraEm") Instant expiraEm
    );

    // ======================================================
    // LIMPEZA DE TOKENS EXPIRADOS
    // ======================================================

    @Modifying
    @Query("""
        DELETE FROM TokenRevogado t
        WHERE t.expiraEm <= :agora
        """)
    int removerTokensExpirados(
        @Param("agora") Instant agora
    );
}