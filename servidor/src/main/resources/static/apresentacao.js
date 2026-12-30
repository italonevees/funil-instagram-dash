// Modo apresentação: as mesmas contas do dash, uma ideia por tela.
// O período e a ordem vêm do endereço, preenchido pelo botão "Apresentar" do Top 5.

const parametros = new URLSearchParams(location.search);
let telas = [];
let atual = 0;

const volumeDe = (funil, etapa) => funil.find((linha) => linha.etapa === etapa)?.volume ?? 0;

function montarTela(titulo, apoio, corpo) {
  const tela = criar('section', 'tela');
  const centro = criar('div', 'corpo');
  centro.append(corpo);
  tela.append(criar('h1', '', titulo), criar('p', 'apoio', apoio), centro);
  return tela;
}

// ---------- 1. Resumo ----------

function telaDeResumo(funil, porOrigem) {
  const vendas = volumeDe(funil, 'venda');
  const linhas = porOrigem
    .map(({ origem, funil: f }) => ({ nome: nomeDaOrigem(FORMATOS[origem]?.varios ?? origem), vendas: volumeDe(f, 'venda') }))
    .sort((a, b) => b.vendas - a.vendas);
  const maior = linhas[0]?.vendas ?? 0;
  const lideres = linhas.filter((l) => l.vendas === maior).map((l) => l.nome);
  let titulo = `${lideres[0]} trouxeram ${numero.format(maior)} das ${plural(vendas, 'venda', 'vendas')}`;
  if (vendas === 0) titulo = 'Nenhuma venda no período';
  else if (lideres.length > 1) titulo = `${lideres.join(' e ')} empataram em vendas`;

  const numeros = document.createElement('dl');
  for (const [nome, etapa] of [['Alcance', 'alcance'], ['Leads', 'lead'], ['Vendas', 'venda']]) {
    const grupo = document.createElement('div');
    grupo.append(criar('dt', '', nome), criar('dd', '', numero.format(volumeDe(funil, etapa))));
    numeros.append(grupo);
  }
  const lista = document.createElement('ul');
  lista.append(...linhas.map((l) => {
    const item = document.createElement('li');
    const topo = criar('div', 'topo');
    topo.append(criar('strong', '', l.nome), criar('span', '', plural(l.vendas, 'venda', 'vendas')));
    const trilho = criar('div', 'trilho');
    const barra = criar('div', 'barra');
    barra.style.width = `${maior === 0 ? 0 : (100 * l.vendas) / maior}%`;
    trilho.append(barra);
    item.append(topo, trilho);
    return item;
  }));
  const corpo = criar('div', 'resumo');
  corpo.append(numeros, lista);
  return montarTela(titulo, 'Resultado do Instagram no período', corpo);
}

// ---------- 2 a 4. Melhores de cada formato ----------

function telaDoFormato(top, ordem) {
  const { campo, um, varios } = ORDENS[ordem];
  // Com poucos conteúdos sobra espaço: ao lado de cada capa entram o porquê e o que fazer.
  const comExplicacao = top.melhores.length <= 3;
  const lista = criar('ol', comExplicacao ? 'vitrine com-explicacao' : 'vitrine');
  lista.append(...top.melhores.map(({ resultado, motivo, acao, meta }, i) => {
    const item = criar('li', `${top.formato}-li`);
    const texto = document.createElement('div');
    texto.append(criar('h2', '', resultado.titulo), criar('p', 'destaque', plural(resultado[campo], um, varios)));
    if (comExplicacao) {
      const comRotulo = (rotulo, conteudo) => {
        const p = document.createElement('p');
        p.append(criar('strong', '', `${rotulo}: `), conteudo);
        return p;
      };
      texto.append(
        comRotulo('Por quê', motivo),
        comRotulo('O que fazer', acao),
        comRotulo('Meta', meta),
      );
    }
    item.append(desenharCapa(resultado, top.formato, i + 1), texto);
    return item;
  }));
  const medida = { vendas: 'em vendas', leads: 'em leads', cliques: 'em cliques', alcance: 'em alcance' }[ordem];
  return montarTela(`${FORMATOS[top.formato].titulo}: os melhores ${medida}`, resumoDo(top, ordem), lista);
}

// ---------- 5. Replicar e evitar ----------

function telaDeDecisao(paineis) {
  // Um de cada formato: o painel vem do melhor para o pior, então o primeiro e o último são os extremos.
  const escolher = (veredito, qual) => paineis.flatMap((painel) => {
    const analise = painel.conteudos.filter((c) => c.veredito === veredito).at(qual);
    return analise ? [{ analise, formato: painel.formato }] : [];
  });
  const contar = (veredito) => paineis.flatMap((p) => p.conteudos).filter((c) => c.veredito === veredito).length;

  const coluna = (veredito, nome, qual, vazio) => {
    const secao = document.createElement('section');
    const escolhidos = escolher(veredito, qual);
    const lista = document.createElement('ul');
    lista.append(...escolhidos.map(({ analise, formato }) => {
      const texto = document.createElement('div');
      texto.append(
        criar('h2', '', analise.resultado.titulo),
        criar('p', 'detalhe', `${nomeDaOrigem(FORMATOS[formato].um)} · ${analise.motivo}`),
      );
      const item = document.createElement('li');
      item.append(desenharCapa(analise.resultado, formato, null), texto);
      return item;
    }));
    const outros = contar(veredito) - escolhidos.length;
    secao.append(criar('span', `selo ${veredito}`, nome), lista);
    if (escolhidos.length === 0) secao.append(criar('p', 'detalhe', vazio));
    if (outros > 0) secao.append(criar('p', 'detalhe', `E mais ${numero.format(outros)} na página O que replicar.`));
    return secao;
  };
  const corpo = criar('div', 'colunas');
  corpo.append(
    coluna('REPLICAR', 'Replicar', 0, 'Nenhum conteúdo se destacou o bastante no período.'),
    coluna('EVITAR', 'Evitar', -1, 'Nenhum conteúdo ficou muito abaixo da média.'),
  );
  return montarTela('O que replicar e o que evitar', 'Um exemplo de cada formato, comparado com a média dele', corpo);
}

// ---------- 6. Ações por área ----------

function telaDeAcoes(plano, abertas, periodo) {
  const areas = plano.areas.filter((area) => area.acoes.length > 0);
  const corpo = criar('div', 'areas');
  corpo.append(...areas.map((area) => {
    const lista = document.createElement('ul');
    lista.append(...area.acoes.map((acao) => {
      const meta = criar('p', 'meta');
      meta.append(criar('strong', '', 'Meta: '), acao.meta);
      const item = document.createElement('li');
      item.append(criar('h3', '', acao.fazer), criar('p', 'detalhe', acao.porque), meta,
        desenharCompromisso(acao, abertas, periodo));
      return item;
    }));
    const secao = document.createElement('section');
    secao.append(criar('h2', '', area.nome), lista);
    return secao;
  }));
  if (areas.length === 0) corpo.append(criar('p', '', 'Ainda não há dados suficientes para recomendar ações.'));
  return montarTela('O que cada área faz agora', 'Toda ação tem um motivo e uma meta', corpo);
}

// ---------- Navegação ----------

function irPara(posicao) {
  if (telas.length === 0) return;
  atual = Math.min(Math.max(posicao, 0), telas.length - 1);
  telas.forEach((tela, i) => { tela.hidden = i !== atual; });
  el('telas').scrollTop = 0;
  el('posicao').textContent = `${atual + 1} de ${telas.length}`;
  el('anterior').disabled = atual === 0;
  el('proxima').disabled = atual === telas.length - 1;
  history.replaceState(null, '', `${location.search}#${atual + 1}`); // recarregar volta para a mesma tela
}

function ligarNavegacao() {
  el('anterior').addEventListener('click', () => irPara(atual - 1));
  el('proxima').addEventListener('click', () => irPara(atual + 1));
  document.addEventListener('keydown', (evento) => {
    if (evento.ctrlKey || evento.metaKey || evento.altKey) return;
    // PageUp e PageDown são o que os controles de apresentação enviam
    const destino = {
      ArrowRight: atual + 1, PageDown: atual + 1, ArrowLeft: atual - 1, PageUp: atual - 1, Home: 0, End: telas.length - 1,
    }[evento.key];
    if (destino === undefined) return;
    evento.preventDefault();
    irPara(destino);
  });
  const botao = el('tela-cheia');
  botao.hidden = !document.fullscreenEnabled;
  botao.addEventListener('click', () => {
    if (document.fullscreenElement) document.exitFullscreen();
    else document.documentElement.requestFullscreen().catch(console.error);
  });
  document.addEventListener('fullscreenchange', () => {
    botao.textContent = document.fullscreenElement ? 'Sair da tela cheia' : 'Tela cheia';
  });
}

async function iniciar() {
  ligarNavegacao();
  try {
    const opcoes = await buscar('/api/filtros');
    el('aviso-exemplo').hidden = !opcoes.dadosDeExemplo;
    const fim = parametros.get('fim') || opcoes.ultimoDia || paraTexto(new Date());
    const inicio = parametros.get('inicio') || somarDias(fim, -29);
    const ordem = ORDENS[parametros.get('ordem')] ? parametros.get('ordem') : 'vendas';
    el('periodo').textContent = `${dataCurta(inicio)} a ${dataCurta(fim)}`;

    const periodo = new URLSearchParams({ inicio, fim });
    const [funil, porOrigem, tops, paineis, plano, abertas] = await Promise.all([
      buscar(`/api/funil?${periodo}`),
      Promise.all(opcoes.origens.map(async (origem) => ({
        origem, funil: await buscar(`/api/funil?${periodo}&${new URLSearchParams({ origem })}`),
      }))),
      buscar(`/api/top?${periodo}&ordem=${ordem}`),
      Promise.all(Object.keys(FORMATOS).map((formato) => buscar(`/api/conteudos?${periodo}&formato=${formato}`))),
      buscar(`/api/plano?${periodo}`),
      chavesEmAberto(),
    ]);
    telas = [
      telaDeResumo(funil, porOrigem),
      ...tops.map((top) => telaDoFormato(top, ordem)),
      telaDeDecisao(paineis),
      telaDeAcoes(plano, abertas, { inicio, fim }),
    ];
    el('telas').append(...telas);
    irPara((Number(location.hash.slice(1)) || 1) - 1);
  } catch (erro) {
    console.error(erro);
    mostrarMensagem('Não consegui montar a apresentação. Confira se o servidor e o banco estão ligados e se o período é válido.');
  }
}

iniciar();
