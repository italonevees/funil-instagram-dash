// O que todas as páginas usam: textos, datas, busca na API e filtro de período.

const el = (id) => document.getElementById(id);
const numero = new Intl.NumberFormat('pt-BR');
const decimal = new Intl.NumberFormat('pt-BR', { minimumFractionDigits: 1, maximumFractionDigits: 1 });
const porcento = (valor) => (valor === null ? '–' : `${decimal.format(valor)}%`);
const nomeDaOrigem = (origem) => origem.charAt(0).toUpperCase() + origem.slice(1);
const plural = (n, um, varios) => `${numero.format(n)} ${n === 1 ? um : varios}`;
const NOME_DO_VEREDITO = { REPLICAR: 'Replicar', TESTAR: 'Testar de novo', EVITAR: 'Evitar' };

// ---------- Datas ----------

// Data local no formato 2026-12-30, o mesmo que a API e o <input type="date"> usam.
function paraTexto(data) {
  const doisDigitos = (n) => String(n).padStart(2, '0');
  return `${data.getFullYear()}-${doisDigitos(data.getMonth() + 1)}-${doisDigitos(data.getDate())}`;
}

function somarDias(texto, dias) {
  const [ano, mes, dia] = texto.split('-').map(Number);
  return paraTexto(new Date(ano, mes - 1, dia + dias));
}

function dataCurta(texto) {
  const [, mes, dia] = texto.split('-');
  return `${dia}/${mes}`;
}

// ---------- API ----------

async function buscar(endereco) {
  const resposta = await fetch(endereco);
  if (!resposta.ok) throw new Error(`A API respondeu ${resposta.status}`);
  return resposta.json();
}

// ---------- Tela ----------

// Cria um elemento com texto. O textContent nunca interpreta HTML vindo dos dados.
function criar(tag, classe, texto = '') {
  const novo = document.createElement(tag);
  if (classe) novo.className = classe;
  novo.textContent = texto;
  return novo;
}

function mostrarMensagem(texto) {
  el('mensagem').textContent = texto;
  el('mensagem').hidden = texto === '';
}

// ---------- Período ----------

// Liga os filtros de período, já em 30 dias, e chama aoMudar a cada troca.
// Devolve o que veio de /api/filtros, ou null se a API não respondeu.
async function prepararPagina(aoMudar) {
  let opcoes;
  try {
    opcoes = await buscar('/api/filtros');
  } catch (erro) {
    console.error(erro);
    mostrarMensagem('Não consegui falar com a API. Confira se o servidor e o banco estão ligados.');
    return null;
  }
  el('aviso-exemplo').hidden = !opcoes.dadosDeExemplo;

  const atalhos = [...document.querySelectorAll('[data-dias]')];
  const marcar = (escolhido) => atalhos.forEach((b) => b.setAttribute('aria-pressed', String(b === escolhido)));
  const usar = (botao) => {
    const ultimo = opcoes.ultimoDia ?? paraTexto(new Date());
    el('fim').value = ultimo;
    el('inicio').value = botao.dataset.dias === 'tudo'
      ? (opcoes.primeiroDia ?? ultimo)
      : somarDias(ultimo, 1 - Number(botao.dataset.dias));
    marcar(botao);
  };

  atalhos.forEach((botao) => botao.addEventListener('click', () => { usar(botao); aoMudar(); }));
  for (const campo of [el('inicio'), el('fim')]) {
    campo.addEventListener('change', () => { marcar(null); aoMudar(); });
  }
  el('filtros').addEventListener('submit', (evento) => evento.preventDefault());
  usar(atalhos.find((botao) => botao.dataset.dias === '30'));
  return opcoes;
}
