package br.com.funil.servidor.acoes;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.com.funil.servidor.acoes.Medida.Tipo;
import br.com.funil.servidor.acoes.Resultado.Estado;
import br.com.funil.servidor.acoes.Resultado.Medicao;

/** A regra que decide se a ação funcionou, sem banco nem servidor. */
class AvaliadorDeAcoesTests {

	private static final LocalDate DIA_10 = LocalDate.of(2026, 12, 10);

	@Test
	void bateAssimQueChegaAsVendasDaMeta() {
		// Meta: 3 vendas em 11 leads. Com 3 vendas em 5 leads, já deu.
		assertThat(estado(acao(Tipo.VENDAS_DO_CAMINHO, 3, 11, 0, null), medicao(3, 5, 3), DIA_10)).isEqualTo(Estado.BATEU);
	}

	@Test
	void naoCondenaAntesDaHora() {
		var acao = acao(Tipo.VENDAS_DO_CAMINHO, 3, 11, 0, null);
		assertThat(AvaliadorDeAcoes.avaliar(acao, medicao(1, 5, 1), DIA_10.plusDays(60)).explicacao())
				.isEqualTo("Faltam 6 leads para fechar a conta.");
		// Chegaram os 11 leads, mas o último ainda tem uma semana para comprar.
		var esperando = AvaliadorDeAcoes.avaliar(acao, medicao(1, 11, 1), DIA_10.plusDays(6));
		assertThat(esperando.estado()).isEqualTo(Estado.ACOMPANHANDO);
		assertThat(esperando.explicacao()).startsWith("Esperando até 17/12");
		assertThat(estado(acao, medicao(1, 11, 1), DIA_10.plusDays(7))).isEqualTo(Estado.NAO_BATEU);
	}

	@Test
	void conteudoNovoPrecisaDeLeadsEVendasComAlcanceParecido() {
		var acao = acao(Tipo.CONTEUDO_NOVO, 6, 1200, 1, 20L);
		var depois = DIA_10.plusDays(30);
		assertThat(estado(acao, medicao(6, 1500, 1), depois)).isEqualTo(Estado.BATEU);
		assertThat(estado(acao, medicao(9, 1500, 0), depois)).isEqualTo(Estado.NAO_BATEU);
		assertThat(estado(acao, medicao(2, 900, 0), depois)).isEqualTo(Estado.ACOMPANHANDO);
		assertThat(AvaliadorDeAcoes.avaliar(acao(Tipo.CONTEUDO_NOVO, 6, 1200, 1, null), medicao(0, 0, 0), depois)
				.explicacao()).isEqualTo("Falta dizer qual conteúdo saiu desta ação.");
	}

	@Test
	void umConteudoSemChamadaJaDescumpreOCombinado() {
		var acao = acao(Tipo.CHAMADAS, 10, 10, 0, null);
		assertThat(estado(acao, medicao(4, 4, 0), DIA_10)).isEqualTo(Estado.ACOMPANHANDO);
		assertThat(estado(acao, medicao(3, 4, 0), DIA_10)).isEqualTo(Estado.NAO_BATEU);
		assertThat(estado(acao, medicao(10, 10, 0), DIA_10)).isEqualTo(Estado.BATEU);
	}

	@Test
	void taxaSoValeComGenteSuficiente() {
		var acao = acao(Tipo.CLIQUES_DA_BIO, 170, 1000, 0, null);
		assertThat(estado(acao, medicao(50, 100, 0), DIA_10)).isEqualTo(Estado.ACOMPANHANDO);
		// 16,9% não pode virar 17% por arredondamento.
		var quase = AvaliadorDeAcoes.avaliar(acao, medicao(169, 1000, 0), DIA_10);
		assertThat(quase.estado()).isEqualTo(Estado.NAO_BATEU);
		assertThat(quase.depois()).isEqualTo("16,9 cliques a cada 100 visitas");
		assertThat(estado(acao, medicao(187, 1100, 0), DIA_10)).isEqualTo(Estado.BATEU);
	}

	private static Estado estado(Acao acao, Medicao medicao, LocalDate dadosAte) {
		return AvaliadorDeAcoes.avaliar(acao, medicao, dadosAte).estado();
	}

	private static Medicao medicao(long parte, long total, long vendas) {
		return new Medicao(parte, total, vendas, DIA_10);
	}

	private static Acao acao(Tipo tipo, long metaParte, long metaTotal, long metaVendas, Long conteudoNovo) {
		return new Acao(1, "chave", Medida.COPY, "Fazer", "Porquê", "Meta", tipo, "reels", 1, 10, metaParte, metaTotal,
				metaVendas, Situacao.FEITA, conteudoNovo, null, DIA_10, DIA_10);
	}

}
