// O mapa de "De onde vem a venda": formato -> caminho -> comprou ou não.
// A grossura de cada faixa é a quantidade de leads. As mesmas informações estão nos cartões abaixo dele.

let rotasDoMapa = [];
let rotaEscolhida = null;
let larguraDesenhada = 0;

function criarSvg(tag, atributos, texto) {
  const novo = document.createElementNS('http://www.w3.org/2000/svg', tag);
  for (const [nome, valor] of Object.entries(atributos)) novo.setAttribute(nome, valor);
  if (texto !== undefined) novo.textContent = texto;
  return novo;
}

// Faixa curva entre dois pontos, com a mesma grossura do começo ao fim.
function faixa(x1, y1, x2, y2, grossura, classe) {
  const meio = (x1 + x2) / 2;
  return criarSvg('path', {
    class: classe,
    d: `M${x1},${y1} C${meio},${y1} ${meio},${y2} ${x2},${y2} v${grossura} C${meio},${y2 + grossura} ${meio},${y1 + grossura} ${x1},${y1 + grossura} Z`,
  });
}

function prepararMapa(rotas) {
  rotasDoMapa = rotas;
  rotaEscolhida = null;
  el('mapa').hidden = rotas.length === 0;
  el('legenda-do-mapa').hidden = rotas.length === 0;
  larguraDesenhada = 0;
  if (rotas.length > 0) desenharMapa();
}

function desenharMapa() {
  const largura = el('mapa').clientWidth;
  if (largura === 0 || largura === larguraDesenhada) return;
  larguraDesenhada = largura;

  const estreito = largura < 560;
  const esquerda = estreito ? 62 : 100;
  const direita = estreito ? 100 : 185;
  const altura = 270;
  const vao = 20;
  const no = 8;
  const somar = (lista, campo) => lista.reduce((soma, r) => soma + r[campo], 0);
  const total = somar(rotasDoMapa, 'leads');
  const vendas = somar(rotasDoMapa, 'vendas');
  const leadsDe = (campo, valor) => somar(rotasDoMapa.filter((r) => r[campo] === valor), 'leads');

  const formatos = [...new Set(rotasDoMapa.map((r) => r.formato))].sort((a, b) => leadsDe('formato', b) - leadsDe('formato', a));
  const caminhos = ['link', 'direct', 'bio'].filter((c) => rotasDoMapa.some((r) => r.caminho === c));
  const escala = (altura - 2 * vao) / total; // no máximo três blocos por coluna
  // Empilha os blocos de uma coluna, centralizados, e devolve onde cada um começa.
  const empilhar = (blocos) => {
    let y = (altura - total * escala - vao * (blocos.length - 1)) / 2;
    return Object.fromEntries(blocos.map(([nome, valor]) => {
      const bloco = [nome, { y, altura: valor * escala, valor, usado: 0, usadoNaSaida: 0 }];
      y += valor * escala + vao;
      return bloco;
    }));
  };
  const colunas = {
    formato: empilhar(formatos.map((f) => [f, leadsDe('formato', f)])),
    caminho: empilhar(caminhos.map((c) => [c, leadsDe('caminho', c)])),
    fim: empilhar([['comprou', vendas], ['parou', total - vendas]].filter(([, valor]) => valor > 0)),
  };
  const x = { formato: esquerda, caminho: (esquerda + largura - direita) / 2, fim: largura - direita };
  const ocupar = (bloco, quantos, campo = 'usado') => {
    const y = bloco.y + bloco[campo];
    bloco[campo] += quantos * escala;
    return y;
  };

  const svg = criarSvg('svg', {
    viewBox: `0 0 ${largura} ${altura + 26}`, height: altura + 26, role: 'img',
    'aria-label': `Mapa de ${plural(total, 'lead', 'leads')} por formato e caminho, até ${plural(vendas, 'venda', 'vendas')}. Os números de cada caminho estão nos cartões abaixo.`,
  });
  const desenho = criarSvg('g', { transform: 'translate(0,24)' });
  svg.append(desenho);

  const emOrdem = [...rotasDoMapa].sort((a, b) => caminhos.indexOf(a.caminho) - caminhos.indexOf(b.caminho)
    || formatos.indexOf(a.formato) - formatos.indexOf(b.formato));
  for (const rota of emOrdem) {
    const grupo = criarSvg('g', { class: 'rota', 'data-rota': `${rota.formato}-${rota.caminho}` });
    const meio = colunas.caminho[rota.caminho];
    grupo.append(faixa(x.formato + no, ocupar(colunas.formato[rota.formato], rota.leads), x.caminho, ocupar(meio, rota.leads), rota.leads * escala, 'chegou'));
    for (const [fim, quantos] of [['comprou', rota.vendas], ['parou', rota.leads - rota.vendas]]) {
      if (quantos === 0) continue;
      grupo.append(faixa(x.caminho + no, ocupar(meio, quantos, 'usadoNaSaida'), x.fim, ocupar(colunas.fim[fim], quantos), quantos * escala, fim));
    }
    grupo.addEventListener('pointerenter', (evento) => { if (evento.pointerType === 'mouse') focar(rota); });
    grupo.addEventListener('pointerleave', () => focar(rotaEscolhida));
    grupo.addEventListener('click', () => {
      rotaEscolhida = rotaEscolhida === rota ? null : rota;
      focar(rotaEscolhida);
    });
    desenho.append(grupo);
  }

  const nomes = { comprou: 'Compraram', parou: estreito ? 'Ainda não' : 'Ainda não compraram' };
  for (const [coluna, blocos] of Object.entries(colunas)) {
    for (const [nome, bloco] of Object.entries(blocos)) {
      desenho.append(criarSvg('rect', { class: coluna === 'fim' ? nome : 'no', x: x[coluna], y: bloco.y, width: no, height: Math.max(bloco.altura, 2), rx: 2 }));
      const naEsquerda = coluna === 'formato';
      const lugar = { x: naEsquerda ? x[coluna] - 10 : x[coluna] + no + 8, 'text-anchor': naEsquerda ? 'end' : 'start', 'pointer-events': 'none' };
      const centro = bloco.y + bloco.altura / 2;
      const rotulo = { formato: () => tituloDoFormato(nome), caminho: () => NOME_DO_CAMINHO[nome], fim: () => nomes[nome] }[coluna]();
      const sobre = coluna === 'caminho' ? 'sobre' : '';
      desenho.append(
        criarSvg('text', { ...lugar, y: centro - 2, class: sobre }, rotulo),
        criarSvg('text', { ...lugar, y: centro + 15, class: `leve ${sobre}` }, coluna === 'fim' ? numero.format(bloco.valor) : plural(bloco.valor, 'lead', 'leads')),
      );
    }
  }
  if (!estreito) {
    desenho.append(
      criarSvg('text', { class: 'leve', x: x.formato + no, y: -10, 'text-anchor': 'end' }, 'Viu em'),
      criarSvg('text', { class: 'leve', x: x.caminho, y: -10 }, 'Chegou por'),
      criarSvg('text', { class: 'leve', x: x.fim, y: -10 }, 'Resultado'),
    );
  }
  el('mapa').replaceChildren(svg);
  focar(rotaEscolhida);
}

// Destaca um caminho inteiro e conta a história dele em uma frase.
function focar(rota) {
  const svg = el('mapa').firstElementChild;
  svg.classList.toggle('com-foco', rota !== null);
  svg.querySelectorAll('.rota').forEach((g) => g.classList.toggle('ativa', rota !== null && g.dataset.rota === `${rota.formato}-${rota.caminho}`));
  const legenda = el('legenda-do-mapa');
  if (!rota) {
    legenda.textContent = 'Passe o mouse ou toque em uma faixa para seguir um caminho.';
    return;
  }
  const link = criar('a', '', 'Ver o que fazer');
  link.href = `#rota-${rota.formato}-${rota.caminho}`;
  legenda.replaceChildren(
    criar('strong', '', nomeDaRota(rota.formato, rota.caminho)),
    `: ${plural(rota.vendas, 'venda', 'vendas')} de ${plural(rota.leads, 'lead', 'leads')}. `, link);
}

new ResizeObserver(() => { if (rotasDoMapa.length > 0) desenharMapa(); }).observe(el('mapa'));
