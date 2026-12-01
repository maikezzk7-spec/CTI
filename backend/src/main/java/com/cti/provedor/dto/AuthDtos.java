package com.cti.provedor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AuthDtos {

    private AuthDtos() {}

    // ======================================================
    // CADASTRO DE USUÁRIO
    // ======================================================

    public record CadastroRequest(

        @NotBlank(message = "Informe o nome")
        @Size(
            max = 120,
            message = "Máximo de 120 caracteres"
        )
        String nome,

        @NotBlank(message = "Informe o e-mail")
        @Email(message = "E-mail inválido")
        @Size(
            max = 160,
            message = "Máximo de 160 caracteres"
        )
        String email,

        @NotBlank(message = "Informe a senha")
        @Size(
            min = 8,
            max = 72,
            message = "A senha deve ter de 8 a 72 caracteres"
        )
        @Pattern(
            regexp = "^(?=.*[A-Za-z])(?=.*\\d).{8,72}$",
            message = "A senha deve conter letras e números"
        )
        String senha,

        @Size(
            max = 30,
            message = "Máximo de 30 caracteres"
        )
        String matricula,

        @Size(
            max = 60,
            message = "Máximo de 60 caracteres"
        )
        String turma

    ) {}

    // ======================================================
    // AUTENTICAÇÃO
    // ======================================================

    public record LoginRequest(

        @NotBlank(message = "Informe o e-mail")
        @Email(message = "E-mail inválido")
        @Size(
            max = 160,
            message = "Máximo de 160 caracteres"
        )
        String email,

        @NotBlank(message = "Informe a senha")
        @Size(
            max = 72,
            message = "E-mail ou senha inválidos"
        )
        String senha

    ) {}

    // ======================================================
    // RESPOSTA DA AUTENTICAÇÃO
    // ======================================================

    // O JWT não é devolvido ao navegador em JSON.
    // A autenticação utiliza o cookie HttpOnly.

    public record LoginResponse(

        long expiraEmSegundos,
        UsuarioDto usuario

    ) {}

    // ======================================================
    // RESPOSTAS PADRONIZADAS
    // ======================================================

    public record MensagemResponse(

        String mensagem

    ) {}
}