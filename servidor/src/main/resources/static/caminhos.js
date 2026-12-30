// Página de caminhos: por onde a venda chega, o que fazer e os links com código.
// A análise é feita no servidor (AnalisadorDeCaminhos.java); aqui só desenhamos.

const SITUACOES = { AMPLIAR: 'Ampliar', MANTER: 'Manter', REVER: 'Rever', AGUARDAR: 'Aguardar' };
const NOME_DO_CAMINHO = { link: 'Link', direct: 'Direct', bio: 'Bio' };
let ultimoPedido = 0;

function nomeDaRota(formato, caminho) {
  const inicio = nomeDaOrigem(FORMATOS[formato]?.um ?? formato);
  const meio = {
    link: 'link',
    direct: formato === 'stories' ? 'resposta → direct' : 'comentário → direct',
    bio: 'perfil → link da bio',
  }[caminho];
  return `${inicio} → ${meio} → compra`;
}

function desenharRotas(painel, abertas, periodo) {
  const { rotas } = painel;
  const comVenda = rotas.some((r) => r.vendas > 0); // as rotas já vêm da que mais vendeu para a que menos vendeu
  el('titulo-rotas').textContent = !comVenda
    ? 'Nenhuma venda com caminho conhecido no período'
    : `O que mais vende: ${nomeDaRota(rotas[0].formato, rotas[0].caminho).toLowerCase()}, com ${numero.format(rotas[0].vendas)} de ${plural(painel.vendas, 'venda', 'vendas')}`;
  const semOrigem = painel.leadsSemOrigem === 0
    ? 'Todos os leads têm origem conhecida.'
    : `Sem origem conhecida: ${plural(painel.leadsSemOrigem, 'lead', 'leads')} e ${plural(painel.vendasSemOrigem, 'venda', 'vendas')}.`;
  el('resumo').textContent = `${plural(painel.leads, 'lead chegou', 'leads chegaram')} no período. As vendas são as que eles fizeram até hoje. ${semOrigem}`;

  el('cartao-das-rotas').hidden = rotas.length === 0;
  prepararMapa(rotas);

  const maior = Math.max(...rotas.map((r) => r.vendas), 0);
  const desenharRota = (r) => {
    const comRotulo = (rotulo, conteudo, classe) => {
      const p = criar('p', classe);
      p.append(criar('strong', '', `${rotulo}: `), conteudo);
      return p;
    };
    const trilho = criar('div', 'trilho');
    const barra = criar('div', 'barra');
    barra.style.width = `${maior === 0 ? 0 : (100 * r.vendas) / maior}%`;
    if (r.vendas > 0) trilho.append(barra);
    const texto = document.createElement('div');
    texto.append(
      criar('h4', '', nomeDaRota(r.formato, r.caminho)),
      criar('p', 'numeros-da-rota', `${plural(r.vendas, 'venda', 'vendas')} de ${plural(r.leads, 'lead', 'leads')}`),
      trilho,
      criar('p', 'detalhe', r.motivo),
      comRotulo('O que fazer', r.acao),
      comRotulo('Meta', r.meta, 'detalhe'),
    );
    if (r.destaques.length > 0) {
      const lista = r.destaques.slice(0, 3).map((d) => `${d.titulo} (${numero.format(d.vendas)})`).join(', ');
      texto.append(comRotulo('Quem mais vendeu por aqui', lista, 'detalhe'));
    }
    if (r.sugestao) texto.append(desenharCompromisso(r.sugestao, abertas, periodo));
    const linha = document.createElement('li');
    linha.id = `rota-${r.formato}-${r.caminho}`;
    linha.append(criar('span', `selo ${r.situacao}`, SITUACOES[r.situacao]), texto);
    return linha;
  };

  // Um grupo por formato, começando pelo que mais vendeu
  const vendasDo = (formato) => rotas.filter((r) => r.formato === formato).reduce((soma, r) => soma + r.vendas, 0);
  const formatos = [...new Set(rotas.map((r) => r.formato))].sort((a, b) => vendasDo(b) - vendasDo(a));
  el('rotas').replaceChildren(...formatos.map((formato) => {
    const lista = criar('ul', 'plano');
    lista.append(...rotas.filter((r) => r.formato === formato).map(desenharRota));
    const grupo = document.createElement('section');
    grupo.append(criar('h3', '', tituloDoFormato(formato)), lista);
    return grupo;
  }));
}

function desenharLinks(links) {
  const cabecalho = document.createElement('tr');
  cabecalho.append(criar('th', 'texto', 'Conteúdo'),
    ...['Formato', 'Onde usar', 'Código', 'Cliques', ''].map((nome) => criar('th', '', nome)));
  const topo = document.createElement('thead');
  topo.append(cabecalho);
  const corpo = document.createElement('tbody');
  corpo.append(...links.map((link) => {
    const botao = criar('button', '', 'Copiar link');
    botao.type = 'button';
    botao.setAttribute('aria-label', `Copiar o link de ${link.titulo}`);
    botao.addEventListener('click', async () => {
      try {
        await navigator.clipboard.writeText(location.origin + link.endereco);
        botao.textContent = 'Copiado';
      } catch (erro) {
        console.error(erro);
        botao.textContent = 'Não copiou';
      }
      setTimeout(() => { botao.textContent = 'Copiar link'; }, 2000);
    });
    const copiar = document.createElement('td');
    copiar.append(botao);
    const codigo = document.createElement('td');
    const abrir = criar('a', '', link.codigo);
    abrir.href = link.endereco;
    abrir.target = '_blank';
    abrir.rel = 'noopener';
    codigo.append(abrir);
    const linha = document.createElement('tr');
    linha.append(
      criar('th', 'texto', link.titulo),
      criar('td', '', nomeDaOrigem(FORMATOS[link.formato].um)),
      criar('td', '', NOME_DO_CAMINHO[link.caminho]),
      codigo,
      criar('td', '', numero.format(link.cliques)),
      copiar,
    );
    return linha;
  }));
  el('links').replaceChildren(topo, corpo);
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
    const periodo = new URLSearchParams({ inicio, fim });
    const [painel, links, abertas] = await Promise.all([
      buscar(`/api/caminhos?${periodo}`), buscar(`/api/links?${periodo}`), chavesEmAberto(),
    ]);
    if (pedido !== ultimoPedido) return; // já existe um pedido mais novo
    const vazio = painel.rotas.length === 0 && links.length === 0;
    el('resultado').hidden = vazio;
    mostrarMensagem(vazio ? 'Nenhum lead ou conteúdo no período.' : '');
    if (vazio) return;
    desenharRotas(painel, abertas, { inicio, fim });
    desenharLinks(links);
  } catch (erro) {
    console.error(erro);
    if (pedido === ultimoPedido) mostrarMensagem('Não consegui buscar os dados. Confira se o servidor e o banco estão ligados.');
  } finally {
    if (pedido === ultimoPedido) el('resultado').classList.remove('carregando');
  }
}

async function iniciar() {
  if (await prepararPagina(atualizar)) atualizar();
}

iniciar();
