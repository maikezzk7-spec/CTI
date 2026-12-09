package com.cti.provedor.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

@Service
public class DashboardService {

    private final JdbcTemplate jdbcTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DashboardService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Retorna os indicadores da importação mais recente.
     */
    public Map<String, Object> consultarIndicadores() {
        return consultarIndicadores(null);
    }

    public Map<String, Object> consultarIndicadores(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            WITH ultimo_lote AS (
                SELECT id, arquivo_nome, enviado_em, status,
                       total_linhas, linhas_validas,
                       linhas_invalidas, linhas_com_aviso
                FROM public.upload_lote
                WHERE id = ?
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            )
            SELECT
                l.id AS lote_id,
                l.arquivo_nome,
                TO_CHAR(l.enviado_em, 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"') AS enviado_em,
                l.status,
                l.total_linhas,
                l.linhas_validas,
                l.linhas_invalidas,
                l.linhas_com_aviso,
                COUNT(c.id) AS total_clientes_importados,
                COUNT(c.id) FILTER (WHERE c.nivel = 'A') AS nivel_a,
                COUNT(c.id) FILTER (WHERE c.nivel = 'B') AS nivel_b,
                COUNT(c.id) FILTER (WHERE c.nivel = 'C') AS nivel_c,
                COALESCE(SUM(c.faturamento_anual), 0) AS faturamento_total
            FROM ultimo_lote l
            LEFT JOIN public.cliente_importado c
                ON c.lote_id = l.id
            GROUP BY
                l.id, l.arquivo_nome, l.enviado_em, l.status,
                l.total_linhas, l.linhas_validas,
                l.linhas_invalidas, l.linhas_com_aviso
            """;

        List<Map<String, Object>> resultado =
            jdbcTemplate.queryForList(sql, loteSelecionado);

        Map<String, Object> resposta = new LinkedHashMap<>();

        if (resultado.isEmpty()) {
            resposta.put("temDados", false);
            resposta.put("mensagem", "Nenhuma importação encontrada.");
            return resposta;
        }

        Map<String, Object> lote = resultado.get(0);

        resposta.put("temDados", true);
        resposta.put("loteId", lote.get("lote_id"));
        resposta.put("arquivoNome", lote.get("arquivo_nome"));
        resposta.put("enviadoEm", lote.get("enviado_em"));
        resposta.put("status", lote.get("status"));

        resposta.put("totalClientes", lote.get("total_linhas"));
        resposta.put("totalValidos", lote.get("linhas_validas"));
        resposta.put("totalInvalidos", lote.get("linhas_invalidas"));
        resposta.put("totalAvisos", lote.get("linhas_com_aviso"));

        resposta.put(
            "totalClientesImportados",
            lote.get("total_clientes_importados")
        );

        resposta.put("nivelA", lote.get("nivel_a"));
        resposta.put("nivelB", lote.get("nivel_b"));
        resposta.put("nivelC", lote.get("nivel_c"));

        resposta.put("faturamentoTotal", lote.get("faturamento_total"));

        return resposta;
    }

    /**
     * Retorna a distribuição de clientes por nível.
     */
    public List<Map<String, Object>> consultarClientesPorNivel() {
        return consultarClientesPorNivel(null);
    }

    public List<Map<String, Object>> consultarClientesPorNivel(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            SELECT
                nivel AS nome,
                COUNT(*) AS total
            FROM public.cliente_importado
            WHERE lote_id = (
                SELECT id
                FROM public.upload_lote
                WHERE id = ?
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            )
            GROUP BY nivel
            ORDER BY nivel
            """;

        return jdbcTemplate.queryForList(sql, loteSelecionado);
    }

    /**
     * Retorna a distribuição de clientes por segmento.
     */
    public List<Map<String, Object>> consultarClientesPorSegmento() {
        return consultarClientesPorSegmento(null);
    }

    public List<Map<String, Object>> consultarClientesPorSegmento(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            SELECT
                segmento AS nome,
                COUNT(*) AS total
            FROM public.cliente_importado
            WHERE lote_id = (
                SELECT id
                FROM public.upload_lote
                WHERE id = ?
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            )
            GROUP BY segmento
            ORDER BY total DESC, segmento
            """;

        return jdbcTemplate.queryForList(sql, loteSelecionado);
    }

    /**
     * Retorna a distribuição geográfica por UF.
     */
    public List<Map<String, Object>> consultarClientesPorUF() {
        return consultarClientesPorUF(null);
    }

    public List<Map<String, Object>> consultarClientesPorUF(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            SELECT
                uf,
                COUNT(*) AS total
            FROM public.cliente_importado
            WHERE lote_id = (
                SELECT id
                FROM public.upload_lote
                WHERE id = ?
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            )
            AND uf IS NOT NULL
            AND TRIM(uf) <> ''
            GROUP BY uf
            ORDER BY total DESC, uf
            """;

        return jdbcTemplate.queryForList(sql, loteSelecionado);
    }

    /**
     * Retorna os primeiros clientes da importação mais recente.
     */
    public List<Map<String, Object>> consultarClientesResumo() {
        return consultarClientesResumo(null);
    }

    public List<Map<String, Object>> consultarClientesResumo(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            SELECT
                codigo_cti AS codigo_cliente,
                nome AS nome_cliente,
                segmento,
                nivel AS nivel_cliente,
                uf
            FROM public.cliente_importado
            WHERE lote_id = (
                SELECT id
                FROM public.upload_lote
                WHERE id = ?
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            )
            ORDER BY id
            LIMIT 6
            """;

        return jdbcTemplate.queryForList(sql, loteSelecionado);
    }

    /**
     * Retorna o histórico de importações.
     */
    public List<Map<String, Object>> consultarHistoricoImportacoes() {

        String sql = """
            SELECT
                id,
                arquivo_nome,
                TO_CHAR(enviado_em, 'YYYY-MM-DD"T"HH24:MI:SS.US"Z"') AS enviado_em,
                status,
                total_linhas,
                linhas_validas,
                linhas_invalidas,
                linhas_com_aviso,
                mensagem
            FROM public.upload_lote
            ORDER BY enviado_em DESC, id DESC
            """;

        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Retorna a quantidade total de lotes e clientes persistidos.
     */
    public Map<String, Object> consultarResumoGeral() {

        String sql = """
            SELECT
                (SELECT COUNT(*) FROM public.upload_lote)
                    AS total_importacoes,
                (SELECT COUNT(*) FROM public.cliente_importado)
                    AS total_clientes_persistidos
            """;

        return jdbcTemplate.queryForMap(sql);
    }

    /**
     * Mantém a consulta de diagnóstico das tabelas.
     */
    public Map<String, Object> consultarTabelas() {

        String sql = """
            SELECT table_schema, table_name
            FROM information_schema.tables
            WHERE table_schema = 'public'
              AND table_type = 'BASE TABLE'
            ORDER BY table_name
            """;

        List<Map<String, Object>> tabelas =
            jdbcTemplate.queryForList(sql);

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("status", "CONSULTA_CONCLUIDA");
        resposta.put("schema", "public");
        resposta.put("totalTabelas", tabelas.size());
        resposta.put("tabelas", tabelas);

        return resposta;
    }

    /**
     * Mantém a consulta de diagnóstico das colunas.
     */
    public List<Map<String, Object>> consultarColunasDashboard() {

        String sql = """
            SELECT
                table_name,
                column_name,
                data_type,
                is_nullable
            FROM information_schema.columns
            WHERE table_schema = 'public'
              AND table_name IN (
                'upload_lote',
                'cliente_importado',
                'estatistica_lote'
              )
            ORDER BY table_name, ordinal_position
            """;

        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Retorna a quantidade de registros das tabelas utilizadas.
     */
    public List<Map<String, Object>> consultarQuantidadeRegistros() {

        String sql = """
            SELECT
                'upload_lote' AS tabela,
                COUNT(*) AS total
            FROM public.upload_lote

            UNION ALL

            SELECT
                'cliente_importado',
                COUNT(*)
            FROM public.cliente_importado

            ORDER BY tabela
            """;

        return jdbcTemplate.queryForList(sql);
    }

    /**
     * Informa o estado da integração do Dashboard.
     */
    public Map<String, Object> consultarStatus() {

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("modulo", "dashboard");
        resposta.put("status", "DISPONIVEL");
        resposta.put("indicadoresIntegrados", true);
        resposta.put("origemIndicadoresAtual", "POSTGRESQL");
        resposta.put("persistenciaUploadIntegrada", true);

        return resposta;
    }

    /**
     * Retorna as estatisticas produzidas pelo Python
     * para o ultimo lote processado com sucesso.
     */
    public Map<String, Object> consultarEstatisticas() {
        return consultarEstatisticas(null);
    }

    public Map<String, Object> consultarEstatisticas(Long loteId) {

        Long loteSelecionado = resolverLote(loteId);

        String sql = """
            SELECT
                l.id AS lote_id,
                l.arquivo_nome,
                e.resultado
            FROM public.upload_lote l
            INNER JOIN public.estatistica_lote e
                ON e.lote_id = l.id
            WHERE l.id = ? AND l.status = 'PROCESSADO'
            ORDER BY l.enviado_em DESC, l.id DESC
            LIMIT 1
            """;

        List<Map<String, Object>> registros =
            jdbcTemplate.queryForList(sql, loteSelecionado);

        Map<String, Object> resposta = new LinkedHashMap<>();

        if (registros.isEmpty()) {
            resposta.put("temDados", false);
            resposta.put("estatisticas", null);
            return resposta;
        }

        Map<String, Object> registro = registros.get(0);

        try {
            JsonNode estatisticas = objectMapper.readTree(
                registro.get("resultado").toString()
            );

            if (estatisticas == null || !estatisticas.isObject()) {
                throw new IllegalStateException(
                    "Formato de estatisticas invalido."
                );
            }

            resposta.put("temDados", true);
            resposta.put("loteId", registro.get("lote_id"));
            resposta.put("arquivoNome", registro.get("arquivo_nome"));
            resposta.put("estatisticas", estatisticas);

            return resposta;

        } catch (com.fasterxml.jackson.core.JsonProcessingException erro) {
            throw new IllegalStateException(
                "Nao foi possivel consultar as estatisticas."
            );
        }
    }


    private Long resolverLote(Long loteId) {

        if (loteId != null) {
            if (loteId <= 0) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Identificador de lote invalido."
                );
            }

            List<Long> encontrados = jdbcTemplate.queryForList(
                "SELECT id FROM public.upload_lote WHERE id = ?",
                Long.class,
                loteId
            );

            if (encontrados.isEmpty()) {
                throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Importacao nao encontrada."
                );
            }

            return encontrados.get(0);
        }

        List<Long> lotes = jdbcTemplate.queryForList(
            """
                SELECT id
                FROM public.upload_lote
                WHERE status = 'PROCESSADO'
                ORDER BY enviado_em DESC, id DESC
                LIMIT 1
            """,
            Long.class
        );

        return lotes.isEmpty() ? -1L : lotes.get(0);
    }

    public List<Map<String, Object>> consultarLotes() {

        String sql = """
            SELECT
                id,
                arquivo_nome,
                TO_CHAR(
                    enviado_em,
                    'YYYY-MM-DD"T"HH24:MI:SS.US"Z"'
                ) AS enviado_em,
                status,
                total_linhas,
                linhas_validas,
                linhas_invalidas,
                linhas_com_aviso
            FROM public.upload_lote
            ORDER BY enviado_em DESC, id DESC
            LIMIT 20
            """;

        return jdbcTemplate.queryForList(sql);
    }

}
