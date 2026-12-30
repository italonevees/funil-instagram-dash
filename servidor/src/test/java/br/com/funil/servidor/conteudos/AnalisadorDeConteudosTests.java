package br.com.funil.servidor.conteudos;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import br.com.funil.servidor.conteudos.PainelDeConteudos.Analise;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Cobertura;

/** Testa as regras de decisão sem precisar do banco. */
class AnalisadorDeConteudosTests {

	// Três reels comuns: 4 leads a cada mil pessoas
	private static final ResultadoDoConteudo COMUM = reel("comum", 1000, 4, 1, 40, "link");

	@Test
	void replicaQuandoTrazMuitosLeadsEVende() {
		var a = analisar(reel("bom", 1000, 10, 2, 40, "link"), COMUM, COMUM, COMUM);
		assertThat(a.veredito()).isEqualTo(Veredito.REPLICAR);
		assertThat(a.motivo()).contains("2 vendas");
		// normal: 22 leads em 4.000 = 5,5 por mil; uma vez e meia isso, para cima, dá 9
		assertThat(a.meta()).isEqualTo("Pelo menos 9 leads e 1 venda, com um alcance parecido.");
	}

	@Test
	void muitosLeadsSemVendaApontaParaAOferta() {
		var a = analisar(reel("sem venda", 1000, 10, 0, 40, "link"), COMUM, COMUM, COMUM);
		assertThat(a.veredito()).isEqualTo(Veredito.TESTAR);
		assertThat(a.acao()).contains("oferta");
	}

	@Test
	void evitaQuandoMuitaGenteViuENinguemViraLead() {
		var a = analisar(reel("ruim", 1000, 0, 0, 70, "nenhuma"), COMUM, COMUM, COMUM);
		assertThat(a.veredito()).isEqualTo(Veredito.EVITAR);
		assertThat(a.acao()).contains("3 primeiros segundos").contains("Não tinha chamada");
	}

	@Test
	void naoCondenaConteudoQueVendeu() {
		var a = analisar(reel("poucos leads", 1000, 1, 1, 40, "link"), COMUM, COMUM, COMUM);
		assertThat(a.veredito()).isEqualTo(Veredito.TESTAR);
	}

	@Test
	void naoConcluiComPoucoAlcance() {
		var a = analisar(reel("pequeno", 100, 0, 0, 90, "nenhuma"), COMUM, COMUM, COMUM);
		assertThat(a.veredito()).isEqualTo(Veredito.TESTAR);
		assertThat(a.motivo()).contains("pouco para concluir");
		assertThat(a.meta()).contains("Alcance de pelo menos");
	}

	@Test
	void funcionaSemConteudosESemLeads() {
		assertThat(AnalisadorDeConteudos.analisar("reels", List.of(), new Cobertura(0, 0)).conteudos()).isEmpty();
		assertThat(analisar(reel("zerado", 0, 0, 0, 0, "link")).veredito()).isEqualTo(Veredito.TESTAR);
	}

	private static Analise analisar(ResultadoDoConteudo alvo, ResultadoDoConteudo... outros) {
		var todos = new java.util.ArrayList<>(Arrays.asList(outros));
		todos.add(alvo);
		return AnalisadorDeConteudos.analisar("reels", todos, new Cobertura(0, 0)).conteudos().stream()
				.filter(a -> a.resultado().titulo().equals(alvo.titulo())).findFirst().orElseThrow();
	}

	@Test
	void avisaQuandoNinguemInformaOsCliques() {
		var painel = AnalisadorDeConteudos.analisar("reels", java.util.List.of(reel("Sem link com código", 1000, 3, 1, 30, "link")),
				new Cobertura(0, 0));
		var top = TopDoFormato.montar(painel, Ordem.CLIQUES);
		org.assertj.core.api.Assertions.assertThat(top.informado()).isFalse();
		org.assertj.core.api.Assertions.assertThat(top.melhores()).isEmpty();
	}

	private static ResultadoDoConteudo reel(String titulo, long alcance, long leads, long vendas, int pulos,
			String chamada) {
		return new ResultadoDoConteudo(1, titulo, null, "tutorial", "pergunta", chamada, LocalDate.of(2026, 12, 1), alcance,
				alcance / 50, 10L, null, 5L, null, null, null, null, BigDecimal.valueOf(pulos), leads, vendas);
	}

}
