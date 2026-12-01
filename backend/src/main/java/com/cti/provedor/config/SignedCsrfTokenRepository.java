package com.cti.provedor.config;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRepository;
import org.springframework.security.web.csrf.DefaultCsrfToken;
import org.springframework.stereotype.Component;

@Component
public class SignedCsrfTokenRepository
        implements CsrfTokenRepository {

    private static final String CSRF_COOKIE = "XSRF-TOKEN";
    private static final String BIND_COOKIE = "CTI_CSRF_BIND";
    private static final String HEADER = "X-XSRF-TOKEN";

    private static final String ATRIBUTO_NOVO_VINCULO =
        "CTI_NOVO_CSRF_BIND";

    private static final Duration DURACAO_COOKIE =
        Duration.ofHours(8);

    private static final int MAX_CSRF = 256;
    private static final int MAX_VINCULO = 4096;

    private final byte[] chave;
    private final boolean secure;
    private final String sameSite;

    private final SecureRandom random =
        new SecureRandom();

    public SignedCsrfTokenRepository(
            AppProperties props,

            @Value("${app.auth.cookie-secure:false}")
            boolean secure,

            @Value("${app.auth.cookie-same-site:Lax}")
            String sameSite) {

        String segredo = props.jwt().secret();

        if (segredo == null || segredo.isBlank()) {
            throw new IllegalStateException(
                "JWT_SECRET não configurado."
            );
        }

        byte[] segredoBase =
            segredo.getBytes(StandardCharsets.UTF_8);

        if (segredoBase.length < 32) {
            throw new IllegalStateException(
                "JWT_SECRET precisa ter pelo menos 32 bytes."
            );
        }

        // Deriva uma chave exclusiva para o CSRF.
        this.chave = derivarChaveCsrf(segredoBase);

        if (!"Lax".equals(sameSite)
                && !"Strict".equals(sameSite)
                && !"None".equals(sameSite)) {

            throw new IllegalStateException(
                "SameSite deve ser Lax, Strict ou None."
            );
        }

        if ("None".equals(sameSite) && !secure) {
            throw new IllegalStateException(
                "SameSite=None exige cookie Secure."
            );
        }

        this.secure = secure;
        this.sameSite = sameSite;
    }

    // ======================================================
    // GERAÇÃO DO TOKEN
    // ======================================================

    @Override
    public CsrfToken generateToken(
            HttpServletRequest request) {

        String vinculo = obterVinculo(request);

        if (vinculo == null) {

            String novoVinculo = gerarAleatorio();

            request.setAttribute(
                ATRIBUTO_NOVO_VINCULO,
                novoVinculo
            );

            vinculo = "ANON:" + novoVinculo;
        }

        String nonce = gerarAleatorio();

        String assinatura = assinar(
            vinculo,
            nonce
        );

        return criarToken(
            nonce + "." + assinatura
        );
    }

    // ======================================================
    // ARMAZENAMENTO DOS COOKIES
    // ======================================================

    @Override
    public void saveToken(
            CsrfToken csrfToken,
            HttpServletRequest request,
            HttpServletResponse response) {

        response.setHeader(
            HttpHeaders.CACHE_CONTROL,
            "no-store"
        );

        if (csrfToken == null) {

            removerCookie(
                response,
                CSRF_COOKIE,
                "/"
            );

            removerCookie(
                response,
                BIND_COOKIE,
                "/api"
            );

            request.removeAttribute(
                ATRIBUTO_NOVO_VINCULO
            );

            return;
        }

        Object novoVinculo = request.getAttribute(
            ATRIBUTO_NOVO_VINCULO
        );

        if (novoVinculo instanceof String valor) {

            adicionarCookie(
                response,
                BIND_COOKIE,
                valor,
                "/api"
            );
        }

        adicionarCookie(
            response,
            CSRF_COOKIE,
            csrfToken.getToken(),
            "/"
        );
    }

    // ======================================================
    // VALIDAÇÃO DO TOKEN
    // ======================================================

    @Override
    public CsrfToken loadToken(
            HttpServletRequest request) {

        String valor = cookie(
            request,
            CSRF_COOKIE
        );

        String vinculo = obterVinculo(request);

        if (valor == null || vinculo == null) {
            return null;
        }

        if (valor.length() > MAX_CSRF) {
            return null;
        }

        String[] partes = valor.split("\\.", -1);

        if (partes.length != 2
                || !formatoAleatorioValido(partes[0])
                || !formatoAleatorioValido(partes[1])) {

            return null;
        }

        String assinaturaEsperada = assinar(
            vinculo,
            partes[0]
        );

        boolean assinaturaValida =
            MessageDigest.isEqual(
                assinaturaEsperada.getBytes(
                    StandardCharsets.US_ASCII
                ),
                partes[1].getBytes(
                    StandardCharsets.US_ASCII
                )
            );

        if (!assinaturaValida) {
            return null;
        }

        return criarToken(valor);
    }

    private CsrfToken criarToken(String valor) {

        return new DefaultCsrfToken(
            HEADER,
            "_csrf",
            valor
        );
    }

    // ======================================================
    // VÍNCULO DO TOKEN CSRF
    // ======================================================

    private String obterVinculo(
            HttpServletRequest request) {

        String vinculo = cookie(
            request,
            BIND_COOKIE
        );

        if (!formatoAleatorioValido(vinculo)) {
            return null;
        }

        return "ANON:" + vinculo;
    }

    private static boolean formatoAleatorioValido(
            String valor) {

        return valor != null
            && valor.matches("[A-Za-z0-9_-]{43}");
    }

    private String gerarAleatorio() {

        byte[] bytes = new byte[32];

        random.nextBytes(bytes);

        return Base64.getUrlEncoder()
            .withoutPadding()
            .encodeToString(bytes);
    }

    // ======================================================
    // DERIVAÇÃO DA CHAVE CRIPTOGRÁFICA
    // ======================================================

    private static byte[] derivarChaveCsrf(
            byte[] segredoBase) {

        try {

            Mac mac = Mac.getInstance(
                "HmacSHA256"
            );

            mac.init(
                new SecretKeySpec(
                    segredoBase,
                    "HmacSHA256"
                )
            );

            return mac.doFinal(
                "CTI-INSIGHTS:CSRF:V1"
                    .getBytes(StandardCharsets.UTF_8)
            );

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                "Falha ao derivar chave CSRF.",
                e
            );
        }
    }

    // ======================================================
    // ASSINATURA HMAC
    // ======================================================

    private String assinar(
            String vinculo,
            String nonce) {

        try {

            Mac mac = Mac.getInstance(
                "HmacSHA256"
            );

            mac.init(
                new SecretKeySpec(
                    chave,
                    "HmacSHA256"
                )
            );

            byte[] assinatura = mac.doFinal(
                (vinculo + ":" + nonce)
                    .getBytes(StandardCharsets.UTF_8)
            );

            return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(assinatura);

        } catch (GeneralSecurityException e) {

            throw new IllegalStateException(
                "Falha ao gerar assinatura CSRF.",
                e
            );
        }
    }

    // ======================================================
    // LEITURA SEGURA DOS COOKIES
    // ======================================================

    private static String cookie(
            HttpServletRequest request,
            String nome) {

        Cookie[] cookies = request.getCookies();

        if (cookies == null) {
            return null;
        }

        String encontrado = null;

        for (Cookie cookie : cookies) {

            if (nome.equals(cookie.getName())) {

                String valor = cookie.getValue();

                if (valor == null
                        || valor.isBlank()
                        || valor.length() > MAX_VINCULO) {

                    return null;
                }

                // Rejeita cookies duplicados.
                if (encontrado != null) {
                    return null;
                }

                encontrado = valor;
            }
        }

        return encontrado;
    }

    // ======================================================
    // CRIAÇÃO DOS COOKIES
    // ======================================================

    private void adicionarCookie(
            HttpServletResponse response,
            String nome,
            String valor,
            String caminho) {

        ResponseCookie cookie = ResponseCookie
            .from(nome, valor)
            .httpOnly(true)
            .secure(secure)
            .sameSite(sameSite)
            .path(caminho)
            .maxAge(DURACAO_COOKIE)
            .build();

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie.toString()
        );
    }

    // ======================================================
    // REMOÇÃO DOS COOKIES
    // ======================================================

    private void removerCookie(
            HttpServletResponse response,
            String nome,
            String caminho) {

        ResponseCookie cookie = ResponseCookie
            .from(nome, "")
            .httpOnly(true)
            .secure(secure)
            .sameSite(sameSite)
            .path(caminho)
            .maxAge(Duration.ZERO)
            .build();

        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie.toString()
        );
    }
}