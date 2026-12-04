// Horarios do servidor sao armazenados em UTC.
const FUSO_BRASIL = "America/Sao_Paulo";

export function interpretarDataUtc(valor) {
  if (valor === null || valor === undefined || valor === "") {
    return null;
  }

  let entrada = valor;

  if (typeof entrada === "string") {
    entrada = entrada.trim();

    // Timestamp ISO sem fuso: interpretar como UTC.
    if (/^\d{4}-\d{2}-\d{2}[T ]\d{2}:\d{2}(?::\d{2}(?:\.\d+)?)?$/.test(entrada)) {
      entrada = entrada.replace(" ", "T") + "Z";
    }
  }

  const data = new Date(entrada);

  return Number.isNaN(data.getTime()) ? null : data;
}

export function formatarDataBrasil(valor) {
  const data = interpretarDataUtc(valor);

  if (!data) return "\u2014";

  return new Intl.DateTimeFormat("pt-BR", {
    timeZone: FUSO_BRASIL,
    day: "2-digit",
    month: "2-digit",
    year: "numeric"
  }).format(data);
}

export function formatarHoraBrasil(valor) {
  const data = interpretarDataUtc(valor);

  if (!data) return "\u2014";

  return new Intl.DateTimeFormat("pt-BR", {
    timeZone: FUSO_BRASIL,
    hour: "2-digit",
    minute: "2-digit",
    hourCycle: "h23"
  }).format(data);
}
