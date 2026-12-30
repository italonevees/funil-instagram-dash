package br.com.funil.servidor.acoes;

import java.time.LocalDate;

/** O que aconteceu depois da ação, comparado com o número do dia em que o time decidiu. */
record Resultado(Estado estado, String antes, String depois, String explicacao, String proximoPasso) {

	enum Estado {
		ACOMPANHANDO, BATEU, NAO_BATEU
	}

	/**
	 * O que o banco contou depois da ação.
	 *
	 * @param ultimoDia quando chegou o último lead contado, ou quando o conteúdo novo foi publicado
	 */
	record Medicao(long parte, long total, long vendas, LocalDate ultimoDia) {
	}

}
