package br.com.funil.servidor.funil;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.is;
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
class FunilApiTests {

	@Autowired
	private MockMvc api;

	@Test
	void devolveAsSeisEtapasEmOrdem() throws Exception {
		api.perform(get("/api/funil?inicio=2026-12-01&fim=2026-12-30"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].etapa",
						contains("alcance", "visita_perfil", "clique_link", "lead", "conversa", "venda")))
				.andExpect(jsonPath("$[*].volume", contains(48128, 3941, 541, 132, 70, 21)))
				.andExpect(jsonPath("$[0].conversaoPct").isEmpty())
				.andExpect(jsonPath("$[1].conversaoPct").value(8.2));
	}

	@Test
	void filtraPorOrigem() throws Exception {
		api.perform(get("/api/funil?inicio=2026-12-01&fim=2026-12-30&origem=stories"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].volume", contains(9024, 1354, 270, 81, 48, 16)));
	}

	@Test
	void origemVaziaSignificaTodas() throws Exception {
		api.perform(get("/api/funil?inicio=2026-12-01&fim=2026-12-30&origem="))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[5].volume").value(21));
	}

	@Test
	void periodoSemDadosDevolveZeros() throws Exception {
		api.perform(get("/api/funil?inicio=2025-01-01&fim=2025-01-31"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[*].volume", everyItem(is(0))));
	}

	@Test
	void recusaDatasInvalidas() throws Exception {
		api.perform(get("/api/funil?inicio=2026-12-30&fim=2026-12-01")).andExpect(status().isBadRequest());
		api.perform(get("/api/funil?inicio=ontem&fim=2026-12-01")).andExpect(status().isBadRequest());
		api.perform(get("/api/funil")).andExpect(status().isBadRequest());
	}

	@Test
	void informaAsOpcoesDeFiltro() throws Exception {
		api.perform(get("/api/filtros"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.origens", contains("post", "reels", "stories")))
				.andExpect(jsonPath("$.primeiroDia").value("2026-12-01"))
				.andExpect(jsonPath("$.ultimoDia").value("2026-12-30"))
				.andExpect(jsonPath("$.dadosDeExemplo").value(true));
	}

	@Test
	void osDiasSomamOMesmoQueOFunil() throws Exception {
		String corpo = api.perform(get("/api/dias?inicio=2026-12-01&fim=2026-12-30")).andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(30))
				.andReturn().getResponse().getContentAsString();
		org.assertj.core.api.Assertions.assertThat(somar(corpo, "alcance")).isEqualTo(48128);
		org.assertj.core.api.Assertions.assertThat(somar(corpo, "leads")).isEqualTo(132);
		org.assertj.core.api.Assertions.assertThat(somar(corpo, "vendas")).isEqualTo(21);
	}

	@Test
	void osDiasNuncaPassamDoQueTemDados() throws Exception {
		api.perform(get("/api/dias?inicio=0001-01-01&fim=9999-01-01")).andExpect(jsonPath("$.length()").value(30));
		api.perform(get("/api/dias?inicio=2025-01-01&fim=2025-01-31")).andExpect(jsonPath("$.length()").value(0));
		api.perform(get("/api/dias?inicio=2026-12-30&fim=2026-12-01")).andExpect(status().isBadRequest());
	}

	private static int somar(String json, String campo) {
		java.util.List<Integer> valores = com.jayway.jsonpath.JsonPath.read(json, "$[*]." + campo);
		return valores.stream().mapToInt(Integer::intValue).sum();
	}

}
