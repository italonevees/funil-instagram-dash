// Página de conteúdos: número -> porquê -> ação -> meta.
// A decisão é tomada no servidor (AnalisadorDeConteudos.java); aqui só desenhamos.

const NOME_DO_VEREDITO = { REPLICAR: 'Replicar', TESTAR: 'Testar de novo', EVITAR: 'Evitar' };
const NOME_DO_FORMATO = { reels: 'reels', post: 'posts', stories: 'stories' };
const NOME_DA_DIMENSAO = { tema: 'Tema', gancho: 'Gancho', chamada: 'Chamada' };

// Cada formato mostra só o que o Instagram informa sobre ele.
const COLUNAS = {
  reels: [['alcance', 'Alcance'], ['pulosPct', 'Pulou em 3 s'], ['compartilhamentos', 'Compart.'],
    ['salvamentos', 'Salvos'], ['seguidores', 'Seguidores (estimativa)']],
  post: [['alcance', 'Alcance'], ['compartilhamentos', 'Compart.'], ['salvamentos', 'Salvos'],
    ['visitasPerfil', 'Visitas ao perfil'], ['seguidores', 'Seguidores']],
  stories: [['alcance', 'Alcance'], ['saidas', 'Saídas'], ['respostas', 'Respostas'],
    ['toquesLink', 'Toques no link'], ['visitasPerfil', 'Visitas ao perfil'], ['seguidores', 'Seguidores']],
};

let formato = 'reels';
let ultimoPedido = 0;

const plural = (n, um, varios) => `${numero.format(n)} ${n === 1 ? um : varios}`;

function dataCurta(texto) {
  const [, mes, dia] = texto.split('-');
  return `${dia}/${mes}`;
}

function desenharPlano(painel) {
  const { conteudos, cobertura } = painel;
  const vendas = conteudos.reduce((soma, c) => soma + c.resultado.vendas, 0);
  const semDono = cobertura.leads - cobertura.identificados;
  el('resumo').textContent =
    `${plural(conteudos.length, 'conteúdo publicado', 'conteúdos publicados')}, ${plural(vendas, 'venda', 'vendas')}. `
    + `Normal dos ${NOME_DO_FORMATO[painel.formato]}: ${decimal.format(painel.leadsPorMilNormal)} leads a cada mil de alcance.`
    + (semDono > 0 ? ` ${plural(semDono, 'lead do período não tem', 'leads do período não têm')} conteúdo identificado.` : '');

  el('plano').replaceChildren(...conteudos.map((c) => {
    const linha = document.createElement('li');
    const texto = document.createElement('div');
    const comRotulo = (rotulo, conteudo, classe) => {
      const p = criar('p', classe);
      p.append(criar('strong', '', `${rotulo}: `), conteudo);
      return p;
    };
    texto.append(
      criar('h3', '', c.resultado.titulo),
      criar('p', 'detalhe', `${dataCurta(c.resultado.publicadoEm)} · ${c.motivo}`),
      comRotulo('O que fazer', c.acao),
      comRotulo('Meta', c.meta, 'detalhe'),
    );
    linha.append(criar('span', `selo ${c.veredito}`, NOME_DO_VEREDITO[c.veredito]), texto);
    return linha;
  }));
}

function desenharPadroes(padroes) {
  const maior = Math.max(...padroes.map((p) => p.leadsPorMil), 0);
  el('padroes').replaceChildren(...Object.entries(NOME_DA_DIMENSAO).map(([dimensao, titulo]) => {
    const lista = document.createElement('ul');
    lista.append(...padroes.filter((p) => p.dimensao === dimensao).map((p) => {
      const item = document.createElement('li');
      const topo = criar('div', 'topo');
      topo.append(criar('span', '', nomeDaOrigem(p.valor)), criar('span', '', decimal.format(p.leadsPorMil)));
      const trilho = criar('div', 'trilho');
      const barra = criar('div', 'barra');
      barra.style.width = `${maior === 0 ? 0 : (100 * p.leadsPorMil) / maior}%`;
      trilho.append(barra);
      item.append(topo, trilho,
        criar('div', 'detalhe', `${plural(p.conteudos, 'conteúdo', 'conteúdos')}, ${plural(p.vendas, 'venda', 'vendas')}`));
      return item;
    }));
    const grupo = document.createElement('div');
    grupo.append(criar('h3', '', titulo), lista);
    return grupo;
  }));
}

function desenharTabela(painel) {
  const colunas = COLUNAS[painel.formato];
  const valor = (resultado, campo) => {
    if (resultado[campo] === null) return '–';
    return campo === 'pulosPct' ? porcento(resultado[campo]) : numero.format(resultado[campo]);
  };
  const cabecalho = document.createElement('tr');
  cabecalho.append(criar('th', 'texto', 'Conteúdo'),
    ...[...colunas.map(([, nome]) => nome), 'Leads', 'Leads por mil', 'Vendas'].map((nome) => criar('th', '', nome)));
  const linhas = painel.conteudos.map((c) => {
    const linha = document.createElement('tr');
    linha.append(criar('th', 'texto', c.resultado.titulo),
      ...colunas.map(([campo]) => criar('td', '', valor(c.resultado, campo))),
      criar('td', '', numero.format(c.resultado.leads)),
      criar('td', '', decimal.format(c.leadsPorMil)),
      criar('td', '', numero.format(c.resultado.vendas)));
    return linha;
  });
  const topo = document.createElement('thead');
  const corpo = document.createElement('tbody');
  topo.append(cabecalho);
  corpo.append(...linhas);
  el('tabela').replaceChildren(topo, corpo);

  el('nota-tabela').textContent = painel.formato === 'reels'
    ? 'Tudo o que cada um rendeu até hoje. O Instagram não informa seguidores por reel: a coluna divide os novos seguidores do dia conforme o alcance.'
    : 'Tudo o que cada um rendeu até hoje.';
}

async function atualizar() {
  const inicio = el('inicio').value;
  const fim = el('fim').value;
  if (!inicio || !fim) return; // data ainda sendo digitada
  if (inicio > fim) {
    mostrarMensagem('A data inicial precisa vir antes da data final.');
    return;
  }

  const pedido = ++ultimoPedido;
  el('resultado').classList.add('carregando');
  try {
    const painel = await buscar(`/api/conteudos?${new URLSearchParams({ inicio, fim, formato })}`);
    if (pedido !== ultimoPedido) return; // já existe um pedido mais novo
    const vazio = painel.conteudos.length === 0;
    el('resultado').hidden = vazio;
    mostrarMensagem(vazio ? `Nenhum conteúdo deste formato foi publicado no período.` : '');
    if (vazio) return;
    desenharPlano(painel);
    desenharPadroes(painel.padroes);
    desenharTabela(painel);
  } catch (erro) {
    console.error(erro);
    if (pedido === ultimoPedido) mostrarMensagem('Não consegui buscar os dados. Confira se o servidor e o banco estão ligados.');
  } finally {
    if (pedido === ultimoPedido) el('resultado').classList.remove('carregando');
  }
}

async function iniciar() {
  const opcoes = await prepararPagina(atualizar);
  if (!opcoes) return;
  const botoes = [...document.querySelectorAll('[data-formato]')];
  botoes.forEach((botao) => botao.addEventListener('click', () => {
    formato = botao.dataset.formato;
    botoes.forEach((b) => b.setAttribute('aria-pressed', String(b === botao)));
    atualizar();
  }));
  atualizar();
}

iniciar();
