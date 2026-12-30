package br.com.funil.servidor.conteudos;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.blankOrNullString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class PlanoApiTests {

	private static final String DEZEMBRO = "/api/plano?inicio=2026-12-01&fim=2026-12-30";

	@Autowired
	private MockMvc api;

	@Test
	void divideAsAcoesEntreAsAreasDoInstagram() throws Exception {
		api.perform(get(DEZEMBRO))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.areas[*].nome", contains("Social media", "Copy", "Perfil e páginas")))
				.andExpect(jsonPath("$.areas[*].acoes[*].porque", everyItem(not(blankOrNullString()))))
				.andExpect(jsonPath("$.areas[*].acoes[*].meta", everyItem(not(blankOrNullString()))));
	}

	@Test
	void socialMediaComecaPeloQueMaisVendeu() throws Exception {
		api.perform(get(DEZEMBRO))
				.andExpect(jsonPath("$.areas[0].acoes", hasSize(3)))
				.andExpect(jsonPath("$.areas[0].acoes[0].fazer", containsString("Últimas vagas do mês")))
				.andExpect(jsonPath("$.areas[0].acoes[2].fazer").value("Publicar outro reel na linha de “Como responder 'tá caro'”."));
	}

	@Test
	void copyCuidaDeGanchoChamadaEMensagens() throws Exception {
		api.perform(get(DEZEMBRO))
				.andExpect(jsonPath("$.areas[1].acoes", hasSize(3)))
				.andExpect(jsonPath("$.areas[1].acoes[0].fazer").value("Nos stories, começar com gancho de número."))
				.andExpect(jsonPath("$.areas[1].acoes[1].porque")
						.value("8 conteúdos saíram sem chamada e trouxeram 6 leads e nenhuma venda."))
				.andExpect(jsonPath("$.areas[1].acoes[2].fazer", containsString("5 mensagens prontas para vender")));
	}

	@Test
	void paginasPartemDaConversaoDoFunil() throws Exception {
		// 13,7% das visitas viram clique e 24,4% dos cliques viram lead; a meta é 20% acima.
		api.perform(get(DEZEMBRO))
				.andExpect(jsonPath("$.areas[2].acoes[0].porque", containsString("14 viram clique")))
				.andExpect(jsonPath("$.areas[2].acoes[0].meta", containsString("17 cliques")))
				.andExpect(jsonPath("$.areas[2].acoes[1].meta", containsString("30 leads")));
	}

	@Test
	void semDadosNaoInventaAcoes() throws Exception {
		api.perform(get("/api/plano?inicio=2025-01-01&fim=2025-01-31"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.areas[*].acoes[*]", hasSize(0)));
		api.perform(get("/api/plano?inicio=2026-12-30&fim=2026-12-01")).andExpect(status().isBadRequest());
	}

}
