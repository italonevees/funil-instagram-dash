package br.com.funil.servidor.conteudos;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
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
class ConteudosApiTests {

	@Autowired
	private MockMvc api;

	@Test
	void analisaOsReels() throws Exception {
		api.perform(get("/api/conteudos?inicio=2026-12-01&fim=2026-12-30&formato=reels"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.conteudos", hasSize(8)))
				.andExpect(jsonPath("$.conteudos[0].veredito").value("REPLICAR"))
				.andExpect(jsonPath("$.conteudos[*].resultado.titulo", hasItem("3 erros que travam suas vendas")))
				.andExpect(jsonPath("$.conteudos[0].resultado.visitasPerfil").isEmpty())
				.andExpect(jsonPath("$.cobertura.leads").value(30))
				.andExpect(jsonPath("$.cobertura.identificados").value(26));
	}

	@Test
	void separaOsFormatos() throws Exception {
		api.perform(get("/api/conteudos?inicio=2026-12-01&fim=2026-12-30&formato=post"))
				.andExpect(jsonPath("$.conteudos", hasSize(7)));
		api.perform(get("/api/conteudos?inicio=2026-12-01&fim=2026-12-30&formato=stories"))
				.andExpect(jsonPath("$.conteudos", hasSize(12)));
	}

	@Test
	void periodoSemConteudosDevolveListaVazia() throws Exception {
		api.perform(get("/api/conteudos?inicio=2025-01-01&fim=2025-01-31&formato=reels"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.conteudos", hasSize(0)));
	}

	@Test
	void recusaFormatoDesconhecido() throws Exception {
		api.perform(get("/api/conteudos?inicio=2026-12-01&fim=2026-12-30&formato=video"))
				.andExpect(status().isBadRequest());
	}

}
