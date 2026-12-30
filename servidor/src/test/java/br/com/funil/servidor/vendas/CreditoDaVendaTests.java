package br.com.funil.servidor.vendas;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/** Situações comuns com pessoas reais, que os dados de exemplo não têm. Tudo é desfeito no fim de cada teste. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("exemplo")
@Transactional
class CreditoDaVendaTests {

	private static final String PERIODO = "?inicio=2026-12-01&fim=2026-12-30";

	@Autowired
	private MockMvc api;
	@Autowired
	private JdbcClient banco;

	@BeforeEach
	void duasPessoasComHistoriasDiferentes() {
		// Já era cliente e só depois respondeu a um story: a compra não é mérito dele.
		evento("t-antigo", "stories", "venda", "2026-12-02 12:00-03", null, null);
		evento("t-antigo", "stories", "lead", "2026-12-12 12:00-03", "Últimas vagas do mês", "link");
		// Passou por um reel e por um story e comprou uma vez: a venda é do último.
		evento("t-dois", "reels", "lead", "2026-12-15 12:00-03", "Cliente conta o resultado", "bio");
		evento("t-dois", "stories", "lead", "2026-12-16 12:00-03", "Resultado em 30 dias", "link");
		evento("t-dois", "stories", "venda", "2026-12-18 12:00-03", null, null);
	}

	@Test
	void cadaVendaTemUmConteudoSo() throws Exception {
		api.perform(get("/api/conteudos" + PERIODO + "&formato=stories"))
				.andExpect(vendasDe("Últimas vagas do mês", 4)) // eram 4 e continuam 4
				.andExpect(vendasDe("Resultado em 30 dias", 3)); // eram 2
		api.perform(get("/api/conteudos" + PERIODO + "&formato=reels"))
				.andExpect(vendasDe("Cliente conta o resultado", 0));
	}

	@Test
	void cadaVendaTemUmCaminhoSo() throws Exception {
		api.perform(get("/api/caminhos" + PERIODO))
				.andExpect(jsonPath("$.vendas").value(22)) // eram 21
				.andExpect(jsonPath("$.rotas[?(@.formato=='stories' && @.caminho=='link')].vendas").value(11))
				.andExpect(jsonPath("$.rotas[?(@.formato=='reels' && @.caminho=='bio')].vendas").value(0));
	}

	private static org.springframework.test.web.servlet.ResultMatcher vendasDe(String titulo, int vendas) {
		return jsonPath("$.conteudos[?(@.resultado.titulo=='" + titulo + "')].resultado.vendas").value(vendas);
	}

	private void evento(String pessoa, String origem, String etapa, String quando, String conteudo, String caminho) {
		banco.sql("""
				insert into eventos (pessoa, origem, etapa, ocorrido_em, conteudo_id, caminho)
				values (:pessoa, :origem, :etapa, cast(:quando as timestamptz),
				        (select id from conteudos where titulo = :conteudo), :caminho)
				""").param("pessoa", pessoa).param("origem", origem).param("etapa", etapa).param("quando", quando)
				.param("conteudo", conteudo).param("caminho", caminho).update();
	}

}
