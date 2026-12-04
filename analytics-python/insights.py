"""Insights: transforma os números da análise em frases em português."""
from __future__ import annotations                                                  # recurso do Python para tipos mais flexíveis

def brl(valor) -> str:                                                              # brl: formata como dinheiro brasileiro
    if valor is None:                                                               # sem valor
        return "—"                                                                  # devolve um traço
    s = f"{valor:,.2f}".replace(",", "X").replace(".", ",").replace("X", ".")       # troca vírgula e ponto: 1,234.50 vira 1.234,50
    return f"R$ {s}"                                                                # devolve com "R$"

def _virg(x) -> str:                                                                # _virg: troca o ponto decimal por vírgula
    return str(x).replace(".", ",")                                                 # 25.0 vira "25,0"

def gerar_insights(resumo, por_segmento, por_nivel, por_consultor, por_servico, por_mes, correlacao) -> list[str]:  # gerar_insights: monta frases em português com os achados
    ins: list[str] = []                                                             # lista de frases
    top = por_segmento[0]                                                           # segmento com mais clientes
    ins.append(f"O segmento {top['segmento']} concentra a maior carteira: {top['clientes']} clientes ({_virg(top['percentual'])}%).")  # frase do segmento

    media, mediana = resumo["media"], resumo["mediana"]
    if media is not None and mediana is not None:
        if media > mediana * 1.1:
            ins.append(f"A média ({brl(media)}) supera a mediana ({brl(mediana)}); valores elevados podem influenciar a média.")
        elif mediana > media * 1.1:
            ins.append(f"A mediana ({brl(mediana)}) supera a média ({brl(media)}).")
        else:
            ins.append(f"Média ({brl(media)}) e mediana ({brl(mediana)}) são próximas; isso não implica baixa dispersão.")

    if por_nivel:
        destaque = max(por_nivel, key=lambda n: n["faturamentoTotal"])
        ins.append(f"O nível {destaque['nivel']} possui o maior faturamento total ({brl(destaque['faturamentoTotal'])}), "
                   f"com {destaque['clientes']} clientes.")

    maior = max(por_consultor, key=lambda c: c["faturamentoTotal"])                 # consultor com maior faturamento
    ins.append(f"{maior['consultor']} é o consultor com maior faturamento sob gestão ({brl(maior['faturamentoTotal'])}, {maior['clientes']} clientes).")  # frase do consultor

    if por_servico:                                                                 # se há serviços
        s = por_servico[0]                                                          # o mais contratado
        ins.append(f"{s['servico']} é o serviço mais contratado: presente em {s['contratos']} clientes ({_virg(s['percentual'])}%).")  # frase do serviço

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