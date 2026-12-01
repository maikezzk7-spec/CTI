package com.cti.provedor.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import org.springframework.web.filter.OncePerRequestFilter;

public class RateLimitFilter extends OncePerRequestFilter {

    private static final long JANELA_MS =
        Duration.ofMinutes(1).toMillis();

    private static final int MAX_REGISTROS = 10000;

    private final Map<String, Tentativas> registros =
        new HashMap<>();

    private final Map<String, Tentativas> registrosGlobais =
        new HashMap<>();

    private long ultimaLimpeza = 0L;

    private static final class Tentativas {

        private final long inicio;
        private int quantidade;

        private Tentativas(long inicio) {
            this.inicio = inicio;
            this.quantidade = 0;
        }
    }

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        if (!"POST".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String caminho = request.getServletPath();

        return !"/api/auth/login".equals(caminho)
            && !"/api/auth/register".equals(caminho);
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String caminho = request.getServletPath();

        boolean login =
            "/api/auth/login".equals(caminho);

        int limiteIp = login ? 10 : 5;
        int limiteGlobal = login ? 120 : 60;

        // Não confiar diretamente em cabeçalhos
        // X-Forwarded-For enviados pelo cliente.
        String ip = request.getRemoteAddr();

        String chave = caminho + ":" + ip;

        long espera = verificarLimite(
            caminho,
            chave,
            limiteIp,
            limiteGlobal
        );

        if (espera > 0) {

            response.setStatus(429);

            response.setContentType(
                "application/json;charset=UTF-8"
            );

            response.setHeader(
                "Retry-After",
                Long.toString(espera)
            );

            response.setHeader(
                "Cache-Control",
                "no-store"
            );

            response.getWriter().write(
                "{\"erro\":\"Muitas tentativas. "
                + "Aguarde um momento e tente novamente.\"}"
            );

            return;
        }

        chain.doFilter(request, response);
    }

    private synchronized long verificarLimite(
            String caminho,
            String chave,
            int limiteIp,
            int limiteGlobal) {

        long agora = System.currentTimeMillis();

        if (agora - ultimaLimpeza >= JANELA_MS) {

            registros.entrySet().removeIf(
                item -> agora - item.getValue().inicio
                    >= JANELA_MS
            );

            ultimaLimpeza = agora;
        }

        Tentativas global = registrosGlobais.get(caminho);

        if (global == null
                || agora - global.inicio >= JANELA_MS) {

            global = new Tentativas(agora);

            registrosGlobais.put(caminho, global);
        }

        if (global.quantidade >= limiteGlobal) {
            return segundosRestantes(global, agora);
        }

        Tentativas atual = registros.get(chave);

        if (atual == null
                || agora - atual.inicio >= JANELA_MS) {

            if (atual == null
                    && registros.size() >= MAX_REGISTROS) {
                return 60L;
            }

            atual = new Tentativas(agora);

            registros.put(chave, atual);
        }

        if (atual.quantidade >= limiteIp) {
            return segundosRestantes(atual, agora);
        }

        atual.quantidade++;
        global.quantidade++;

        return 0L;
    }

    private long segundosRestantes(
            Tentativas tentativas,
            long agora) {

        long restante = JANELA_MS
            - (agora - tentativas.inicio);

        return Math.max(
            1L,
            (restante + 999L) / 1000L
        );
    }
}