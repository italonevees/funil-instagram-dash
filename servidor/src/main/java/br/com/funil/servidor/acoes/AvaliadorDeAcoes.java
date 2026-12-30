package br.com.funil.servidor.acoes;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

import br.com.funil.servidor.acoes.Resultado.Estado;
import br.com.funil.servidor.acoes.Resultado.Medicao;

/**
 * Responde se a ação bateu a meta. Na dúvida, continua acompanhando:
 * dizer "não bateu" cedo demais faria o time abandonar uma ideia boa.
 */
final class AvaliadorDeAcoes {

	/** Tempo para o último lead comprar, ou para o conteúdo novo render, antes de dizer que não bateu. */
	static final int DIAS_DE_ESPERA = 7;

	private static final Locale BRASIL = Locale.of("pt", "BR");
	private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM");

	private AvaliadorDeAcoes() {
	}

	/** @param dadosAte o último dia com dados: sem dados novos, nada muda de "acompanhando" para "não bateu" */
	static Resultado avaliar(Acao acao, Medicao m, LocalDate dadosAte) {
		String antes = descrever(acao, acao.antesParte(), acao.antesTotal());
		if (acao.medida().precisaDeConteudo() && acao.conteudoNovo() == null) {
			return new Resultado(Estado.ACOMPANHANDO, antes, null, "Falta dizer qual conteúdo saiu desta ação.", null, 0);
		}
		if (m.total() == 0) {
			return new Resultado(Estado.ACOMPANHANDO, antes, null, "Ainda não chegaram dados depois da ação.", null, 0);
		}

		String depois = descrever(acao, m.parte(), m.total());
		if (acao.metaVendas() > 0) {
			depois += " e " + quantos(m.vendas(), "venda", "vendas");
		}
		boolean suficiente = m.total() >= acao.metaTotal();
		return switch (acao.medida()) {
			case VENDAS_DO_CAMINHO, VENDAS_DO_CONTEUDO -> {
				if (m.parte() >= acao.metaParte()) {
					yield bateu(antes, depois);
				}
				if (!suficiente) {
					yield acompanhando(antes, depois, falta(acao.metaTotal() - m.total(), "lead", "leads"),
							progresso(m.total(), acao.metaTotal()));
				}
				yield depoisDaEspera(antes, depois, m, dadosAte, "quem chegou por último ainda pode comprar");
			}
			case CONTEUDO_NOVO -> {
				if (m.parte() >= acao.metaParte() && m.vendas() >= acao.metaVendas()) {
					yield bateu(antes, depois);
				}
				if (!suficiente) {
					yield acompanhando(antes, depois, "O alcance ainda é menor que %s: pouco para comparar."
							.formatted(inteiro(acao.metaTotal())), progresso(m.total(), acao.metaTotal()));
				}
				yield depoisDaEspera(antes, depois, m, dadosAte, "o conteúdo ainda pode render");
			}
			case ALCANCE_NOVO -> m.parte() >= acao.metaParte() ? bateu(antes, depois)
					: depoisDaEspera(antes, depois, m, dadosAte, "o conteúdo ainda pode render");
			// Um conteúdo sem chamada já descumpre o combinado; não é preciso esperar os outros.
			case CHAMADAS -> m.parte() < m.total() ? naoBateu(antes, depois)
					: suficiente ? bateu(antes, depois)
							: acompanhando(antes, depois,
									falta(acao.metaTotal() - m.total(), "conteúdo", "conteúdos"),
									progresso(m.total(), acao.metaTotal()));
			case CLIQUES_DA_BIO -> taxa(acao, m, antes, depois, "visita", "visitas");
			case LEADS_DA_PAGINA -> taxa(acao, m, antes, depois, "clique", "cliques");
		};
	}

	/** Uma taxa sobe e desce com poucos dados, então só vale depois de chegar gente suficiente. */
	private static Resultado taxa(Acao acao, Medicao m, String antes, String depois, String um, String varios) {
		if (m.total() < acao.metaTotal()) {
			return acompanhando(antes, depois, falta(acao.metaTotal() - m.total(), um, varios),
					progresso(m.total(), acao.metaTotal()));
		}
		return m.parte() * acao.metaTotal() >= acao.metaParte() * m.total() ? bateu(antes, depois)
				: naoBateu(antes, depois);
	}

	private static Resultado depoisDaEspera(String antes, String depois, Medicao m, LocalDate dadosAte,
			String motivo) {
		LocalDate fim = m.ultimoDia().plusDays(DIAS_DE_ESPERA);
		return dadosAte.isBefore(fim)
				? acompanhando(antes, depois, "Esperando até %s: %s.".formatted(DIA.format(fim), motivo), 100)
				: naoBateu(antes, depois);
	}

	private static Resultado acompanhando(String antes, String depois, String explicacao, int progresso) {
		return new Resultado(Estado.ACOMPANHANDO, antes, depois, explicacao, null, progresso);
	}

	/** Arredonda para baixo: 99,6% ainda não é 100%. */
	private static int progresso(long feito, long total) {
		return (int) Math.min(100 * feito / total, 100);
	}

	private static Resultado bateu(String antes, String depois) {
		return new Resultado(Estado.BATEU, antes, depois, null, "Manter assim e escolher a próxima ação.", null);
	}

	private static Resultado naoBateu(String antes, String depois) {
		return new Resultado(Estado.NAO_BATEU, antes, depois, null,
				"Conferir se foi feita como combinado. Se foi, testar outra ideia.", null);
	}

	// ---------- Texto ----------

	private static String descrever(Acao acao, long parte, long total) {
		return switch (acao.medida()) {
			case VENDAS_DO_CAMINHO, VENDAS_DO_CONTEUDO ->
				quantos(parte, "venda", "vendas") + " de " + quantos(total, "lead", "leads");
			case CONTEUDO_NOVO -> "Alcance de %s, %s".formatted(inteiro(total), quantos(parte, "lead", "leads"));
			case ALCANCE_NOVO -> "Alcance de " + inteiro(parte);
			case CHAMADAS -> "%s de %s com chamada".formatted(inteiro(parte), quantos(total, "conteúdo", "conteúdos"));
			case CLIQUES_DA_BIO -> porCem(parte, total) + " cliques a cada 100 visitas";
			case LEADS_DA_PAGINA -> porCem(parte, total) + " leads a cada 100 cliques";
		};
	}

	private static String falta(long quantidade, String um, String varios) {
		return "%s %s para fechar a conta.".formatted(quantidade == 1 ? "Falta" : "Faltam",
				quantos(quantidade, um, varios));
	}

	private static String quantos(long quantidade, String um, String varios) {
		return inteiro(quantidade) + " " + (quantidade == 1 ? um : varios);
	}

	/** Com uma casa decimal: arredondar 16,8 para 17 faria parecer que a meta de 17 foi batida. */
	private static String porCem(long parte, long total) {
		return total == 0 ? "0" : String.format(BRASIL, "%.1f", 100.0 * parte / total);
	}

	private static String inteiro(long valor) {
		return String.format(BRASIL, "%,d", valor);
	}

}
