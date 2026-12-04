package com.cti.provedor.service;

import com.cti.provedor.dto.ClienteDTO;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.cti.provedor.service.Colunas.*;
import static org.junit.jupiter.api.Assertions.*;

class ClienteValidacaoServiceTest {

    private final ClienteValidacaoService service =
            new ClienteValidacaoService();

    // ========================================================
    // DADOS AUXILIARES
    // ========================================================

    private Map<String, String> clienteValido() {

        Map<String, String> campos = new LinkedHashMap<>();

        campos.put(CODIGO, "CTI-001");
        campos.put(NOME, "Empresa Teste");
        campos.put(CONSULTOR, "Ana Souza");
        campos.put(SEGMENTO, "Tecnologia");
        campos.put(NIVEL, "A");
        campos.put(FATURAMENTO, "150000.50");
        campos.put(SERVICOS, "Firewall; Backup");
        campos.put(DATA, "2026-01-15");
        campos.put(CIDADE, "Campinas");
        campos.put(UF, "SP");

        return campos;
    }

    private ClienteValidacaoService.ResultadoLinha validar(
            Map<String, String> campos) {

        return service.validar(
                List.of(new ClienteDTO(2, campos))
        ).get(0);
    }

    private void assertValida(
            ClienteValidacaoService.ResultadoLinha resultado) {

        assertTrue(
                resultado.valida(),
                () -> "Erros encontrados: " + resultado.erros()
        );
    }

    private void assertErro(
            ClienteValidacaoService.ResultadoLinha resultado,
            String campo) {

        assertFalse(resultado.valida());

        assertTrue(
                resultado.erros().stream()
                        .anyMatch(erro -> erro.startsWith(campo + ":")),
                () -> "Erro esperado em " + campo
                        + ". Erros: " + resultado.erros()
        );
    }

    private void assertAviso(
            ClienteValidacaoService.ResultadoLinha resultado,
            String campo) {

        assertValida(resultado);

        assertTrue(
                resultado.avisos().stream()
                        .anyMatch(aviso -> aviso.startsWith(campo + ":")),
                () -> "Aviso esperado em " + campo
                        + ". Avisos: " + resultado.avisos()
        );
    }

    // ========================================================
    // 1. CLIENTE VALIDO
    // ========================================================

    @Test
    void deveAceitarClienteValido() {

        var resultado = validar(clienteValido());

        assertValida(resultado);
        assertEquals(2, resultado.numero());
        assertTrue(resultado.erros().isEmpty());
    }

    // ========================================================
    // 2. NIVEIS DOS CLIENTES
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {"A", "B", "C", "M", "Z"})
    void deveAceitarNiveisValidos(String nivel) {

        var campos = clienteValido();
        campos.put(NIVEL, nivel);

        assertValida(validar(campos));
    }

    @ParameterizedTest
    @ValueSource(strings = {"AA", "1", "AB", "@", ""})
    void deveRejeitarNiveisInvalidos(String nivel) {

        var campos = clienteValido();
        campos.put(NIVEL, nivel);

        assertErro(validar(campos), NIVEL);
    }

    // ========================================================
    // 3. FATURAMENTO
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "150000.50",
            "150.000,50",
            "R$ 150.000,50",
            "150000,50"
    })
    void deveAceitarFormatosMonetarios(String faturamento) {

        var campos = clienteValido();
        campos.put(FATURAMENTO, faturamento);

        var resultado = validar(campos);

        assertValida(resultado);

        assertEquals(
                "150000.50",
                resultado.valores().get(FATURAMENTO)
        );
    }

    @Test
    void deveAceitarFaturamentoZeroComAviso() {

        var campos = clienteValido();
        campos.put(FATURAMENTO, "0");

        assertAviso(validar(campos), FATURAMENTO);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "-100",
            "abc",
            "NaN",
            "Infinity",
            "1000000000000",
            "999999999999.9999"
    })
    void deveRejeitarFaturamentosInvalidos(String faturamento) {

        var campos = clienteValido();
        campos.put(FATURAMENTO, faturamento);

        assertErro(validar(campos), FATURAMENTO);
    }

    @Test
    void deveArredondarFaturamentoCorretamente() {

        var campos = clienteValido();
        campos.put(FATURAMENTO, "1.0050");

        var resultado = validar(campos);

        assertValida(resultado);

        assertEquals(
                "1.01",
                resultado.valores().get(FATURAMENTO)
        );
    }

    // ========================================================
    // 4. DATAS
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "15/01/2026",
            "2026-01-15"
    })
    void deveAceitarDatasValidas(String data) {

        var campos = clienteValido();
        campos.put(DATA, data);

        var resultado = validar(campos);

        assertValida(resultado);

        assertEquals(
                "2026-01-15",
                resultado.valores().get(DATA)
        );
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "31/02/2026",
            "29/02/2025",
            "2026-13-01",
            "1989-12-31",
            "data invalida"
    })
    void deveRejeitarDatasInvalidas(String data) {

        var campos = clienteValido();
        campos.put(DATA, data);

        assertErro(validar(campos), DATA);
    }

    @Test
    void deveAceitarDataFuturaComAviso() {

        var campos = clienteValido();

        campos.put(
                DATA,
                LocalDate.now().plusDays(30).toString()
        );

        assertAviso(validar(campos), DATA);
    }

    // ========================================================
    // 5. CAMPOS OBRIGATORIOS
    // ========================================================

    @Test
    void deveRejeitarCamposObrigatoriosVazios() {

        for (String campo : OBRIGATORIAS) {

            var campos = clienteValido();
            campos.put(campo, "");

            assertErro(validar(campos), campo);
        }
    }

    @Test
    void deveRejeitarCamposObrigatoriosNulos() {

        for (String campo : OBRIGATORIAS) {

            var campos = clienteValido();
            campos.put(campo, null);

            assertErro(validar(campos), campo);
        }
    }

    // ========================================================
    // 6. CIDADE E UF
    // ========================================================

    @Test
    void deveAceitarCidadeEUfVazias() {

        var campos = clienteValido();

        campos.put(CIDADE, "");
        campos.put(UF, "");

        assertValida(validar(campos));
    }

    @ParameterizedTest
    @ValueSource(strings = {"S", "SPX", "12", "@@"})
    void deveRejeitarUfInvalida(String uf) {

        var campos = clienteValido();
        campos.put(UF, uf);

        assertErro(validar(campos), UF);
    }

    // ========================================================
    // 7. CODIGOS E DUPLICIDADES
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "CTI 001",
            "CTI@001",
            "<script>",
            ""
    })
    void deveRejeitarCodigoInvalido(String codigo) {

        var campos = clienteValido();
        campos.put(CODIGO, codigo);

        assertErro(validar(campos), CODIGO);
    }

    @Test
    void deveRejeitarCodigoDuplicado() {

        var primeiro = clienteValido();
        var segundo = clienteValido();

        segundo.put(NOME, "Outra Empresa");

        var resultados = service.validar(
                List.of(
                        new ClienteDTO(2, primeiro),
                        new ClienteDTO(3, segundo)
                )
        );

        assertEquals(2, resultados.size());

        assertValida(resultados.get(0));

        assertErro(resultados.get(1), CODIGO);
    }

    @Test
    void deveDetectarDuplicidadeSemDiferenciarMaiusculas() {

        var primeiro = clienteValido();
        var segundo = clienteValido();

        segundo.put(CODIGO, "cti-001");
        segundo.put(NOME, "Outra Empresa");

        var resultados = service.validar(
                List.of(
                        new ClienteDTO(2, primeiro),
                        new ClienteDTO(3, segundo)
                )
        );

        assertValida(resultados.get(0));

        assertErro(resultados.get(1), CODIGO);
    }

    // ========================================================
    // 8. SEGMENTOS
    // ========================================================

    @Test
    void deveRejeitarSegmentoDesconhecido() {

        var campos = clienteValido();
        campos.put(SEGMENTO, "Segmento Inexistente");

        assertErro(validar(campos), SEGMENTO);
    }

    @Test
    void deveAceitarSegmentoAbreviado() {

        var campos = clienteValido();
        campos.put(SEGMENTO, "TI");

        assertValida(validar(campos));
    }

    // ========================================================
    // 9. LIMITES DOS CAMPOS
    // ========================================================

    @Test
    void deveRejeitarNomeAcimaDoLimite() {

        var campos = clienteValido();
        campos.put(NOME, "A".repeat(256));

        assertErro(validar(campos), NOME);
    }

    @Test
    void deveRejeitarConsultorAcimaDoLimite() {

        var campos = clienteValido();
        campos.put(CONSULTOR, "A".repeat(121));

        assertErro(validar(campos), CONSULTOR);
    }

    @Test
    void deveRejeitarCodigoAcimaDoLimite() {

        var campos = clienteValido();
        campos.put(CODIGO, "A".repeat(61));

        assertErro(validar(campos), CODIGO);
    }

    // ========================================================
    // 10. SERVICOS
    // ========================================================

    @Test
    void deveRejeitarServicosVazios() {

        var campos = clienteValido();
        campos.put(SERVICOS, "");

        assertErro(validar(campos), SERVICOS);
    }

    @Test
    void deveRejeitarServicosSomenteComSeparadores() {

        var campos = clienteValido();
        campos.put(SERVICOS, " ; ; ");

        assertErro(validar(campos), SERVICOS);
    }

    @Test
    void deveRejeitarServicoIndividualAcimaDoLimite() {

        var campos = clienteValido();
        campos.put(SERVICOS, "A".repeat(121));

        assertErro(validar(campos), SERVICOS);
    }

    // ========================================================
    // 11. TRATAMENTO DOS DADOS
    // ========================================================

    @Test
    void deveRemoverEspacosDesnecessarios() {

        var campos = clienteValido();
        campos.put(NOME, "  Empresa   Teste  ");

        var resultado = validar(campos);

        assertValida(resultado);

        assertEquals(
                "Empresa Teste",
                resultado.valores().get(NOME)
        );

        assertAviso(resultado, NOME);
    }

    @Test
    void deveAceitarListaVazia() {

        assertTrue(
                service.validar(List.of()).isEmpty()
        );
    }
}