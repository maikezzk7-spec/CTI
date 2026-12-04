package com.cti.provedor.service;

import com.cti.provedor.config.ApiException;
import com.cti.provedor.config.AppProperties;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

/**
 * Ponte de comunicação entre o Spring Boot e o Python.
 *
 * O Java valida os registros e encaminha os dados.
 * O Python realiza o ETL e a persistência no PostgreSQL.
 */
@Component
public class PythonEtlService {

    private static final Logger log =
            LoggerFactory.getLogger(PythonEtlService.class);

    private final String url;
    private final String chave;
    private final ObjectMapper json;

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(10))
            .followRedirects(HttpClient.Redirect.NEVER)
            .build();

    public PythonEtlService(
            AppProperties props,
            ObjectMapper json) {

        this.url = props.etl() == null
                || props.etl().url() == null
                || props.etl().url().isBlank()
                ? "http://localhost:8000/etl"
                : props.etl().url().trim();

        this.chave = props.etl() == null
                || props.etl().key() == null
                ? ""
                : props.etl().key().trim();

        this.json = json;
    }

    /**
     * Envia os registros válidos ao serviço Python.
     */
    public void enviar(
            String arquivoNome,
            int recebidas,
            int invalidas,
            int comAviso,
            List<Map<String, Object>> linhas) {

        // A autenticação do ETL é obrigatória.
        if (chave.isBlank()) {

            log.error("Chave ETL não configurada.");

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Serviço de processamento indisponível."
            );
        }

        // Validação defensiva das contagens.
        if (linhas == null
                || linhas.isEmpty()
                || recebidas <= 0
                || invalidas < 0
                || comAviso < 0
                || comAviso > linhas.size()
                || (long) linhas.size() + invalidas != recebidas) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Contagens de registros inconsistentes."
            );
        }

        Map<String, Object> pedido =
                new LinkedHashMap<>();

        pedido.put("arquivoNome", arquivoNome);
        pedido.put("recebidas", recebidas);
        pedido.put("invalidas", invalidas);
        pedido.put("comAviso", comAviso);
        pedido.put("linhas", linhas);

        log.info(
                "Enviando {} registros ao serviço ETL.",
                linhas.size()
        );

        try {

            URI destino = URI.create(url);

            String esquema = destino.getScheme();

            if (destino.getHost() == null
                    || destino.getUserInfo() != null
                    || destino.getFragment() != null
                    || (!"http".equalsIgnoreCase(esquema)
                    && !"https".equalsIgnoreCase(esquema))) {

                throw new IllegalArgumentException(
                        "Endereço ETL inválido."
                );
            }

            HttpRequest req = HttpRequest.newBuilder(destino)
                    .timeout(Duration.ofMinutes(5))
                    .header(
                            "Content-Type",
                            "application/json; charset=utf-8"
                    )
                    .header(
                            "Accept",
                            "application/json"
                    )
                    .header("X-ETL-Key", chave)
                    .POST(
                            HttpRequest.BodyPublishers.ofByteArray(
                                    json.writeValueAsBytes(pedido)
                            )
                    )
                    .build();

            chamar(req);

        } catch (IOException e) {

            log.error(
                    "Falha na serialização ETL. Tipo: {}",
                    e.getClass().getSimpleName()
            );

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Não foi possível preparar os dados."
            );

        } catch (IllegalArgumentException e) {

            log.error("Configuração inválida do serviço ETL.");

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Serviço de processamento indisponível."
            );
        }
    }

    /**
     * Executa a requisição HTTP e valida a resposta.
     */
    private void chamar(HttpRequest req) {

        try {

            HttpResponse<String> resp = http.send(
                    req,
                    HttpResponse.BodyHandlers.ofString(
                            StandardCharsets.UTF_8
                    )
            );

            // Não expõe o corpo de erros do Python.
            if (resp.statusCode() != 200) {

                log.warn(
                        "Serviço ETL retornou HTTP {}.",
                        resp.statusCode()
                );

                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "Não foi possível concluir o processamento."
                );
            }

            validarResposta(resp.body());

            log.info(
                    "Processamento ETL confirmado com sucesso."
            );

        } catch (HttpTimeoutException e) {

            log.warn("Tempo limite do serviço ETL excedido.");

            throw new ApiException(
                    HttpStatus.GATEWAY_TIMEOUT,
                    "O processamento excedeu o tempo de espera."
            );

        } catch (IOException e) {

            log.warn(
                    "Falha na comunicação ETL. Tipo: {}",
                    e.getClass().getSimpleName()
            );

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Não foi possível comunicar com o serviço Python."
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            log.warn("Comunicação com o ETL interrompida.");

            throw new ApiException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "O processamento foi interrompido."
            );
        }
    }

    /**
     * Confirma que o Python retornou {"ok": true}.
     */
    private void validarResposta(String corpo) {

        try {

            JsonNode resposta = json.readTree(corpo);

            if (resposta == null
                    || !resposta.isObject()
                    || !resposta.path("ok").isBoolean()
                    || !resposta.path("ok").booleanValue()) {

                throw new ApiException(
                        HttpStatus.BAD_GATEWAY,
                        "O serviço Python não confirmou o processamento."
                );
            }

        } catch (IOException e) {

            log.warn("Resposta JSON inválida do serviço ETL.");

            throw new ApiException(
                    HttpStatus.BAD_GATEWAY,
                    "Resposta inválida do serviço de processamento."
            );
        }
    }
}