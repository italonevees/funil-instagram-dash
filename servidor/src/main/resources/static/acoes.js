// Página de ações: da decisão do time ao resultado.
// Quem confere a meta é o servidor (AvaliadorDeAcoes.java); aqui só desenhamos.

const COLUNAS = [
  { situacao: 'A_FAZER', nome: 'A fazer', vazio: 'Escolha uma sugestão abaixo.' },
  { situacao: 'FAZENDO', nome: 'Fazendo', vazio: 'Nada em andamento.' },
  { situacao: 'FEITA', nome: 'Feitas', vazio: 'O resultado aparece aqui.' },
];
const ESTADOS = { ACOMPANHANDO: 'Ainda há poucos dados', BATEU: 'Bateu a meta', NAO_BATEU: 'Não bateu a meta' };

let area = '';
let periodo;

function avisar(texto, desfazer) {
  mostrarMensagem(texto);
  if (!desfazer) return;
  const botao = criar('button', 'botao-leve', 'Desfazer');
  botao.type = 'button';
  botao.addEventListener('click', desfazer);
  el('mensagem').append(botao);
}

async function mudar(acao, situacao, aviso, conteudo = null) {
  try {
    await enviar('PATCH', `/api/acoes/${acao.id}`, { situacao, conteudo });
    await atualizar();
    // Tirar por engano não pode custar o histórico: a ação continua guardada.
    avisar(aviso, situacao === 'DESCARTADA' ? () => mudar(acao, acao.situacao, 'A ação voltou para a lista.') : null);
  } catch (erro) {
    console.error(erro);
    avisar('Não consegui guardar a mudança. Recarregue a página e tente de novo.');
  }
}

function criarBotao(texto, aoClicar, classe = 'botao-leve') {
  const botao = criar('button', classe, texto);
  botao.type = 'button';
  botao.addEventListener('click', () => { botao.disabled = true; aoClicar(); });
  return botao;
}

// Em algumas ações o resultado está em um conteúdo novo, e só o time sabe qual é.
function escolherConteudo(acao) {
  if (acao.opcoes.length === 0) return null;
  const lista = document.createElement('select');
  lista.append(new Option('Escolher', ''), ...acao.opcoes.map((o) => new Option(`${dataCurta(o.publicadoEm)} · ${o.titulo}`, o.id)));
  const rotulo = criar('label', '', 'Qual conteúdo saiu desta ação?');
  rotulo.append(lista);
  return { rotulo, valor: () => (lista.value ? Number(lista.value) : null), lista };
}

function desenharResultado(acao) {
  const { resultado } = acao;
  const partes = [criar('p', `selo ${resultado.estado}`, ESTADOS[resultado.estado])];
  const numeros = document.createElement('dl');
  numeros.append(criar('dt', '', 'Antes'), criar('dd', '', resultado.antes));
  if (resultado.depois) numeros.append(criar('dt', '', 'Depois'), criar('dd', '', resultado.depois));
  partes.push(numeros);
  if (acao.conteudo) partes.push(criar('p', 'detalhe', `Conteúdo novo: ${acao.conteudo}`));
  if (resultado.progresso !== null) {
    const trilho = criar('div', 'trilho');
    const barra = criar('div', 'barra');
    barra.style.width = `${resultado.progresso}%`;
    trilho.setAttribute('role', 'progressbar');
    trilho.setAttribute('aria-label', 'Dados que já chegaram');
    trilho.setAttribute('aria-valuenow', String(resultado.progresso));
    trilho.append(barra);
    partes.push(trilho);
  }
  if (resultado.explicacao) partes.push(criar('p', 'detalhe', resultado.explicacao));
  if (resultado.proximoPasso) {
    const passo = criar('p');
    passo.append(criar('strong', '', 'E agora: '), resultado.proximoPasso);
    partes.push(passo);
  }
  return partes;
}

function desenharAcao(acao) {
  const cartao = criar('li', 'cartao');
  const meta = criar('p');
  meta.append(criar('strong', '', 'Meta: '), acao.meta);
  cartao.append(criar('span', 'detalhe', acao.area), criar('h3', '', acao.fazer));

  const botoes = criar('div', 'botoes');
  const tirar = () => criarBotao('Tirar da lista', () => mudar(acao, 'DESCARTADA', 'A ação saiu da lista.'));
  if (acao.situacao === 'A_FAZER') {
    cartao.append(criar('p', 'detalhe', acao.porque), meta, criar('p', 'detalhe', `Decidido em ${dataCurta(acao.criadaEm)}`));
    botoes.append(criarBotao('Começar', () => mudar(acao, 'FAZENDO', 'A ação foi para Fazendo.'), 'botao-leve principal'), tirar());
  } else if (acao.situacao === 'FAZENDO') {
    cartao.append(criar('p', 'detalhe', acao.porque), meta);
    const escolha = acao.precisaDeConteudo ? escolherConteudo(acao) : null;
    if (escolha) cartao.append(escolha.rotulo);
    else if (acao.precisaDeConteudo) cartao.append(criar('p', 'detalhe', 'Quando o conteúdo for publicado, ele aparece aqui para você indicar.'));
    botoes.append(
      criarBotao('Marcar como feita', () => mudar(acao, 'FEITA', 'Feita. A partir de agora o dash confere o resultado.', escolha?.valor() ?? null), 'botao-leve principal'),
      criarBotao('Voltar', () => mudar(acao, 'A_FAZER', 'A ação voltou para A fazer.')),
    );
  } else {
    cartao.append(meta, criar('p', 'detalhe', `Feita em ${dataCurta(acao.feitaEm)}`), ...desenharResultado(acao));
    const escolha = acao.precisaDeConteudo && !acao.conteudo ? escolherConteudo(acao) : null;
    if (escolha) {
      escolha.lista.addEventListener('change', () => {
        if (escolha.valor()) mudar(acao, 'FEITA', 'Conteúdo indicado.', escolha.valor());
      });
      cartao.append(escolha.rotulo);
    }
    if (acao.emAberto) botoes.append(criarBotao('Voltar para Fazendo', () => mudar(acao, 'FAZENDO', 'A ação voltou para Fazendo. A contagem recomeça quando ela for feita.')));
    else botoes.append(tirar());
  }
  cartao.append(botoes);
  return cartao;
}

function desenharQuadro(acoes) {
  el('quadro').replaceChildren(...COLUNAS.map(({ situacao, nome, vazio }) => {
    const daColuna = acoes.filter((a) => a.situacao === situacao && (area === '' || a.area === area));
    const titulo = criar('h2', '', `${nome} `);
    titulo.append(criar('span', '', numero.format(daColuna.length)));
    const lista = document.createElement('ul');
    lista.append(...daColuna.map(desenharAcao));
    const coluna = document.createElement('section');
    coluna.append(titulo, daColuna.length > 0 ? lista : criar('p', 'vazio', vazio));
    return coluna;
  }));
}

function desenharSugestoes(plano, abertas) {
  const itens = plano.areas.filter((a) => area === '' || a.nome === area)
    .flatMap((a) => a.acoes.map((sugestao) => {
      const texto = document.createElement('div');
      const meta = criar('p', 'detalhe');
      meta.append(criar('strong', '', 'Meta: '), sugestao.meta);
      texto.append(criar('h3', '', sugestao.fazer), criar('p', 'detalhe', sugestao.porque), meta,
        desenharCompromisso(sugestao, abertas, periodo, async () => {
          await atualizar();
          avisar('A ação entrou em A fazer.');
        }));
      const linha = document.createElement('li');
      linha.append(criar('strong', '', a.nome), texto);
      return linha;
    }));
  el('sugestoes').replaceChildren(...(itens.length > 0 ? itens : [criar('li', '', 'Ainda não há dados suficientes para sugerir ações.')]));
}

async function atualizar() {
  const [acoes, plano] = await Promise.all([buscar('/api/acoes'), buscar(`/api/plano?${new URLSearchParams(periodo)}`)]);
  desenharQuadro(acoes);
  desenharSugestoes(plano, new Set(acoes.filter((a) => a.emAberto).map((a) => a.chave)));
  el('resultado').hidden = false;
}

async function iniciar() {
  try {
    const opcoes = await buscar('/api/filtros');
    el('aviso-exemplo').hidden = !opcoes.dadosDeExemplo;
    const fim = opcoes.ultimoDia ?? paraTexto(new Date());
    periodo = { inicio: somarDias(fim, -29), fim };
    el('periodo').textContent = `Do plano dos últimos 30 dias com dados: ${dataCurta(periodo.inicio)} a ${dataCurta(fim)}. As páginas O que replicar e De onde vem a venda têm mais.`;
    await atualizar();
    const botoes = [...document.querySelectorAll('[data-area]')];
    botoes.forEach((botao) => botao.addEventListener('click', () => {
      area = botao.dataset.area;
      botoes.forEach((b) => b.setAttribute('aria-pressed', String(b === botao)));
      mostrarMensagem('');
      atualizar().catch(falhou);
    }));
  } catch (erro) {
    falhou(erro);
  }
}

function falhou(erro) {
  console.error(erro);
  mostrarMensagem('Não consegui buscar os dados. Confira se o servidor e o banco estão ligados.');
}

iniciar();
