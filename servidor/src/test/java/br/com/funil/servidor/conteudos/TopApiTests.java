package br.com.funil.servidor.conteudos;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** Usa os dados inventados do modo "exemplo". O banco do Docker precisa estar ligado. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("exemplo")
class TopApiTests {

	private static final String DEZEMBRO = "/api/top?inicio=2026-12-01&fim=2026-12-30";

	@Autowired
	private MockMvc api;

	@Autowired
	private ConteudosRepositorio repositorio;

	@Test
	void ordenaPorVendasSemMisturarFormatos() throws Exception {
		api.perform(get(DEZEMBRO))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].formato", contains("reels", "post", "stories")))
				.andExpect(jsonPath("$[2].melhores", hasSize(5)))
				.andExpect(jsonPath("$[2].melhores[*].resultado.vendas", contains(4, 3, 2, 2, 2)))
				.andExpect(jsonPath("$[2].melhores[0].resultado.titulo").value("Últimas vagas do mês"))
				.andExpect(jsonPath("$[*].melhores[*].resultado.capa", everyItem(startsWith("capas/exemplo/"))));
	}

	@Test
	void naoCompletaAListaComQuemNaoVendeu() throws Exception {
		api.perform(get(DEZEMBRO))
				.andExpect(jsonPath("$[0].publicados").value(8))
				.andExpect(jsonPath("$[0].comResultado").value(2))
				.andExpect(jsonPath("$[0].melhores", hasSize(2)));
	}

	@Test
	void desempataPorVendas() throws Exception {
		// Dois reels trouxeram 7 leads; o que vendeu vem primeiro.
		api.perform(get(DEZEMBRO + "&ordem=leads"))
				.andExpect(jsonPath("$[0].melhores[*].resultado.leads", contains(7, 7, 6, 3, 1)))
				.andExpect(jsonPath("$[0].melhores[0].resultado.titulo").value("3 erros que travam suas vendas"));
	}

	@Test
	void contaOsCliquesDosLinksComCodigo() throws Exception {
		// Nos reels e posts, os cliques vêm dos nossos links; nos stories, do Instagram.
		api.perform(get(DEZEMBRO + "&ordem=cliques"))
				.andExpect(jsonPath("$[*].informado", contains(true, true, true)))
				.andExpect(jsonPath("$[0].melhores[*].resultado.cliques", contains(30, 28, 24, 14, 7)))
				.andExpect(jsonPath("$[2].melhores[0].resultado.titulo").value("Últimas vagas do mês"));
	}

	@Test
	void periodoVazioEOrdemInvalida() throws Exception {
		api.perform(get("/api/top?inicio=2025-01-01&fim=2025-01-31"))
				.andExpect(jsonPath("$[*].publicados", contains(0, 0, 0)));
		api.perform(get(DEZEMBRO + "&ordem=curtidas")).andExpect(status().isBadRequest());
		api.perform(get("/api/top?inicio=2026-12-30&fim=2026-12-01")).andExpect(status().isBadRequest());
	}

	@Test
	void todaCapaDeExemploExiste() {
		for (String formato : new String[] { "reels", "post", "stories" }) {
			repositorio.publicadosEntre(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 30), formato)
					.forEach(c -> assertNotNull(getClass().getResource("/static/" + c.capa()), c.capa()));
		}
	}

}
