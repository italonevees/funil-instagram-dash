// Página do funil. Caminho dos dados: filtros -> buscar na API -> desenhar na tela.
// As funções usadas por todas as páginas ficam em comum.js.

const O_QUE_E = {
  alcance: 'Viram o conteúdo',
  visita_perfil: 'Entraram no perfil',
  clique_link: 'Tocaram no link',
  lead: 'Demonstraram interesse',
  conversa: 'Falaram com a equipe',
  venda: 'Compraram',
};

// A mesma fonte do resto da página
Chart.defaults.font.family = 'system-ui, -apple-system, "Segoe UI", sans-serif';
Chart.defaults.font.size = 13;

let opcoes;          // o que veio de /api/filtros
let grafico;         // o gráfico do Chart.js, criado uma vez e depois atualizado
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
  const linhas = funil.map((etapa, posicao) => {
    const linha = document.createElement('li');
    const medida = criar('div', 'medida');
    const nome = criar('span', 'nome', etapa.nome);
    nome.append(criar('small', '', O_QUE_E[etapa.etapa]));

    if (posicao === 0) {
      medida.append(criar('span', 'inicio', 'Início do funil'));
    } else {
      const trilho = criar('div', 'trilho');
      const barra = criar('div', 'barra');
      barra.style.width = `${Math.min(etapa.conversaoPct ?? 0, 100)}%`;
      trilho.append(barra);
      medida.append(trilho);
      const anterior = funil[posicao - 1];
      linha.title = `${numero.format(etapa.volume)} de ${numero.format(anterior.volume)} (${anterior.nome})`;
    }

    linha.append(
      nome,
      criar('span', 'volume', numero.format(etapa.volume)),
      medida,
      criar('span', 'taxa', posicao === 0 ? '' : porcento(etapa.conversaoPct)),
    );
    return linha;
  });
  el('funil').replaceChildren(...linhas);
}

function desenharOrigens(funis) {
  const total = (etapa) => funis.reduce((soma, f) => soma + volumeDe(f.funil, etapa), 0);
  const participacao = (etapa) => {
    const todas = total(etapa);
    return funis.map((f) => (todas === 0 ? 0 : (100 * volumeDe(f.funil, etapa)) / todas));
  };

  const cor = (nome) => getComputedStyle(document.documentElement).getPropertyValue(nome).trim();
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
    const [funil, ...porOrigem] = await Promise.all([buscarFunil(el('origem').value), ...opcoes.origens.map(buscarFunil)]);
    if (pedido !== ultimoPedido) return; // já existe um pedido mais novo
    desenharNumeros(funil);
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
  atualizar();
}

iniciar();
