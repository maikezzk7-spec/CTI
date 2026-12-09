"""Insights: transforma os números da análise em frases em português."""
from __future__ import annotations                                                  # recurso do Python para tipos mais flexíveis

def brl(valor) -> str:                                                              # brl: formata como dinheiro brasileiro
    if valor is None:                                                               # sem valor
        return "—"                                                                  # devolve um traço
    s = f"{valor:,.2f}".replace(",", "X").replace(".", ",").replace("X", ".")       # troca vírgula e ponto: 1,234.50 vira 1.234,50
    return f"R$ {s}"                                                                # devolve com "R$"

def _virg(x) -> str:                                                                # _virg: troca o ponto decimal por vírgula
    return str(x).replace(".", ",")                                                 # 25.0 vira "25,0"

def _clientes(quantidade) -> str:
    return f"{quantidade} cliente" if quantidade == 1 else f"{quantidade} clientes"


def gerar_insights(resumo, por_segmento, por_nivel, por_consultor, por_servico, por_mes, correlacao) -> list[str]:  # gerar_insights: monta frases em português com os achados
    ins: list[str] = []                                                             # lista de frases

    if por_segmento:
        maior = max(e["clientes"] for e in por_segmento)
        lideres = [
            e for e in por_segmento
            if e["clientes"] == maior
        ]
        quantidade = _clientes(maior)

        if len(lideres) == 1:
            top = lideres[0]
            ins.append(
                f"O segmento {top['segmento']} possui a maior carteira: "
                f"{quantidade} ({_virg(top['percentual'])}%)."
            )
        else:
            nomes = ", ".join(e["segmento"] for e in lideres)
            ins.append(
                f"Há empate entre {len(lideres)} segmentos "
                f"({nomes}), com {quantidade} em cada."
            )

    media, mediana = resumo["media"], resumo["mediana"]
    if media is not None and mediana is not None:
        if media > mediana * 1.1:
            ins.append(f"A média ({brl(media)}) supera a mediana ({brl(mediana)}); valores elevados podem influenciar a média.")
        elif mediana > media * 1.1:
            ins.append(f"A mediana ({brl(mediana)}) supera a média ({brl(media)}).")
        else:
            ins.append(f"Média ({brl(media)}) e mediana ({brl(mediana)}) são próximas; isso não implica baixa dispersão.")


    if por_nivel:
        maior = max(e["faturamentoTotal"] for e in por_nivel)
        lideres = [
            e for e in por_nivel
            if e["faturamentoTotal"] == maior
        ]

        if len(lideres) == 1:
            e = lideres[0]
            ins.append(
                f"O nível {e['nivel']} possui o maior faturamento "
                f"total ({brl(maior)}), com {_clientes(e['clientes'])}."
            )
        else:
            nomes = ", ".join(e["nivel"] for e in lideres)
            ins.append(
                f"Os níveis {nomes} estão empatados "
                f"no maior faturamento total: {brl(maior)} cada."
            )

    if por_consultor:
        maior = max(e["faturamentoTotal"] for e in por_consultor)
        lideres = [
            e for e in por_consultor
            if e["faturamentoTotal"] == maior
        ]

        if len(lideres) == 1:
            e = lideres[0]
            ins.append(
                f"{e['consultor']} possui o maior faturamento sob "
                f"gestão ({brl(maior)}, {_clientes(e['clientes'])})."
            )
        else:
            nomes = ", ".join(e["consultor"] for e in lideres)
            ins.append(
                f"Há empate entre os consultores {nomes}, "
                f"com {brl(maior)} sob gestão cada."
            )

    if por_servico:
        maior = max(e["contratos"] for e in por_servico)
        lideres = [
            e for e in por_servico
            if e["contratos"] == maior
        ]

        if len(lideres) == 1:
            e = lideres[0]
            ins.append(
                f"{e['servico']} é o serviço mais contratado: "
                f"presente em {_clientes(maior)} "
                f"({_virg(e['percentual'])}%)."
            )
        else:
            nomes = ", ".join(e["servico"] for e in lideres)
            ins.append(
                f"Os serviços {nomes} estão empatados "
                f"em contratações, presentes em "
                f"{_clientes(maior)} cada."
            )

    if por_mes:                                                                     # se há meses
        pico = max(e["clientes"] for e in por_mes)                                  # maior número de contratações em um mês
        meses = [f"{e['mes'][5:]}/{e['mes'][:4]}" for e in por_mes if e["clientes"] == pico]  # meses em que isso aconteceu
        if len(meses) <= 3:                                                         # poucos meses de pico
            ins.append(f"O pico de contratações foi em {', '.join(meses)} ({pico} por mês).")  # frase com os meses
        else:                                                                       # muitos meses de pico
            ins.append(f"As contratações ficaram distribuídas ao longo do tempo: no máximo {pico} por mês, repetido em {len(meses)} meses.")  # frase de distribuição

    if correlacao["pearson"] is not None:                                           # se a correlação foi calculada
        ins.append(correlacao["interpretacao"].rstrip(".") + f" (r de Pearson = {_virg(correlacao['pearson'])}).")  # frase da correlação
    return ins                                                                      # devolve as frases