package com.cti.provedor.service;

import com.cti.provedor.config.ApiException;
import com.cti.provedor.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PythonEtlServiceTest {

    private static final String CHAVE_TESTE = "chave-ficticia-teste-etl";

    private final ObjectMapper json = new ObjectMapper();

    private final AtomicInteger requisicoes =
            new AtomicInteger();

    private final AtomicReference<String> chaveRecebida =
            new AtomicReference<>();

    private final AtomicReference<String> corpoRecebido =
            new AtomicReference<>();

    private final AtomicReference<String> metodoRecebido =
            new AtomicReference<>();

    private final AtomicReference<String> tipoRecebido =
            new AtomicReference<>();

    private final AtomicInteger statusResposta =
            new AtomicInteger(200);

    private final AtomicReference<String> corpoResposta =
            new AtomicReference<>("{\"ok\":true}");

    private HttpServer servidor;
    private String url;

    @BeforeEach
    void iniciarServidor() throws IOException {

        servidor = HttpServer.create(
                new InetSocketAddress("127.0.0.1", 0),
                0
        );

        servidor.createContext("/etl", exchange -> {

            try {

                requisicoes.incrementAndGet();

                chaveRecebida.set(
                        exchange.getRequestHeaders()
                                .getFirst("X-ETL-Key")
                );

                metodoRecebido.set(
                        exchange.getRequestMethod()
                );

                tipoRecebido.set(
                        exchange.getRequestHeaders()
                                .getFirst("Content-Type")
                );

                corpoRecebido.set(
                        new String(
                                exchange.getRequestBody()
                                        .readAllBytes(),
                                StandardCharsets.UTF_8
                        )
                );

                byte[] resposta = corpoResposta.get()
                        .getBytes(StandardCharsets.UTF_8);

                exchange.getResponseHeaders().set(
                        "Content-Type",
                        "application/json"
                );

                if (statusResposta.get() == 302) {

                    exchange.getResponseHeaders().set(
                            "Location",
                            "/destino"
                    );
                }

                exchange.sendResponseHeaders(
                        statusResposta.get(),
                        resposta.length
                );

                exchange.getResponseBody().write(resposta);

            } finally {

                exchange.close();
            }
        });

        servidor.createContext("/destino", exchange -> {

            try {

                requisicoes.incrementAndGet();

                byte[] resposta = "{\"ok\":true}"
                        .getBytes(StandardCharsets.UTF_8);

                exchange.sendResponseHeaders(
                        200,
                        resposta.length
                );

                exchange.getResponseBody().write(resposta);

            } finally {

                exchange.close();
            }
        });

        servidor.start();

        url = "http://127.0.0.1:"
                + servidor.getAddress().getPort()
                + "/etl";
    }

    @AfterEach
    void encerrarServidor() {

        if (servidor != null) {
            servidor.stop(0);
        }
    }

    // ========================================================
    // CONFIGURACOES AUXILIARES
    // ========================================================

    private PythonEtlService criarService(
            String endereco,
            String chave) {

        AppProperties props = mock(AppProperties.class);

        when(props.etl()).thenReturn(
                new AppProperties.Etl(endereco, chave)
        );

        return new PythonEtlService(props, json);
    }

    private PythonEtlService service() {

        return criarService(url, CHAVE_TESTE);
    }

    private List<Map<String, Object>> linhasValidas() {

        return List.of(
                Map.of(
                        "codigo_cliente", "CTI-001",
                        "nome_cliente", "Empresa Teste",
                        "nivel_cliente", "Z",
                        "faturamento_anual", "1500.50"
                )
        );
    }

    private void enviar(PythonEtlService service) {

        service.enviar(
                "teste.xlsx",
                2,
                1,
                0,
                linhasValidas()
        );
    }

    private void assertStatus(
            HttpStatus esperado,
            org.junit.jupiter.api.function.Executable acao) {

        ApiException erro = assertThrows(
                ApiException.class,
                acao
        );

        assertEquals(esperado, erro.getStatus());
    }

    // ========================================================
    // 1. COMUNICACAO E CONTRATO HTTP
    // ========================================================

    @Test
    void deveEnviarDadosComSucesso() {

        assertDoesNotThrow(
                () -> enviar(service())
        );

        assertEquals(1, requisicoes.get());
    }

    @Test
    void deveUtilizarMetodoPost() {

        enviar(service());

        assertEquals(
                "POST",
                metodoRecebido.get()
        );
    }

    @Test
    void deveEnviarChaveEtL() {

        enviar(service());

        assertEquals(
                CHAVE_TESTE,
                chaveRecebida.get()
        );
    }

    @Test
    void deveEnviarContentTypeJson() {

        enviar(service());

        assertTrue(
                tipoRecebido.get()
                        .startsWith("application/json")
        );
    }

    @Test
    void deveEnviarJsonComEstruturaCorreta()
            throws Exception {

        enviar(service());

        JsonNode pedido = json.readTree(
                corpoRecebido.get()
        );

        assertEquals(
                "teste.xlsx",
                pedido.path("arquivoNome").asText()
        );

        assertEquals(
                2,
                pedido.path("recebidas").asInt()
        );

        assertEquals(
                1,
                pedido.path("invalidas").asInt()
        );

        assertEquals(
                0,
                pedido.path("comAviso").asInt()
        );

        assertEquals(
                1,
                pedido.path("linhas").size()
        );

        assertEquals(
                "CTI-001",
                pedido.path("linhas")
                        .get(0)
                        .path("codigo_cliente")
                        .asText()
        );
    }

    // ========================================================
    // 2. AUTENTICACAO
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {"", " ", "   "})
    void deveRejeitarChaveVazia(String chave) {

        assertStatus(
                HttpStatus.SERVICE_UNAVAILABLE,
                () -> enviar(criarService(url, chave))
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarChaveNula() {

        assertStatus(
                HttpStatus.SERVICE_UNAVAILABLE,
                () -> enviar(criarService(url, null))
        );

        assertEquals(0, requisicoes.get());
    }

    // ========================================================
    // 3. CONTAGENS E REGISTROS
    // ========================================================

    @Test
    void deveRejeitarContagensInconsistentes() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        10, 0, 0,
                        linhasValidas()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarTotalZero() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        0, 0, 0,
                        linhasValidas()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarInvalidasNegativas() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        1, -1, 0,
                        linhasValidas()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarAvisosNegativos() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        1, 0, -1,
                        linhasValidas()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarAvisosAcimaDoTotalValido() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        1, 0, 2,
                        linhasValidas()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarListaVazia() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        1, 1, 0,
                        List.of()
                )
        );

        assertEquals(0, requisicoes.get());
    }

    @Test
    void deveRejeitarListaNula() {

        assertStatus(
                HttpStatus.UNPROCESSABLE_ENTITY,
                () -> service().enviar(
                        "teste.xlsx",
                        1, 0, 0,
                        null
                )
        );

        assertEquals(0, requisicoes.get());
    }

    // ========================================================
    // 4. RESPOSTAS HTTP
    // ========================================================

    @ParameterizedTest
    @ValueSource(ints = {
            201, 400, 401, 403, 404,
            422, 429, 500, 502, 503
    })
    void deveTratarRespostasHttpInvalidas(int status) {

        statusResposta.set(status);

        assertStatus(
                HttpStatus.BAD_GATEWAY,
                () -> enviar(service())
        );
    }

    @Test
    void naoDeveSeguirRedirecionamento() {

        statusResposta.set(302);

        assertStatus(
                HttpStatus.BAD_GATEWAY,
                () -> enviar(service())
        );

        assertEquals(1, requisicoes.get());
    }

    @Test
    void naoDeveExporDetalhesInternosDoPython() {

        statusResposta.set(500);

        corpoResposta.set(
                "{\"erro\":\"DETALHE_INTERNO_TESTE\"}"
        );

        ApiException erro = assertThrows(
                ApiException.class,
                () -> enviar(service())
        );

        assertEquals(
                HttpStatus.BAD_GATEWAY,
                erro.getStatus()
        );

        assertFalse(
                erro.getMessage()
                        .contains("DETALHE_INTERNO_TESTE")
        );
    }

    // ========================================================
    // 5. VALIDACAO DO JSON DE RESPOSTA
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "texto invalido",
            "{}",
            "null",
            "[]",
            "true",
            "{\"ok\":false}",
            "{\"ok\":\"true\"}",
            "{\"ok\":1}",
            "{\"ok\":null}"
    })
    void deveRejeitarRespostaSemConfirmacao(String corpo) {

        corpoResposta.set(corpo);

        assertStatus(
                HttpStatus.BAD_GATEWAY,
                () -> enviar(service())
        );
    }

    @Test
    void deveAceitarConfirmacaoComCamposAdicionais() {

        corpoResposta.set(
                "{\"ok\":true,\"loteId\":123}"
        );

        assertDoesNotThrow(
                () -> enviar(service())
        );
    }

    // ========================================================
    // 6. ENDERECOS INVALIDOS
    // ========================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "ftp://localhost/etl",
            "file:///etl",
            "endereco-invalido",
            "http://usuario:senha@localhost/etl",
            "http://localhost/etl#fragmento"
    })
    void deveRejeitarEnderecoInvalido(String endereco) {

        assertStatus(
                HttpStatus.SERVICE_UNAVAILABLE,
                () -> enviar(
                        criarService(endereco, CHAVE_TESTE)
                )
        );

        assertEquals(0, requisicoes.get());
    }

    // ========================================================
    // 7. FALHAS DE COMUNICACAO
    // ========================================================

    @SuppressWarnings("unchecked")
    private PythonEtlService serviceComFalha(
            Exception falha) throws Exception {

        PythonEtlService service = service();

        HttpClient cliente = mock(HttpClient.class);

        when(cliente.send(
                any(HttpRequest.class),
                any(HttpResponse.BodyHandler.class)
        )).thenThrow(falha);

        ReflectionTestUtils.setField(
                service,
                "http",
                cliente
        );

        return service;
    }

    @Test
    void deveTratarFalhaDeComunicacao()
            throws Exception {

        var service = serviceComFalha(
                new IOException("Falha simulada")
        );

        assertStatus(
                HttpStatus.SERVICE_UNAVAILABLE,
                () -> enviar(service)
        );
    }

    @Test
    void deveTratarTimeout()
            throws Exception {

        var service = serviceComFalha(
                new HttpTimeoutException(
                        "Timeout simulado"
                )
        );

        assertStatus(
                HttpStatus.GATEWAY_TIMEOUT,
                () -> enviar(service)
        );
    }

    @Test
    void devePreservarInterrupcaoDaThread()
            throws Exception {

        var service = serviceComFalha(
                new InterruptedException(
                        "Interrupcao simulada"
                )
        );

        try {

            assertStatus(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    () -> enviar(service)
            );

            assertTrue(
                    Thread.currentThread().isInterrupted()
            );

        } finally {

            Thread.interrupted();
        }
    }

    @Test
    void deveConfigurarTimeoutERedirecionamento() {

        HttpClient cliente = (HttpClient)
                ReflectionTestUtils.getField(
                        service(),
                        "http"
                );

        assertNotNull(cliente);

        assertEquals(
                Duration.ofSeconds(10),
                cliente.connectTimeout().orElseThrow()
        );

        assertEquals(
                HttpClient.Redirect.NEVER,
                cliente.followRedirects()
        );
    }
}