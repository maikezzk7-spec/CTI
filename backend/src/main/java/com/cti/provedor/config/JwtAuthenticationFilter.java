package com.cti.provedor.config;

import com.cti.provedor.model.StatusUsuario;
import com.cti.provedor.model.Usuario;
import com.cti.provedor.repository.UsuarioRepository;
import com.cti.provedor.service.RevogacaoTokenService;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.web.filter.OncePerRequestFilter;

public class JwtAuthenticationFilter
        extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;
    private final RevogacaoTokenService revogacao;

    public JwtAuthenticationFilter(
            JwtService jwtService,
            UsuarioDetailsService detailsService,
            UsuarioRepository usuarioRepository,
            RevogacaoTokenService revogacao) {

        this.jwtService = jwtService;
        this.usuarioRepository = usuarioRepository;
        this.revogacao = revogacao;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        if (SecurityContextHolder.getContext()
                .getAuthentication() == null) {

            String token = extrairTokenCookie(request);

            if (token != null) {
                autenticarToken(token, request);
            }
        }

        chain.doFilter(request, response);
    }

    private String extrairTokenCookie(
            HttpServletRequest request) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        String tokenEncontrado = null;

        for (Cookie cookie : cookies) {

            if (AuthCookieService.NOME_COOKIE.equals(
                    cookie.getName())) {

                String valor = cookie.getValue();

                if (valor == null
                        || valor.isBlank()
                        || valor.length() > 4096
                        || tokenEncontrado != null) {

                    return null;
                }

                tokenEncontrado = valor;
            }
        }

        return tokenEncontrado;
    }

    private void autenticarToken(
            String token,
            HttpServletRequest request) {

        jwtService.emailDoToken(token)
            .ifPresent(email -> {

                if (revogacao.estaRevogado(token)) {
                    return;
                }

                Usuario usuario = usuarioRepository
                    .findByEmailIgnoreCase(email)
                    .orElse(null);

                if (usuario == null
                        || usuario.getPerfil() == null
                        || usuario.getEmail() == null
                        || usuario.getVersaoSessao() == null
                        || usuario.getStatus()
                            != StatusUsuario.APROVADO) {

                    return;
                }

                if (!jwtService.versaoSessaoValida(
                        token,
                        usuario.getVersaoSessao())) {

                    return;
                }

                var autoridades = List.of(
                    new SimpleGrantedAuthority(
                        "ROLE_" + usuario.getPerfil().name()
                    )
                );

                var autenticacao =
                    new UsernamePasswordAuthenticationToken(
                        usuario.getEmail(),
                        null,
                        autoridades
                    );

                autenticacao.setDetails(
                    new WebAuthenticationDetailsSource()
                        .buildDetails(request)
                );

                var contexto =
                    SecurityContextHolder.createEmptyContext();

                contexto.setAuthentication(autenticacao);

                SecurityContextHolder.setContext(contexto);
            });
    }
}