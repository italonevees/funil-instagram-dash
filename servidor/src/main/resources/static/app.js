// Página do funil. Caminho dos dados: filtros -> buscar na API -> desenhar na tela.
// As funções usadas por todas as páginas ficam em comum.js.

// O que cada etapa significa e o que costuma ajudar a pessoa a chegar nela.
const ETAPAS = {
  alcance: { o_que_e: 'Viram o conteúdo', ajuda: 'Publicar mais conteúdos na linha dos que já vendem, para não trazer só curiosos.' },
  visita_perfil: { o_que_e: 'Entraram no perfil', ajuda: 'Terminar o conteúdo com um convite ao perfil e dizer o que a pessoa encontra lá.' },
  clique_link: { o_que_e: 'Tocaram no link', ajuda: 'Na bio, dizer em uma frase o que a pessoa ganha ao tocar no link.' },
  lead: { o_que_e: 'Demonstraram interesse', ajuda: 'Na página do link, deixar um só pedido principal, visível sem rolar.' },
  conversa: { o_que_e: 'Falaram com a equipe', ajuda: 'Responder rápido e começar pela dúvida que a pessoa trouxe.' },
  venda: { o_que_e: 'Compraram', ajuda: 'Rever a oferta e as dúvidas que aparecem antes da compra.' },
};
// Cor: azul é gente chegando, laranja é venda. Vale para os dois gráficos.
const SERIES = {
  alcance: { nome: 'Alcance', cor: '--azul' },
  leads: { nome: 'Leads', cor: '--azul' },
  vendas: { nome: 'Vendas', cor: '--laranja' },
};

// A mesma fonte do resto da página
Chart.defaults.font.family = 'system-ui, -apple-system, "Segoe UI", sans-serif';
Chart.defaults.font.size = 13;

let opcoes;          // o que veio de /api/filtros
let grafico;         // o gráfico do Chart.js, criado uma vez e depois atualizado
let graficoDeDias;
let serieAtiva = 'alcance';
let dias = [];
let etapaAtiva;       // a etapa aberta no detalhe; começa na que mais perde gente
let ultimoPedido = 0; // evita que uma resposta atrasada apague uma mais nova

// ---------- API ----------

function buscarFunil(origem) {
  const filtros = new URLSearchParams({ inicio: el('inicio').value, fim: el('fim').value, origem });
  return buscar(`/api/funil?${filtros}`);
}

// ---------- Desenho ----------

const volumeDe = (funil, etapa) => funil.find((linha) => linha.etapa === etapa).volume;

function desenharNumeros(funil) {
  const leads = volumeDe(funil, 'lead');
  const vendas = volumeDe(funil, 'venda');
  el('n-alcance').textContent = numero.format(volumeDe(funil, 'alcance'));
  el('n-leads').textContent = numero.format(leads);
  el('n-vendas').textContent = numero.format(vendas);
  el('n-taxa').textContent = leads === 0 ? '–' : decimal.format((100 * vendas) / leads);
}

function desenharFunil(funil) {
  if (!etapaAtiva) {
    const comTaxa = funil.slice(1).filter((e) => e.conversaoPct !== null);
    etapaAtiva = comTaxa.sort((a, b) => a.conversaoPct - b.conversaoPct)[0]?.etapa ?? null;
  }
  const botoes = funil.map((etapa, posicao) => {
    const medida = criar('span', 'medida');
    const nome = criar('span', 'nome', etapa.nome);
    nome.append(criar('small', '', ETAPAS[etapa.etapa].o_que_e));
    if (posicao === 0) {
      medida.append(criar('span', 'inicio', 'Início do funil'));
    } else {
      const trilho = criar('span', 'trilho');
      const barra = criar('span', 'barra');
      barra.style.width = `${Math.min(etapa.conversaoPct ?? 0, 100)}%`;
      trilho.append(barra);
      medida.append(trilho);
    }
    const botao = criar('button', 'etapa');
    botao.type = 'button';
    botao.setAttribute('aria-pressed', String(etapa.etapa === etapaAtiva));
    botao.append(nome, criar('span', 'volume', numero.format(etapa.volume)), medida,
      criar('span', 'taxa', posicao === 0 ? '' : porcento(etapa.conversaoPct)));
    botao.addEventListener('click', () => {
      etapaAtiva = etapa.etapa;
      botoes.forEach((b) => b.setAttribute('aria-pressed', String(b === botao)));
      desenharDetalhe(funil);
      // No celular o detalhe fica embaixo da lista: leva a pessoa até ele.
      const suave = !matchMedia('(prefers-reduced-motion: reduce)').matches;
      el('detalhe-da-etapa').scrollIntoView({ block: 'nearest', behavior: suave ? 'smooth' : 'auto' });
    });
    return botao;
  });
  el('funil').replaceChildren(...botoes.map((botao) => {
    const linha = document.createElement('li');
    linha.append(botao);
    return linha;
  }));
  desenharDetalhe(funil);
}

// O número da etapa em palavras, o que ajuda e uma simulação de melhora.
function desenharDetalhe(funil) {
  const posicao = funil.findIndex((e) => e.etapa === etapaAtiva);
  const lugar = el('detalhe-da-etapa');
  lugar.hidden = posicao < 0;
  if (posicao < 0) return;
  const etapa = funil[posicao];
  const anterior = funil[posicao - 1];
  const pararam = anterior ? anterior.volume - etapa.volume : 0;

  let titulo = `${numero.format(etapa.volume)} de alcance`;
  let texto = 'É o começo de tudo. Mais alcance só ajuda se quem chega também avança.';
  if (anterior && pararam >= 0) {
    titulo = `${numero.format(pararam)} pararam antes de “${etapa.nome}”`;
    texto = `De ${numero.format(anterior.volume)} em “${anterior.nome}”, ${numero.format(etapa.volume)} seguiram em frente.`;
  } else if (anterior) {
    titulo = 'Chegou mais gente do que na etapa anterior';
    texto = 'Parte veio de antes do período ou entrou por outro caminho.';
  }
  const ajuda = document.createElement('p');
  ajuda.append(criar('strong', '', 'O que costuma ajudar: '), ETAPAS[etapa.etapa].ajuda);
  const link = criar('a', '', 'Ver as ações no Plano do time');
  link.href = 'acoes.html';
  const fim = document.createElement('p');
  fim.append(link);
  lugar.replaceChildren(criar('h3', '', titulo), criar('p', 'detalhe', texto), ajuda,
    ...desenharSimulador(etapa, posicao === 0, volumeDe(funil, 'venda')), fim);
}

// Regra de três: se só esta etapa melhorar, as vendas crescem na mesma proporção.
function desenharSimulador(etapa, ehAlcance, vendas) {
  const atual = ehAlcance ? 100 : etapa.conversaoPct ?? 0;
  const minimo = Math.ceil(atual);
  if (vendas === 0 || atual === 0 || (!ehAlcance && minimo >= 100)) return [];
  const maximo = ehAlcance ? 200 : Math.min(100, Math.max(minimo + 1, Math.ceil(atual * 2)));

  const controle = document.createElement('input');
  Object.assign(controle, { type: 'range', min: minimo, max: maximo, step: 1 });
  controle.value = Math.min(maximo, Math.ceil(atual * 1.2)); // começa na mesma meta do Plano do time: 20% melhor
  const rotulo = criar('label', '', ehAlcance ? 'E se o alcance crescesse?' : 'E se esta etapa melhorasse?');
  rotulo.append(controle);
  const resultado = criar('strong', 'ganho');
  const conta = criar('p', 'detalhe');
  const calcular = () => {
    const novo = Number(controle.value);
    const novasVendas = Math.round((vendas * novo) / atual);
    const aMais = novasVendas - vendas;
    resultado.textContent = aMais === 0 ? 'Ainda não muda as vendas' : `+${plural(aMais, 'venda', 'vendas')}`;
    const mudanca = ehAlcance ? `Alcance ${novo - 100}% maior` : `De ${porcento(atual)} para ${novo}%`;
    conta.textContent = aMais === 0
      ? `${mudanca}: a melhora ainda não chega a uma venda a mais.`
      : `${mudanca}: cerca de ${numero.format(novasVendas)} em vez de ${numero.format(vendas)}.`;
    controle.setAttribute('aria-valuetext', ehAlcance ? `${novo - 100}% a mais` : `${novo}%`);
  };
  controle.addEventListener('input', calcular);
  calcular();
  const caixa = criar('div', 'simulador');
  const saida = document.createElement('div');
  saida.setAttribute('aria-live', 'polite');
  saida.append(resultado, conta);
  caixa.append(rotulo, saida, criar('p', 'detalhe', 'Conta simples: supõe que as outras etapas continuam iguais.'));
  return [caixa];
}

const corDe = (nome) => getComputedStyle(document.documentElement).getPropertyValue(nome).trim();

function desenharDias() {
  const { nome, cor } = SERIES[serieAtiva];
  el('titulo-dias').textContent = `${nome}, dia a dia`;
  const dados = {
    labels: dias.map((d) => dataCurta(d.dia)),
    datasets: [{ label: nome, data: dias.map((d) => d[serieAtiva]), backgroundColor: corDe(cor), borderRadius: 4, maxBarThickness: 28, categoryPercentage: 0.9, barPercentage: 0.85 }],
  };
  if (graficoDeDias) {
    graficoDeDias.data = dados;
    graficoDeDias.update();
    return;
  }
  graficoDeDias = new Chart(el('grafico-dias'), {
    type: 'bar',
    data: dados,
    options: {
      maintainAspectRatio: false,
      animation: false,
      interaction: { mode: 'index', intersect: false }, // basta passar pelo dia, sem mirar na barra
      scales: {
        x: { border: { color: corDe('--linha') }, grid: { display: false }, ticks: { color: corDe('--texto-suave'), maxRotation: 0, autoSkipPadding: 16 } },
        y: { beginAtZero: true, border: { display: false }, grid: { color: corDe('--linha') }, ticks: { color: corDe('--texto-suave'), maxTicksLimit: 4, precision: 0 } },
      },
      plugins: { legend: { display: false }, tooltip: { displayColors: false } },
    },
  });
}

function desenharOrigens(funis) {
  const total = (etapa) => funis.reduce((soma, f) => soma + volumeDe(f.funil, etapa), 0);
  const participacao = (etapa) => {
    const todas = total(etapa);
    return funis.map((f) => (todas === 0 ? 0 : (100 * volumeDe(f.funil, etapa)) / todas));
  };

  const cor = corDe;
  const serie = (rotulo, etapa, cor) => ({
    label: rotulo, data: participacao(etapa), backgroundColor: cor,
    maxBarThickness: 20, borderRadius: 4, categoryPercentage: 0.62, barPercentage: 0.92,
  });

  const dados = {
    labels: funis.map((f) => tituloDoFormato(f.origem)),
    datasets: [serie('Parte do alcance', 'alcance', cor('--azul')), serie('Parte das vendas', 'venda', cor('--laranja'))],
  };
  const opcoesDoGrafico = {
    indexAxis: 'y', // barras deitadas
    maintainAspectRatio: false,
    animation: false, // o número certo aparece na hora, sem esperar a barra crescer
    color: cor('--texto-suave'),
    onClick: (evento, itens) => {
      if (itens.length === 0) return;
      const { origem } = funis[itens[0].index];
      el('origem').value = el('origem').value === origem ? '' : origem; // clicar de novo volta a mostrar todos
      atualizar();
    },
    onHover: (evento, itens) => { evento.native.target.style.cursor = itens.length > 0 ? 'pointer' : 'default'; },
    scales: {
      x: { min: 0, max: 100, border: { display: false }, grid: { color: cor('--linha') },
           ticks: { color: cor('--texto-suave'), stepSize: 25, callback: (v) => `${v}%` } },
      y: { border: { color: cor('--linha') }, grid: { display: false }, ticks: { color: cor('--texto') } },
    },
    plugins: {
      legend: { position: 'top', align: 'start', labels: { boxWidth: 12, boxHeight: 12, color: cor('--texto') } },
      tooltip: { callbacks: { label: (item) => `${item.dataset.label}: ${porcento(item.raw)}` } },
    },
  };

  if (grafico) {
    grafico.data = dados;
    grafico.options = opcoesDoGrafico;
    grafico.update();
  } else {
    grafico = new Chart(el('grafico-origens'), { type: 'bar', data: dados, options: opcoesDoGrafico });
  }
  desenharTabela(funis);
}

function desenharTabela(funis) {
  const linhaDe = (celulas, tagDasOutras) => {
    const linha = document.createElement('tr');
    linha.append(...celulas.map((texto, i) => criar(i === 0 ? 'th' : tagDasOutras, '', texto)));
    return linha;
  };
  const cabecalho = document.createElement('thead');
  const corpo = document.createElement('tbody');
  if (funis.length > 0) {
    cabecalho.append(linhaDe(['Formato', ...funis[0].funil.map((e) => e.nome)], 'th'));
    corpo.append(...funis.map((f) => linhaDe([tituloDoFormato(f.origem), ...f.funil.map((e) => numero.format(e.volume))], 'td')));
  }
  el('tabela-origens').replaceChildren(cabecalho, corpo);
}

// ---------- Filtros ----------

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
    const [funil, novosDias, ...porOrigem] = await Promise.all([
      buscarFunil(el('origem').value),
      buscar(`/api/dias?${new URLSearchParams({ inicio, fim, origem: el('origem').value })}`),
      ...opcoes.origens.map(buscarFunil),
    ]);
    if (pedido !== ultimoPedido) return; // já existe um pedido mais novo
    dias = novosDias;
    desenharNumeros(funil);
    desenharDias();
    desenharFunil(funil);
    desenharOrigens(opcoes.origens.map((origem, i) => ({ origem, funil: porOrigem[i] })));
    const vazio = funil.every((etapa) => etapa.volume === 0);
    const curto = somarDias(inicio, 13) > fim;
    mostrarMensagem(
      vazio ? 'Não há dados neste período.'
        : curto ? 'Período curto: parte das vendas pode ser de pessoas que chegaram antes dele, então as porcentagens variam bastante.'
          : '');
  } catch (erro) {
    console.error(erro);
    if (pedido === ultimoPedido) mostrarMensagem('Não consegui buscar os dados. Confira se o servidor e o banco estão ligados.');
  } finally {
    if (pedido === ultimoPedido) el('resultado').classList.remove('carregando');
  }
}

async function iniciar() {
  opcoes = await prepararPagina(atualizar);
  if (!opcoes) return;
  el('origem').append(...opcoes.origens.map((origem) => new Option(tituloDoFormato(origem), origem)));
  el('origem').addEventListener('change', atualizar);
  const series = [...document.querySelectorAll('[data-serie]')];
  series.forEach((botao) => botao.addEventListener('click', () => {
    serieAtiva = botao.dataset.serie;
    series.forEach((b) => b.setAttribute('aria-pressed', String(b === botao)));
    desenharDias();
  }));
  atualizar();
}

iniciar();
