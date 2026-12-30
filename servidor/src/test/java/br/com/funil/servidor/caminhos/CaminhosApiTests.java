package br.com.funil.servidor.caminhos;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Usa os dados inventados do modo "exemplo". O banco do Docker precisa estar ligado.
 * Com @Transactional, os cliques feitos aqui são desfeitos no fim de cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("exemplo")
@Transactional
class CaminhosApiTests {

	private static final String PERIODO = "?inicio=2026-12-01&fim=2026-12-30";
	private static final String CELULAR = "Mozilla/5.0 (iPhone) Instagram";
	private static final String DESTINO = "/pagamento-de-exemplo.html";

	@Autowired
	private MockMvc api;
	@Autowired
	private JdbcClient banco;

	@Test
	void mostraOCaminhoQueMaisVende() throws Exception {
		api.perform(get("/api/caminhos" + PERIODO))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.leads").value(132))
				.andExpect(jsonPath("$.vendas").value(21))
				.andExpect(jsonPath("$.leadsSemOrigem").value(4))
				.andExpect(jsonPath("$.vendasSemOrigem").value(1))
				.andExpect(jsonPath("$.rotas[0].formato").value("stories"))
				.andExpect(jsonPath("$.rotas[0].caminho").value("link"))
				.andExpect(jsonPath("$.rotas[0].leads").value(42))
				.andExpect(jsonPath("$.rotas[0].vendas").value(10))
				.andExpect(jsonPath("$.rotas[0].situacao").value("AMPLIAR"))
				.andExpect(jsonPath("$.rotas[0].destaques[0].titulo").value("Últimas vagas do mês"));
	}

	@Test
	void comparaSoDentroDoMesmoFormato() throws Exception {
		// Bio dos stories: 0 venda em 11 leads, contra 16 em 70 nos outros caminhos dos stories.
		api.perform(get("/api/caminhos" + PERIODO))
				.andExpect(jsonPath("$.rotas[?(@.formato=='stories' && @.caminho=='bio')].situacao").value("REVER"))
				.andExpect(jsonPath("$.rotas[?(@.formato=='stories' && @.caminho=='bio')].motivo")
						.value("De cada 100 leads, 0 compram. Nos outros caminhos dos stories, 23."))
				.andExpect(jsonPath("$.rotas[?(@.formato=='stories' && @.caminho=='bio')].meta")
						.value("Pelo menos 3 vendas nos próximos 11 leads."))
				// Os reels venderam pouco no total: ainda não dá para julgar o direct deles.
				.andExpect(jsonPath("$.rotas[?(@.formato=='reels' && @.caminho=='direct')].situacao").value("AGUARDAR"));
	}

	@Test
	void cadaConteudoTemUmLinkComCodigo() throws Exception {
		api.perform(get("/api/links" + PERIODO))
				.andExpect(jsonPath("$", hasSize(27)))
				.andExpect(jsonPath("$[?(@.titulo=='Últimas vagas do mês')].caminho").value("link"))
				.andExpect(jsonPath("$[?(@.titulo=='Últimas vagas do mês')].cliques").value(32))
				.andExpect(jsonPath("$[?(@.titulo=='Cliente conta o resultado')].caminho").value("bio"));
	}

	@Test
	void contaOCliqueELevaOCodigoAoPagamento() throws Exception {
		long id = idDe("Últimas vagas do mês");
		long antes = cliques();
		api.perform(get("/ir/s" + id + "-link").header("User-Agent", CELULAR))
				.andExpect(status().isFound())
				.andExpect(header().string("Location", DESTINO + "?sck=s" + id
						+ "-link&utm_source=instagram&utm_medium=stories&utm_content=s" + id + "-link"));
		api.perform(get("/ir/bio").header("User-Agent", CELULAR))
				.andExpect(header().string("Location", DESTINO + "?sck=bio&utm_source=instagram&utm_medium=bio&utm_content=bio"));
		assertThat(cliques()).isEqualTo(antes + 2);
	}

	@Test
	void naoContaRobosNemPrevias() throws Exception {
		String link = "/ir/s" + idDe("Últimas vagas do mês") + "-link";
		long antes = cliques();
		api.perform(get(link).header("User-Agent", "facebookexternalhit/1.1")).andExpect(status().isFound());
		api.perform(head(link).header("User-Agent", CELULAR)).andExpect(status().isFound());
		assertThat(cliques()).isEqualTo(antes);
	}

	@Test
	void codigoErradoLevaAoPagamentoSemOrigem() throws Exception {
		long antes = cliques();
		// inexistente, formato trocado e tentativa de levar a outro site
		for (String codigo : new String[] { "s999999-link", "r" + idDe("Últimas vagas do mês") + "-link", "https:evil.com", "x" }) {
			api.perform(get("/ir/{codigo}", codigo).header("User-Agent", CELULAR))
					.andExpect(status().isFound())
					.andExpect(header().string("Location", DESTINO));
		}
		assertThat(cliques()).isEqualTo(antes);
	}

	@Test
	void periodoVazioEInvalido() throws Exception {
		api.perform(get("/api/caminhos?inicio=2025-01-01&fim=2025-01-31"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.rotas", hasSize(0)));
		api.perform(get("/api/caminhos?inicio=2026-12-30&fim=2026-12-01")).andExpect(status().isBadRequest());
	}

	private long idDe(String titulo) {
		return banco.sql("select id from conteudos where titulo = ?").param(titulo).query(Long.class).single();
	}

	private long cliques() {
		return banco.sql("select count(*) from cliques").query(Long.class).single();
	}

}
