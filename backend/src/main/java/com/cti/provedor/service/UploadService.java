package com.cti.provedor.service;

import com.cti.provedor.dto.ClienteDTO;
import static com.cti.provedor.service.Colunas.*;

import com.cti.provedor.config.ApiException;
import com.cti.provedor.config.AppProperties;
import com.cti.provedor.dto.UploadDtos.EnvioValidadasRequest;
import com.cti.provedor.dto.UploadDtos.LinhaEnvio;
import com.cti.provedor.service.ClienteValidacaoService.ResultadoLinha;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * Recebe os registros do frontend, realiza a validação
 * no backend e encaminha os dados ao serviço Python.
 *
 * Níveis permitidos: A até Z.
 * Cidade e UF são opcionais.
 */
@Service
public class UploadService {

    private final ClienteValidacaoService validacao;
    private final AppProperties props;
    private final PythonEtlService python;

    public UploadService(
            ClienteValidacaoService validacao,
            AppProperties props,
            PythonEtlService python) {

        this.validacao = validacao;
        this.props = props;
        this.python = python;
    }

    /**
     * Recebe e revalida as linhas enviadas pelo frontend.
     */
    public Map<String, Object> receberValidadas(
            EnvioValidadasRequest req) {

        if (req == null
                || req.linhas() == null
                || req.linhas().isEmpty()) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Não há linhas validadas para enviar."
            );
        }

        int descartadas = req.descartadas() == null
                ? 0
                : req.descartadas();

        // Não aceita contagens negativas.
        if (descartadas < 0) {

            throw new ApiException(
                    HttpStatus.BAD_REQUEST,
                    "Quantidade de registros descartados inválida."
            );
        }

        // long evita overflow na soma.
        long totalLinhas =
                (long) req.linhas().size() + descartadas;

        // O limite considera válidas e descartadas.
        if (totalLinhas > props.upload().maxLinhas()) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "A planilha passou do limite de "
                            + props.upload().maxLinhas()
                            + " linhas."
            );
        }

        String nome = nomeSeguro(req.arquivoNome());

        List<ClienteDTO> brutas =
                new ArrayList<>(req.linhas().size());

        int posicao = 2;

        for (LinhaEnvio e : req.linhas()) {

            // Impede falhas causadas por registros nulos.
            if (e == null) {

                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "A planilha contém registros inválidos."
                );
            }

            int numero = e.numeroLinha() == null
                    ? posicao
                    : e.numeroLinha();

            if (numero < 2) {

                throw new ApiException(
                        HttpStatus.BAD_REQUEST,
                        "Numeração de linha inválida."
                );
            }

            Map<String, String> campos =
                    new LinkedHashMap<>();

            campos.put(CODIGO, e.codigoCliente());
            campos.put(NOME, e.nomeCliente());
            campos.put(CONSULTOR, e.consultor());
            campos.put(SEGMENTO, e.segmento());
            campos.put(NIVEL, e.nivelCliente());
            campos.put(FATURAMENTO, e.faturamentoAnual());
            campos.put(SERVICOS, e.servicosContratados());
            campos.put(DATA, e.dataContratacao());

            // Campos opcionais.
            campos.put(CIDADE, e.cidade());
            campos.put(UF, e.uf());

            brutas.add(
                    new ClienteDTO(numero, campos)
            );

            posicao++;
        }

        return registrar(
                nome,
                brutas,
                descartadas
        );
    }

    /**
     * Revalida os registros e encaminha somente
     * os registros aprovados ao Python.
     */
    private Map<String, Object> registrar(
            String nome,
            List<ClienteDTO> brutas,
            int descartadas) {

        List<ResultadoLinha> resultado =
                validacao.validar(brutas);

        List<Map<String, Object>> validas =
                new ArrayList<>();

        List<String> rejeitadas =
                new ArrayList<>();

        int comAviso = 0;

        for (ResultadoLinha r : resultado) {

            if (!r.valida()) {

                rejeitadas.add(
                        "Linha " + r.numero()
                                + ": "
                                + String.join(" | ", r.erros())
                );

                continue;
            }

            if (!r.avisos().isEmpty()) {
                comAviso++;
            }

            validas.add(paraPython(r));
        }

        if (validas.isEmpty()) {

            throw new ApiException(
                    HttpStatus.UNPROCESSABLE_ENTITY,
                    "Nenhuma linha válida. Corrija a planilha "
                            + "e envie novamente."
            );
        }

        int recebidas =
                resultado.size() + descartadas;

        int invalidas =
                rejeitadas.size() + descartadas;

        // Confirma a consistência antes de chamar o Python.
        if (recebidas != validas.size() + invalidas) {

            throw new ApiException(
                    HttpStatus.INTERNAL_SERVER_ERROR,
                    "Inconsistência na validação dos registros."
            );
        }

        // O serviço só retorna normalmente após a confirmação
        // de processamento pelo Python.
        python.enviar(
                nome,
                recebidas,
                invalidas,
                comAviso,
                validas
        );

        Map<String, Object> saida =
                new LinkedHashMap<>();

        saida.put("arquivoNome", nome);
        saida.put("status", "PROCESSADO");
        saida.put("totalLinhas", recebidas);
        saida.put("linhasValidas", validas.size());
        saida.put("linhasInvalidas", invalidas);
        saida.put("rejeitadas", rejeitadas);

        return saida;
    }

    /**
     * Converte os dados para o formato esperado pelo ETL.
     */
    private Map<String, Object> paraPython(
            ResultadoLinha r) {

        Map<String, String> v = r.valores();

        Map<String, Object> m =
                new LinkedHashMap<>();

        // Preserva a posição original da linha.
        m.put("linha", r.numero());

        m.put(
                "codigo_cliente",
                vazioParaNulo(v.get(CODIGO))
        );

        m.put(
                "nome_cliente",
                vazioParaNulo(v.get(NOME))
        );

        m.put(
                "consultor",
                vazioParaNulo(v.get(CONSULTOR))
        );

        m.put(
                "segmento",
                vazioParaNulo(v.get(SEGMENTO))
        );

        m.put(
                "nivel_cliente",
                vazioParaNulo(v.get(NIVEL))
        );

        m.put(
                "faturamento_anual",
                vazioParaNulo(v.get(FATURAMENTO))
        );

        m.put(
                "servicos_contratados",
                vazioParaNulo(v.get(SERVICOS))
        );

        m.put(
                "data_contratacao",
                vazioParaNulo(v.get(DATA))
        );

        m.put(
                "cidade",
                vazioParaNulo(v.get(CIDADE))
        );

        m.put(
                "uf",
                vazioParaNulo(v.get(UF))
        );

        return m;
    }

    private static String vazioParaNulo(String s) {

        return s == null || s.isBlank()
                ? null
                : s;
    }

    /**
     * Remove caminhos e caracteres de controle
     * do nome do arquivo.
     */
    private static String nomeSeguro(String original) {

        String nome = original == null
                ? "planilha"
                : original.replace('\\', '/');

        nome = nome
                .substring(nome.lastIndexOf('/') + 1)
                .replaceAll("[\\p{Cntrl}]", "")
                .strip();

        if (nome.isEmpty()) {
            nome = "planilha";
        }

        return nome.length() > 255
                ? nome.substring(nome.length() - 255)
                : nome;
    }
}