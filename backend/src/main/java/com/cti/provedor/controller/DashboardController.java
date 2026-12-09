package com.cti.provedor.controller;

import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.cti.provedor.service.DashboardService;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    /**
     * Retorna o status da integração do Dashboard.
     */
    @GetMapping("/status")
    public Map<String, Object> consultarStatus() {
        return dashboardService.consultarStatus();
    }

    /**
     * Retorna os indicadores da importação mais recente.
     */
    @GetMapping("/indicadores")
    public Map<String, Object> consultarIndicadores(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarIndicadores(loteId);
    }

    /**
     * Retorna a distribuição de clientes por nível.
     */
    @GetMapping("/clientes/niveis")
    public List<Map<String, Object>> consultarClientesPorNivel(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarClientesPorNivel(loteId);
    }

    /**
     * Retorna a distribuição de clientes por segmento.
     */
    @GetMapping("/clientes/segmentos")
    public List<Map<String, Object>> consultarClientesPorSegmento(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarClientesPorSegmento(loteId);
    }

    /**
     * Retorna a distribuição geográfica de clientes por UF.
     */
    @GetMapping("/clientes/ufs")
    public List<Map<String, Object>> consultarClientesPorUF(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarClientesPorUF(loteId);
    }

    /**
     * Retorna os primeiros clientes da importação mais recente.
     */
    @GetMapping("/clientes/resumo")
    public List<Map<String, Object>> consultarClientesResumo(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarClientesResumo(loteId);
    }

    /**
     * Retorna o histórico de importações.
     */
    @GetMapping("/historico")
    public List<Map<String, Object>> consultarHistoricoImportacoes() {
        return dashboardService.consultarHistoricoImportacoes();
    }

    /**
     * Retorna o resumo geral de importações e clientes persistidos.
     */
    @GetMapping("/resumo-geral")
    public Map<String, Object> consultarResumoGeral() {
        return dashboardService.consultarResumoGeral();
    }

    /**
     * Diagnóstico: lista as tabelas do schema public.
     */
    @GetMapping("/diagnostico/tabelas")
    public Map<String, Object> consultarTabelas() {
        return dashboardService.consultarTabelas();
    }

    /**
     * Diagnóstico: lista as colunas utilizadas pelo Dashboard.
     */
    @GetMapping("/diagnostico/colunas")
    public List<Map<String, Object>> consultarColunasDashboard() {
        return dashboardService.consultarColunasDashboard();
    }

    /**
     * Diagnóstico: retorna a quantidade de registros das tabelas.
     */
    @GetMapping("/diagnostico/quantidades")
    public List<Map<String, Object>> consultarQuantidadeRegistros() {
        return dashboardService.consultarQuantidadeRegistros();
    }

    /**
     * Retorna os indicadores estatisticos calculados pelo Python.
     */
    @GetMapping("/estatisticas")
    public Map<String, Object> consultarEstatisticas(
        @RequestParam(name = "loteId", required = false) Long loteId
    ) {
        return dashboardService.consultarEstatisticas(loteId);
    }


    @GetMapping("/lotes")
    public List<Map<String, Object>> consultarLotes() {
        return dashboardService.consultarLotes();
    }

}
