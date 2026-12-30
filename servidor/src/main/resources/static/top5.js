// Página do Top 5: os melhores de cada formato, com capa, número e o que fazer.
// O ranking é montado no servidor (TopDoFormato.java); aqui só desenhamos.
// O que a apresentação também usa fica em top.js.

let ordem = 'vendas';
let ultimoPedido = 0;

// Com até 3 conteúdos sobra espaço: a explicação aparece aberta, ao lado da capa.
function desenharItem(analise, formato, posicao, maior, comExplicacao) {
  const { resultado } = analise;
  const escolhida = ORDENS[ordem];
  const outros = ['vendas', 'leads', 'alcance'].filter((o) => o !== ordem).map((o) => {
    const { campo, um, varios } = ORDENS[o];
    return plural(resultado[campo], um, varios);
  });
  const meta = document.createElement('p');
  meta.append(criar('strong', '', 'Meta: '), analise.meta);

  // Uma barra pequena mostra a distância para o primeiro colocado.
  const trilho = criar('div', 'trilho');
  const barra = criar('div', 'barra');
  barra.style.width = `${(100 * resultado[escolhida.campo]) / maior}%`;
  trilho.append(barra);

  const capa = desenharCapa(resultado, formato, posicao);
  const texto = document.createElement('div');
  texto.append(
    criar('h3', '', resultado.titulo),
    criar('p', 'destaque', plural(resultado[escolhida.campo], escolhida.um, escolhida.varios)),
    trilho,
    criar('p', 'detalhe', outros.join(' · ')),
    criar('p', 'detalhe', `Publicado em ${dataCurta(resultado.publicadoEm)}`),
    criar('span', `selo ${analise.veredito}`, NOME_DO_VEREDITO[analise.veredito]),
  );
  if (comExplicacao) {
    const acao = document.createElement('p');
    acao.append(criar('strong', '', 'O que fazer: '), analise.acao);
    acao.className = 'explicacao';
    meta.className = 'explicacao';
    texto.append(acao, meta);
  } else {
    const fazer = document.createElement('details');
    fazer.append(criar('summary', '', 'O que fazer'), criar('p', '', analise.acao), meta);
    texto.append(fazer);
    // A capa é o que a pessoa tenta clicar primeiro. Pelo teclado, o "O que fazer" já basta.
    capa.classList.add('clicavel');
    capa.addEventListener('click', () => { fazer.open = !fazer.open; });
  }
  const item = document.createElement('li');
  item.append(capa, texto);
  return item;
}

function desenhar(tops) {
  el('resultado').replaceChildren(...tops.map((top) => {
    const secao = criar('section', 'cartao secao');
    secao.append(criar('h2', '', FORMATOS[top.formato].titulo), criar('p', 'apoio', resumoDo(top, ordem)));
    if (top.melhores.length > 0) {
      const comExplicacao = top.melhores.length <= 3;
      const maior = top.melhores[0].resultado[ORDENS[ordem].campo]; // a lista já vem do maior para o menor
      const lista = criar('ol', comExplicacao ? 'top com-explicacao' : 'top');
      lista.append(...top.melhores.map((analise, i) => desenharItem(analise, top.formato, i + 1, maior, comExplicacao)));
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

  el('apresentar').href = `apresentacao.html?${new URLSearchParams({ inicio, fim, ordem })}`;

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
