// Página do Top 5: os melhores de cada formato, com capa, número e o que fazer.
// O ranking é montado no servidor (TopDoFormato.java); aqui só desenhamos.

const FORMATOS = {
  reels: { titulo: 'Reels', um: 'reel', varios: 'reels' },
  post: { titulo: 'Posts', um: 'post', varios: 'posts' },
  stories: { titulo: 'Stories', um: 'story', varios: 'stories' },
};
// campo: onde está o número; fizeram: como contar quantos tiveram resultado
const ORDENS = {
  vendas: { campo: 'vendas', um: 'venda', varios: 'vendas', fizeram: ['trouxe venda', 'trouxeram venda'] },
  leads: { campo: 'leads', um: 'lead', varios: 'leads', fizeram: ['trouxe lead', 'trouxeram leads'] },
  cliques: { campo: 'toquesLink', um: 'clique', varios: 'cliques', fizeram: ['levou ao link', 'levaram ao link'] },
  alcance: { campo: 'alcance', um: 'de alcance', varios: 'de alcance', fizeram: ['teve alcance', 'tiveram alcance'] },
};

let ordem = 'vendas';
let ultimoPedido = 0;

function resumoDo(top) {
  const nome = FORMATOS[top.formato];
  if (top.publicados === 0) return `Nenhum ${nome.um} publicado no período.`;
  if (!top.informado) {
    return `O Instagram não informa quantos cliques cada ${nome.um} trouxe. Compare por vendas ou leads.`;
  }
  const { fizeram } = ORDENS[ordem];
  if (top.comResultado === 0) return `Nenhum dos ${plural(top.publicados, nome.um, nome.varios)} ${fizeram[0]}.`;
  // Todo conteúdo tem algum alcance: contar quantos tiveram não diria nada.
  const contagem = ordem === 'alcance'
    ? `${plural(top.publicados, nome.um, nome.varios)} no período.`
    : `${numero.format(top.comResultado)} de ${plural(top.publicados, nome.um, nome.varios)} `
      + `${top.comResultado === 1 ? fizeram[0] : fizeram[1]}.`;
  return top.comResultado > top.melhores.length ? `${contagem} Estes são os ${top.melhores.length} melhores.` : contagem;
}

function desenharCapa(resultado, formato, posicao) {
  const capa = criar('div', `capa ${formato}`);
  // Sem capa, ou se a imagem falhar, o título ocupa o lugar dela.
  const semImagem = () => criar('span', 'sem-imagem', resultado.titulo);
  if (resultado.capa) {
    const imagem = document.createElement('img');
    imagem.alt = ''; // o título já vem escrito logo abaixo
    imagem.addEventListener('error', () => imagem.replaceWith(semImagem()));
    imagem.src = resultado.capa;
    capa.append(imagem);
  } else {
    capa.append(semImagem());
  }
  capa.append(criar('span', 'posicao', String(posicao)));
  return capa;
}

function desenharItem(analise, formato, posicao) {
  const { resultado } = analise;
  const escolhida = ORDENS[ordem];
  const outros = ['vendas', 'leads', 'alcance'].filter((o) => o !== ordem).map((o) => {
    const { campo, um, varios } = ORDENS[o];
    return plural(resultado[campo], um, varios);
  });
  const fazer = document.createElement('details');
  const meta = document.createElement('p');
  meta.append(criar('strong', '', 'Meta: '), analise.meta);
  fazer.append(criar('summary', '', 'O que fazer'), criar('p', '', analise.acao), meta);

  const item = document.createElement('li');
  item.append(
    desenharCapa(resultado, formato, posicao),
    criar('h3', '', resultado.titulo),
    criar('p', 'destaque', plural(resultado[escolhida.campo], escolhida.um, escolhida.varios)),
    criar('p', 'detalhe', outros.join(' · ')),
    criar('p', 'detalhe', `Publicado em ${dataCurta(resultado.publicadoEm)}`),
    criar('span', `selo ${analise.veredito}`, NOME_DO_VEREDITO[analise.veredito]),
    fazer,
  );
  return item;
}

function desenhar(tops) {
  el('resultado').replaceChildren(...tops.map((top) => {
    const secao = criar('section', 'cartao secao');
    secao.append(criar('h2', '', FORMATOS[top.formato].titulo), criar('p', 'apoio', resumoDo(top)));
    if (top.melhores.length > 0) {
      const lista = criar('ol', 'top');
      lista.append(...top.melhores.map((analise, i) => desenharItem(analise, top.formato, i + 1)));
      secao.append(lista);
    }
    return secao;
  }));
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
    const tops = await buscar(`/api/top?${new URLSearchParams({ inicio, fim, ordem })}`);
    if (pedido !== ultimoPedido) return; // já existe um pedido mais novo
    mostrarMensagem('');
    desenhar(tops);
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
  const botoes = [...document.querySelectorAll('[data-ordem]')];
  botoes.forEach((botao) => botao.addEventListener('click', () => {
    ordem = botao.dataset.ordem;
    botoes.forEach((b) => b.setAttribute('aria-pressed', String(b === botao)));
    atualizar();
  }));
  atualizar();
}

iniciar();
