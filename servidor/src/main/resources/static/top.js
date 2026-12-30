// O que o Top 5, a apresentação e os caminhos usam: nomes, frase de resumo e capa.

const FORMATOS = {
  reels: { titulo: 'Reels', um: 'reel', varios: 'reels' },
  post: { titulo: 'Posts', um: 'post', varios: 'posts' },
  stories: { titulo: 'Stories', um: 'story', varios: 'stories' },
};
// campo: onde está o número; fizeram: como contar quantos tiveram resultado
const ORDENS = {
  vendas: { campo: 'vendas', um: 'venda', varios: 'vendas', fizeram: ['trouxe venda', 'trouxeram venda'] },
  leads: { campo: 'leads', um: 'lead', varios: 'leads', fizeram: ['trouxe lead', 'trouxeram leads'] },
  cliques: { campo: 'cliques', um: 'clique', varios: 'cliques', fizeram: ['levou ao link', 'levaram ao link'] },
  alcance: { campo: 'alcance', um: 'de alcance', varios: 'de alcance', fizeram: ['teve alcance', 'tiveram alcance'] },
};

function resumoDo(top, ordem) {
  const nome = FORMATOS[top.formato];
  if (top.publicados === 0) return `Nenhum ${nome.um} publicado no período.`;
  if (!top.informado) {
    return `Ainda não há cliques: o Instagram não informa quantos cada ${nome.um} trouxe. Use os links com código da página Caminhos.`;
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
