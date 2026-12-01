import * as XLSX from 'xlsx';
import fs from 'node:fs';
import path from 'node:path';

const pasta = path.join(
  process.env.USERPROFILE,
  'Downloads',
  'CTI-Testes'
);

fs.mkdirSync(pasta, { recursive: true });

const campos = [
  'codigo_cliente',
  'nome_cliente',
  'consultor',
  'segmento',
  'nivel_cliente',
  'faturamento_anual',
  'servicos_contratados',
  'data_contratacao',
  'cidade',
  'uf'
];

const localidades = [
  ['Campinas', 'SP'],
  ['Sumare', 'SP'],
  ['Curitiba', 'PR'],
  ['Belo Horizonte', 'MG'],
  ['Rio de Janeiro', 'RJ'],
  ['Salvador', 'BA'],
  ['Recife', 'PE'],
  ['Brasilia', 'DF'],
  ['Manaus', 'AM'],
  ['Porto Alegre', 'RS']
];

const segmentos = [
  'Industria',
  'Comercio',
  'Servicos',
  'Tecnologia',
  'Saude',
  'Educacao'
];

function gerarDados(total) {
  const dados = [];

  for (let i = 1; i <= total; i++) {
    const local = localidades[i % localidades.length];

    dados.push({
      codigo_cliente: `CLI${String(i).padStart(8, '0')}`,
      nome_cliente: `Empresa Ficticia ${i}`,
      consultor: `Consultor ${(i % 20) + 1}`,
      segmento: segmentos[i % segmentos.length],
      nivel_cliente: ['A', 'B', 'C'][i % 3],
      faturamento_anual: 10000 + (i * 137) % 900000,
      servicos_contratados: 'Internet e suporte empresarial',
      data_contratacao: '15/06/2025',
      cidade: local[0],
      uf: local[1]
    });
  }

  return dados;
}

function criarWorkbook(total) {
  const dados = gerarDados(total);

  const aba = XLSX.utils.json_to_sheet(
    dados,
    { header: campos, dense: true }
  );

  const workbook = XLSX.utils.book_new();

  XLSX.utils.book_append_sheet(
    workbook,
    aba,
    'upload_clientes'
  );

  return workbook;
}

function gerarExcel(nome, tamanhoMB) {
  const alvo = tamanhoMB * 1024 * 1024;

  const amostra = XLSX.write(
    criarWorkbook(1000),
    {
      bookType: 'xlsx',
      type: 'buffer',
      compression: false
    }
  );

  let total = Math.ceil(
    alvo / (amostra.length / 1000)
  );

  let buffer;

  for (let tentativa = 0; tentativa < 3; tentativa++) {
    buffer = XLSX.write(
      criarWorkbook(total),
      {
        bookType: 'xlsx',
        type: 'buffer',
        compression: false
      }
    );

    if (Math.abs(buffer.length - alvo) / alvo < 0.03) {
      break;
    }

    if (tentativa < 2) {
      total = Math.ceil(total * alvo / buffer.length);
    }
  }

  fs.writeFileSync(path.join(pasta, nome), buffer);

  console.log(
    `${nome}: ${(buffer.length / 1024 / 1024).toFixed(2)} MiB | ${total} registros`
  );
}

console.log('\n===== GERANDO ARQUIVOS =====\n');

gerarExcel('teste-10mb.xlsx', 10);
gerarExcel('teste-30mb.xlsx', 30);
gerarExcel('teste-55mb.xlsx', 55);

// CSV com 90 registros validos e 10 invalidos.
const dadosCSV = gerarDados(100);

for (let i = 0; i < 100; i += 10) {
  dadosCSV[i].faturamento_anual = -500;
}

const abaCSV = XLSX.utils.json_to_sheet(
  dadosCSV,
  { header: campos }
);

const csv = XLSX.utils.sheet_to_csv(abaCSV);

fs.writeFileSync(
  path.join(pasta, 'teste-clientes.csv'),
  '\uFEFF' + csv,
  'utf8'
);

// Arquivo com extensao XLSX, mas conteudo invalido.
fs.writeFileSync(
  path.join(pasta, 'teste-invalido.xlsx'),
  'Arquivo invalido para teste de seguranca.',
  'utf8'
);

console.log('\n===== ARQUIVOS GERADOS =====\n');
console.log(pasta);
