package br.com.funil.servidor.acoes;

/**
 * A meta de uma sugestão, escrita de um jeito que o sistema consegue conferir depois.
 *
 * "Parte" e "total" mudam de sentido conforme o tipo. Em VENDAS_DO_CAMINHO, por exemplo,
 * parte são as vendas e total são os leads: 3 vendas em 11 leads.
 *
 * @param chave identifica a sugestão: a mesma chave é a mesma ação, mesmo em outro período
 * @param conteudoBase o conteúdo que inspirou a ação, ou nulo
 */
public record Medida(String chave, String area, Tipo tipo, String formato, String caminho, Long conteudoBase,
		long antesParte, long antesTotal, long metaParte, long metaTotal, long metaVendas) {

	public static final String SOCIAL_MEDIA = "Social media";
	public static final String COPY = "Copy";
	public static final String PERFIL_E_PAGINAS = "Perfil e páginas";

	/** Um conteúdo novo pode ser comparado quando chega a 80% do alcance do que o inspirou. */
	private static final double ALCANCE_PARECIDO = 0.8;
	private static final long VISITAS_PARA_CONCLUIR = 1000;
	private static final long CLIQUES_PARA_CONCLUIR = 200;
	private static final long CONTEUDOS_PARA_CONCLUIR = 10;

	public enum Tipo {
		/** Vendas entre os próximos leads de um formato e caminho. */
		VENDAS_DO_CAMINHO,
		/** Vendas entre os próximos leads que um conteúdo já publicado trouxer. */
		VENDAS_DO_CONTEUDO,
		/** Leads e vendas de um conteúdo novo, com alcance parecido. */
		CONTEUDO_NOVO,
		/** Só o alcance de um conteúdo publicado de novo. */
		ALCANCE_NOVO,
		/** Quantos dos próximos conteúdos saem com chamada. */
		CHAMADAS,
		/** Cliques no link a cada visita ao perfil. */
		CLIQUES_DA_BIO,
		/** Leads a cada clique no link. */
		LEADS_DA_PAGINA;

		/** O resultado vem de um conteúdo que a pessoa precisa indicar. */
		boolean precisaDeConteudo() {
			return this == CONTEUDO_NOVO || this == ALCANCE_NOVO;
		}
	}

	public static Medida vendasDoCaminho(String area, String formato, String caminho, long vendas, long leads,
			long metaVendas) {
		return new Medida("caminho-" + formato + "-" + caminho, area, Tipo.VENDAS_DO_CAMINHO, formato, caminho, null,
				vendas, leads, metaVendas, leads, 0);
	}

	public static Medida vendasDoConteudo(String formato, long conteudo, long vendas, long leads) {
		return new Medida("vendas-" + conteudo, COPY, Tipo.VENDAS_DO_CONTEUDO, formato, null, conteudo, vendas, leads,
				1, leads, 0);
	}

	public static Medida conteudoNovo(String chave, String area, String formato, Long base, long leads, long alcance,
			long metaLeads, long metaVendas) {
		return new Medida(chave, area, Tipo.CONTEUDO_NOVO, formato, null, base, leads, alcance, metaLeads,
				(long) Math.ceil(alcance * ALCANCE_PARECIDO), metaVendas);
	}

	public static Medida alcanceNovo(String formato, long base, long alcance, long metaAlcance) {
		return new Medida("refazer-" + base, SOCIAL_MEDIA, Tipo.ALCANCE_NOVO, formato, null, base, alcance, 0,
				metaAlcance, 0, 0);
	}

	public static Medida chamadas(long comChamada, long conteudos) {
		return new Medida("chamadas", COPY, Tipo.CHAMADAS, null, null, null, comChamada, conteudos,
				CONTEUDOS_PARA_CONCLUIR, CONTEUDOS_PARA_CONCLUIR, 0);
	}

	/** @param metaPorCem quantos cliques a cada 100 visitas */
	public static Medida cliquesDaBio(long cliques, long visitas, long metaPorCem) {
		return new Medida("bio", PERFIL_E_PAGINAS, Tipo.CLIQUES_DA_BIO, null, null, null, cliques, visitas,
				metaPorCem * VISITAS_PARA_CONCLUIR / 100, VISITAS_PARA_CONCLUIR, 0);
	}

	/** @param metaPorCem quantos leads a cada 100 cliques */
	public static Medida leadsDaPagina(long leads, long cliques, long metaPorCem) {
		return new Medida("pagina", PERFIL_E_PAGINAS, Tipo.LEADS_DA_PAGINA, null, null, null, leads, cliques,
				metaPorCem * CLIQUES_PARA_CONCLUIR / 100, CLIQUES_PARA_CONCLUIR, 0);
	}

}
