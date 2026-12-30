package br.com.funil.servidor.caminhos;

import java.util.List;

import br.com.funil.servidor.acoes.Sugestao;

/** O que a tela de caminhos mostra. */
public record PainelDeCaminhos(long leads, long vendas, long leadsSemOrigem, long vendasSemOrigem,
		List<Rota> rotas) {

	/** Como veio do banco. O caminho é nulo quando não sabemos por onde a pessoa chegou. */
	public record Resultado(String formato, String caminho, long leads, long vendas) {
	}

	/** Um conteúdo que vendeu por uma rota. */
	public record Destaque(String formato, String caminho, String titulo, long vendas) {
	}

	/**
	 * Do número à ação, para um formato e um caminho.
	 *
	 * @param sugestao só existe quando há algo para mudar: ampliar ou rever
	 */
	public record Rota(String formato, String caminho, long leads, long vendas, double vendasPorCem,
			Situacao situacao, String motivo, String acao, String meta, List<Destaque> destaques,
			Sugestao sugestao) {
	}

	public enum Situacao {
		AMPLIAR, MANTER, REVER, AGUARDAR
	}

	/** O link com código de um conteúdo, pronto para usar. */
	public record LinkPronto(String formato, String titulo, String caminho, String codigo, String endereco,
			long cliques) {
	}

}
