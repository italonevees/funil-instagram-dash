package br.com.funil.servidor.conteudos;

import java.util.List;

/** Tudo o que a tela de conteúdos mostra para um formato. */
public record PainelDeConteudos(String formato, double leadsPorMilNormal, List<Analise> conteudos,
		List<Padrao> padroes, Cobertura cobertura) {

	/** Do número à ação: o resultado, o porquê, o que fazer e como saber se funcionou. */
	public record Analise(ResultadoDoConteudo resultado, double leadsPorMil, Veredito veredito, String motivo,
			String acao, String meta) {
	}

	/** O desempenho somado de todos os conteúdos com o mesmo tema, gancho ou chamada. */
	public record Padrao(String dimensao, String valor, int conteudos, long alcance, long leads, long vendas,
			double leadsPorMil) {
	}

	/** De quantos leads sabemos qual conteúdo os trouxe. */
	public record Cobertura(long leads, long identificados) {
	}

}
