package com.cti.provedor.service;

import com.cti.provedor.dto.ClienteDTO;

import static com.cti.provedor.service.Colunas.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.*;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

/**
 * Serviço responsável pela validação dos registros da planilha.
 *
 * Verifica:
 * - Campos obrigatórios.
 * - Limites de caracteres.
 * - Formato e duplicidade dos códigos.
 * - Segmentos reconhecidos.
 * - Níveis de clientes de A até Z.
 * - Faturamento anual.
 * - Serviços contratados.
 * - Datas de contratação.
 * - UF opcional.
 *
 * A padronização definitiva e a persistência dos registros
 * são realizadas pelo serviço ETL em Python.
 */
@Service
public class ClienteValidacaoService {

    // ========================================================================
    // RESULTADO DA VALIDAÇÃO
    // ========================================================================

    public record ResultadoLinha(
            int numero,
            Map<String, String> valores,
            List<String> erros,
            List<String> avisos) {

        public boolean valida() {
            return erros.isEmpty();
        }
    }

    // ========================================================================
    // CONFIGURAÇÕES E REGRAS
    // ========================================================================

    private static final Pattern RE_CODIGO =
            Pattern.compile("^[A-Za-z0-9_-]{1,60}$");

    private static final Pattern RE_UF =
            Pattern.compile("^[A-Za-z]{2}$");

    private static final Pattern DATA_ISO =
            Pattern.compile("^(\\d{4}-\\d{2}-\\d{2})([T ].*)?$");

    // Validação estrita: não corrige automaticamente datas inexistentes.
    private static final DateTimeFormatter BR =
            DateTimeFormatter.ofPattern("d/M/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

    private static final BigDecimal LIMITE_FATURAMENTO =
            new BigDecimal("1000000000000");

    private static final int ANO_MINIMO = 1990;

    private static final Set<String> NIVEIS =
            Set.copyOf(
                    Arrays.asList(
                            "ABCDEFGHIJKLMNOPQRSTUVWXYZ".split("")
                    )
            );

    // ========================================================================
    // VALIDAÇÃO PRINCIPAL
    // ========================================================================

    public List<ResultadoLinha> validar(
            List<ClienteDTO> linhas) {

        List<ResultadoLinha> saida =
                new ArrayList<>();

        Map<String, Integer> codigos =
                new HashMap<>();

        Map<String, Integer> conteudos =
                new HashMap<>();

        Map<String, String> codigoDoConteudo =
                new HashMap<>();

        LocalDate hoje = LocalDate.now();

        for (ClienteDTO linha : linhas) {

            List<String> erros =
                    new ArrayList<>();

            List<String> avisos =
                    new ArrayList<>();

            Map<String, String> valores =
                    new LinkedHashMap<>();

            // ================================================================
            // 1. LIMPEZA DOS CAMPOS E LIMITES DE CARACTERES
            // ================================================================

            for (String campo : TODAS) {

                String bruto =
                        linha.campos().get(campo);

                String limpo = bruto == null
                        ? ""
                        : bruto.strip()
                                .replaceAll("\\s{2,}", " ");

                if (bruto != null && !limpo.equals(bruto)) {

                    avisos.add(
                            campo + ": espaços extras removidos"
                    );
                }

                valores.put(campo, limpo);

                Integer max =
                        TAMANHO_MAXIMO.get(campo);

                if (max != null && limpo.length() > max) {

                    erros.add(
                            campo + ": excede "
                                    + max
                                    + " caracteres"
                    );

                    valores.put(
                            campo,
                            limpo.substring(0, max)
                    );
                }
            }

            // ================================================================
            // 2. CAMPOS OBRIGATÓRIOS
            // ================================================================

            for (String campo : OBRIGATORIAS) {

                if (valores.get(campo).isEmpty()) {

                    erros.add(
                            campo + ": campo obrigatório vazio"
                    );
                }
            }

            // ================================================================
            // 3. CÓDIGO DO CLIENTE
            // ================================================================

            String codigo = valores.get(CODIGO);

            if (!codigo.isEmpty()) {

                if (!RE_CODIGO.matcher(codigo).matches()) {

                    erros.add(
                            CODIGO
                                    + ": use apenas letras, números, '-' ou '_'"
                    );
                }

                String chave =
                        codigo.toUpperCase(Locale.ROOT);

                Integer primeira =
                        codigos.putIfAbsent(
                                chave,
                                linha.numero()
                        );

                if (primeira != null) {

                    erros.add(
                            CODIGO
                                    + ": código duplicado (já usado na linha "
                                    + primeira
                                    + ")"
                    );
                }
            }

            // ================================================================
            // 4. SEGMENTO
            // ================================================================

            String segmento =
                    valores.get(SEGMENTO);

            if (!segmento.isEmpty()) {

                String padrao =
                        Padronizacao.segmento(segmento);

                if (padrao == null) {

                    erros.add(
                            SEGMENTO
                                    + ": segmento não reconhecido "
                                    + "(use Indústria, Comércio, Serviços, "
                                    + "Saúde, Educação ou Tecnologia)"
                    );

                } else if (!padrao.equals(segmento)) {

                    avisos.add(
                            SEGMENTO
                                    + ": será padronizado para "
                                    + padrao
                    );
                }
            }

            // ================================================================
            // 5. CONSULTOR
            // ================================================================

            String consultor =
                    valores.get(CONSULTOR);

            if (!consultor.isEmpty()) {

                String ajustado =
                        Padronizacao.tituloNome(consultor);

                if (!ajustado.equals(consultor)) {

                    avisos.add(
                            CONSULTOR
                                    + ": nome será padronizado"
                    );
                }
            }

            // ================================================================
            // 6. NÍVEL DO CLIENTE — A ATÉ Z
            // ================================================================

            String nivel =
                    valores.get(NIVEL);

            if (!nivel.isEmpty()) {

                String maiusculo =
                        nivel.toUpperCase(Locale.ROOT);

                if (!NIVEIS.contains(maiusculo)) {

                    erros.add(
                            NIVEL
                                    + ": nível inválido (use A até Z)"
                    );

                } else if (!maiusculo.equals(nivel)) {

                    avisos.add(
                            NIVEL
                                    + ": será convertido para "
                                    + maiusculo
                    );
                }
            }

            // ================================================================
            // 7. FATURAMENTO ANUAL
            // ================================================================

            String fat =
                    valores.get(FATURAMENTO);

            if (!fat.isEmpty()) {

                Optional<BigDecimal> numero =
                        lerDecimal(fat);

                if (numero.isEmpty()) {

                    erros.add(
                            FATURAMENTO
                                    + ": formato numérico inválido"
                    );

                } else if (numero.get().signum() < 0) {

                    erros.add(
                            FATURAMENTO
                                    + ": não pode ser negativo"
                    );

                } else {

                    BigDecimal arredondado =
                            numero.get().setScale(
                                    2,
                                    RoundingMode.HALF_UP
                            );

                    // Verifica o limite antes e depois do arredondamento.
                    if (numero.get().compareTo(
                            LIMITE_FATURAMENTO) >= 0
                            || arredondado.compareTo(
                            LIMITE_FATURAMENTO) >= 0) {

                        erros.add(
                                FATURAMENTO
                                        + ": valor acima do permitido"
                        );

                    } else {

                        // Faturamento zero é permitido, mas gera aviso.
                        if (arredondado.signum() == 0) {

                            avisos.add(
                                    FATURAMENTO
                                            + ": valor zerado"
                            );
                        }

                        // Formato decimal padronizado para o Python.
                        valores.put(
                                FATURAMENTO,
                                arredondado.toPlainString()
                        );
                    }
                }
            }

            // ================================================================
            // 8. SERVIÇOS CONTRATADOS
            // ================================================================

            String servicos =
                    valores.get(SERVICOS);

            // Valida o tamanho individual de cada servico.
            for (String servico : servicos.split(";")) {

                if (servico.strip().length() > 120) {

                    erros.add(
                            SERVICOS
                                    + ": servico individual excede 120 caracteres"
                    );

                    break;
                }
            }

            if (!servicos.isEmpty()
                    && Arrays.stream(servicos.split(";"))
                            .allMatch(String::isBlank)) {

                erros.add(
                        SERVICOS
                                + ": nenhum serviço informado"
                );
            }

            // ================================================================
            // 9. DATA DE CONTRATAÇÃO
            // ================================================================

            String data =
                    valores.get(DATA);

            if (!data.isEmpty()) {

                Optional<LocalDate> resultadoData =
                        lerData(data);

                if (resultadoData.isEmpty()
                        || resultadoData.get().getYear() < ANO_MINIMO) {

                    erros.add(
                            DATA
                                    + ": data inválida "
                                    + "(use dd/mm/aaaa ou aaaa-mm-dd)"
                    );

                } else {

                    LocalDate dataValidada =
                            resultadoData.get();

                    // Datas futuras são permitidas, mas geram aviso.
                    if (dataValidada.isAfter(hoje)) {

                        avisos.add(
                                DATA
                                        + ": data no futuro"
                        );
                    }

                    // Envia a data em formato ISO para o Python.
                    valores.put(
                            DATA,
                            dataValidada.toString()
                    );
                }
            }

            // ================================================================
            // 10. UF — CAMPO OPCIONAL
            // ================================================================

            String uf =
                    valores.get(UF);

            if (!uf.isEmpty()
                    && !RE_UF.matcher(uf).matches()) {

                erros.add(
                        UF
                                + ": inválida (use a sigla com 2 letras)"
                );
            }

            // ================================================================
            // 11. POSSÍVEL DUPLICIDADE DE CLIENTES
            // ================================================================

            if (!codigo.isEmpty()
                    && !valores.get(NOME).isEmpty()) {

                String chave =
                        valores.get(NOME)
                                .toLowerCase(Locale.ROOT)
                                + "|"
                                + valores.get(FATURAMENTO)
                                + "|"
                                + valores.get(DATA);

                Integer anterior =
                        conteudos.putIfAbsent(
                                chave,
                                linha.numero()
                        );

                if (anterior != null
                        && !codigo.equalsIgnoreCase(
                                codigoDoConteudo.get(chave)
                        )) {

                    avisos.add(
                            NOME
                                    + ": possível duplicidade "
                                    + "(mesmo nome, faturamento e data da linha "
                                    + anterior
                                    + ")"
                    );
                }

                codigoDoConteudo.putIfAbsent(
                        chave,
                        codigo
                );
            }

            // ================================================================
            // 12. RESULTADO FINAL DA LINHA
            // ================================================================

            saida.add(
                    new ResultadoLinha(
                            linha.numero(),
                            valores,
                            erros,
                            avisos
                    )
            );
        }

        return saida;
    }

    // ========================================================================
    // CONVERSÃO SEGURA DE VALORES MONETÁRIOS
    // ========================================================================

    /**
     * Aceita formatos brasileiros e internacionais:
     *
     * 1850000
     * 1850000.50
     * 1.850.000,50
     * 1,850,000.50
     * R$ 1.850.000,50
     *
     * Rejeita formatos numéricos inconsistentes.
     */
    static Optional<BigDecimal> lerDecimal(String texto) {

        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }

        String t = texto.strip();

        // Remove o símbolo monetário somente do início.
        if (t.startsWith("R$")) {

            t = t.substring(2).strip();
        }

        // Formato brasileiro agrupado.
        if (t.matches(
                "^-?\\d{1,3}(\\.\\d{3})+(,\\d+)?$"
        )) {

            t = t.replace(".", "")
                    .replace(',', '.');

        // Formato internacional agrupado.
        } else if (
                t.matches(
                        "^-?\\d{1,3}(,\\d{3})+(\\.\\d+)?$"
                )
                && (
                        t.contains(".")
                        || t.chars()
                                .filter(c -> c == ',')
                                .count() > 1
                )
        ) {

            t = t.replace(",", "");

        // Número simples, inteiro ou decimal.
        } else if (
                t.matches("^-?\\d+([.,]\\d+)?$")
        ) {

            t = t.replace(',', '.');

        } else {

            return Optional.empty();
        }

        try {

            return Optional.of(
                    new BigDecimal(t)
            );

        } catch (NumberFormatException e) {

            return Optional.empty();
        }
    }

    // ========================================================================
    // CONVERSÃO SEGURA DE DATAS
    // ========================================================================

    /**
     * Aceita datas brasileiras, ISO e ISO com horário válido.
     *
     * Datas inexistentes são rejeitadas.
     */
    static Optional<LocalDate> lerData(String texto) {

        if (texto == null || texto.isBlank()) {
            return Optional.empty();
        }

        String t = texto.strip();

        try {

            var iso = DATA_ISO.matcher(t);

            if (iso.matches()) {

                // Data ISO sem horário.
                if (iso.group(2) == null) {

                    return Optional.of(
                            LocalDate.parse(
                                    t,
                                    DateTimeFormatter.ISO_LOCAL_DATE
                            )
                    );
                }

                // Normaliza o separador entre data e horário.
                String dataHora =
                        t.charAt(10) == ' '
                                ? t.substring(0, 10)
                                        + "T"
                                        + t.substring(11)
                                : t;

                // Data e horário com fuso.
                try {

                    return Optional.of(
                            OffsetDateTime.parse(
                                    dataHora,
                                    DateTimeFormatter.ISO_OFFSET_DATE_TIME
                            ).toLocalDate()
                    );

                } catch (DateTimeParseException ignorado) {

                    // Tenta o formato sem fuso horário.
                    return Optional.of(
                            LocalDateTime.parse(
                                    dataHora,
                                    DateTimeFormatter.ISO_LOCAL_DATE_TIME
                            ).toLocalDate()
                    );
                }
            }

            // Data brasileira com validação estrita.
            return Optional.of(
                    LocalDate.parse(t, BR)
            );

        } catch (DateTimeParseException e) {

            return Optional.empty();
        }
    }
}