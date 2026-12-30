// Página do Top 5: os melhores de cada formato, com capa, número e o que fazer.
// O ranking é montado no servidor (TopDoFormato.java); aqui só desenhamos.
// O que a apresentação também usa fica em top.js.

let ordem = 'vendas';
let ultimoPedido = 0;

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
    secao.append(criar('h2', '', FORMATOS[top.formato].titulo), criar('p', 'apoio', resumoDo(top, ordem)));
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
