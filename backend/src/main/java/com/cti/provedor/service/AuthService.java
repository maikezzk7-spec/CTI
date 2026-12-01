package com.cti.provedor.service;

import com.cti.provedor.config.ApiException;
import com.cti.provedor.config.JwtService;
import com.cti.provedor.dto.UsuarioDto;
import com.cti.provedor.dto.AuthDtos.*;
import com.cti.provedor.model.PerfilUsuario;
import com.cti.provedor.model.StatusUsuario;
import com.cti.provedor.model.Usuario;
import com.cti.provedor.repository.UsuarioRepository;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private static final int LIMITE_BYTES_SENHA = 72;

    private final UsuarioRepository repo;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    // Hash auxiliar para reduzir diferenças de tempo
    // entre usuários existentes e inexistentes.
    private final String hashAuxiliar;

    public AuthService(
            UsuarioRepository repo,
            PasswordEncoder encoder,
            JwtService jwt) {

        this.repo = repo;
        this.encoder = encoder;
        this.jwt = jwt;

        this.hashAuxiliar = encoder.encode(
            UUID.randomUUID().toString()
        );
    }

    // ======================================================
    // CADASTRO
    // ======================================================

    @Transactional
    public MensagemResponse cadastrar(CadastroRequest req) {

        String email = normalizarEmail(req.email());

        validarTamanhoSenha(req.senha());

        if (repo.existsByEmailIgnoreCase(email)) {
            throw new ApiException(
                HttpStatus.CONFLICT,
                "Já existe um cadastro com este e-mail."
            );
        }

        Usuario usuario = new Usuario();

        usuario.setNome(req.nome().trim());
        usuario.setEmail(email);

        usuario.setSenhaHash(
            encoder.encode(req.senha())
        );

        usuario.setMatricula(
            vazioParaNulo(req.matricula())
        );

        usuario.setTurma(
            vazioParaNulo(req.turma())
        );

        // Todo cadastro público começa como usuário comum.
        usuario.setPerfil(PerfilUsuario.USER);

        // O acesso depende da aprovação administrativa.
        usuario.setStatus(StatusUsuario.PENDENTE);

        usuario.setCriadoEm(Datas.agoraUtc());
        usuario.setVersaoSessao(0L);

        repo.save(usuario);

        return new MensagemResponse(
            "Cadastro recebido! Você poderá entrar assim que "
            + "o administrador liberar o seu acesso."
        );
    }

    // ======================================================
    // RESULTADO INTERNO DA AUTENTICAÇÃO
    // ======================================================

    public record LoginAutenticado(
        String token,
        long expiracaoSegundos,
        UsuarioDto usuario
    ) {}

    // ======================================================
    // LOGIN
    // ======================================================

    @Transactional(readOnly = true)
    public LoginAutenticado entrar(LoginRequest req) {

        String email = normalizarEmail(req.email());
        String senha = req.senha();

        // Evita enviar senhas inválidas ao BCrypt.
        if (senha == null
                || senha.isBlank()
                || senha.getBytes(
                    StandardCharsets.UTF_8
                ).length > LIMITE_BYTES_SENHA) {

            throw credenciaisInvalidas();
        }

        Usuario usuario = repo
            .findByEmailIgnoreCase(email)
            .orElse(null);

        // Executa a verificação BCrypt mesmo quando
        // o usuário não existe.
        String hash = usuario == null
            ? hashAuxiliar
            : usuario.getSenhaHash();

        boolean senhaValida = encoder.matches(
            senha,
            hash
        );

        if (usuario == null || !senhaValida) {
            throw credenciaisInvalidas();
        }

        // Verifica o status somente após validar a senha.
        if (usuario.getStatus() == StatusUsuario.PENDENTE) {
            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Seu cadastro ainda aguarda a liberação do administrador."
            );
        }

        if (usuario.getStatus() == StatusUsuario.BLOQUEADO) {
            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Seu acesso está bloqueado. Fale com o administrador."
            );
        }

        if (usuario.getStatus() != StatusUsuario.APROVADO) {
            throw new ApiException(
                HttpStatus.FORBIDDEN,
                "Sua conta não está autorizada."
            );
        }

        // O token será enviado pelo AuthController
        // através do cookie de autenticação.
        return new LoginAutenticado(
            jwt.gerar(usuario),
            jwt.getExpiracaoSegundos(),
            UsuarioDto.de(usuario)
        );
    }

    // ======================================================
    // VALIDAÇÕES E MÉTODOS AUXILIARES
    // ======================================================

    private static ApiException credenciaisInvalidas() {

        return new ApiException(
            HttpStatus.UNAUTHORIZED,
            "E-mail ou senha inválidos."
        );
    }

    private static void validarTamanhoSenha(String senha) {

        if (senha == null || senha.isBlank()) {
            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "Informe uma senha válida."
            );
        }

        if (senha.getBytes(
                StandardCharsets.UTF_8
            ).length > LIMITE_BYTES_SENHA) {

            throw new ApiException(
                HttpStatus.BAD_REQUEST,
                "A senha é longa demais (limite do BCrypt: 72 bytes)."
            );
        }
    }

    private static String normalizarEmail(String email) {

        return email == null
            ? ""
            : email.trim().toLowerCase(Locale.ROOT);
    }

    private static String vazioParaNulo(String valor) {

        return valor == null || valor.isBlank()
            ? null
            : valor.trim();
    }
}