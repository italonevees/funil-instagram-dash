package br.com.funil.servidor.acoes;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

/**
 * Usa os dados inventados do modo "exemplo". O banco do Docker precisa estar ligado.
 * Com @Transactional, tudo o que é mudado aqui é desfeito no fim de cada teste.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("exemplo")
@Transactional
class AcoesApiTests {

	private static final LocalDate INICIO = LocalDate.of(2026, 12, 1);
	private static final LocalDate FIM = LocalDate.of(2026, 12, 30);

	@Autowired
	private MockMvc api;
	@Autowired
	private JdbcClient banco;
	@Autowired
	private List<FonteDeSugestoes> fontes;

	/** Quem usa a tela pode ter mexido nas ações de exemplo. Aqui elas voltam ao estado inicial. */
	@BeforeEach
	void voltarAoInicio() {
		banco.sql("delete from acoes where criada_em > '2026-12-10 21:00Z'").update();
		banco.sql("""
				update acoes set conteudo_novo = null,
				    situacao = case chave when 'pagina' then 'A_FAZER' when 'caminho-stories-link' then 'FEITA'
				        when 'bio' then 'FEITA' when 'chamadas' then 'FEITA' else 'FAZENDO' end,
				    feita_em = case chave when 'caminho-stories-link' then timestamptz '2026-12-11 12:00Z'
				        when 'bio' then timestamptz '2026-12-12 13:00Z' when 'chamadas' then timestamptz '2026-12-18 18:00Z' end
				""").update();
	}

	@Test
	void confereOResultadoDasAcoesFeitas() throws Exception {
		lista().andExpect(jsonPath("$", hasSize(5)))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-link')].resultado.estado").value("BATEU"))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-link')].resultado.antes").value("3 vendas de 11 leads"))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-link')].resultado.depois").value("4 vendas de 11 leads"))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-link')].emAberto").value(false))
				.andExpect(jsonPath("$[?(@.chave=='bio')].resultado.estado").value("NAO_BATEU"))
				.andExpect(jsonPath("$[?(@.chave=='chamadas')].resultado.estado").value("ACOMPANHANDO"))
				.andExpect(jsonPath("$[?(@.chave=='chamadas')].resultado.progresso").value(70))
				.andExpect(jsonPath("$[?(@.chave=='chamadas')].emAberto").value(true));
	}

	@Test
	void asTaxasBatemComOFunil() throws Exception {
		// A conta da bio começa em 13/12 e para no dia em que passou de 1.000 visitas.
		var dias = banco.sql("""
				select dia, sum(quantidade) filter (where etapa = 'visita_perfil') as visitas,
				       sum(quantidade) filter (where etapa = 'clique_link') as cliques
				from totais_diarios where dia > '2026-12-12' group by dia order by dia
				""").query((linha, n) -> new long[] { linha.getLong("visitas"), linha.getLong("cliques") }).list();
		long visitas = 0;
		long cliques = 0;
		for (var dia : dias) {
			if (visitas >= 1000) {
				break;
			}
			visitas += dia[0];
			cliques += dia[1];
		}
		String esperado = String.format(java.util.Locale.of("pt", "BR"), "%.1f cliques a cada 100 visitas",
				100.0 * cliques / visitas);
		lista().andExpect(jsonPath("$[?(@.chave=='bio')].resultado.depois").value(esperado));
	}

	@Test
	void vamosFazerGuardaAMetaCalculadaPeloServidor() throws Exception {
		comecar("caminho-stories-bio").andExpect(status().isCreated());
		comecar("caminho-stories-bio").andExpect(status().isCreated()); // dois cliques, uma ação só
		lista().andExpect(jsonPath("$[?(@.chave=='caminho-stories-bio')]", hasSize(1)))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-bio')].situacao").value("A_FAZER"))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-bio')].area").value("Perfil e páginas"))
				.andExpect(jsonPath("$[?(@.chave=='caminho-stories-bio')].meta")
						.value("Pelo menos 3 vendas nos próximos 11 leads."));
	}

	@Test
	void todaSugestaoPodeVirarAcao() throws Exception {
		// Garante que o banco aceita todos os tipos de medida que o dash sabe sugerir.
		var chaves = fontes.stream().flatMap(f -> f.sugestoes(INICIO, FIM).stream()).map(s -> s.medida().chave())
				.distinct().toList();
		assertThat(chaves).hasSizeGreaterThan(10);
		for (String chave : chaves) {
			comecar(chave).andExpect(status().isCreated());
		}
		for (long id : banco.sql("select id from acoes where situacao in ('A_FAZER', 'FAZENDO')").query(Long.class).list()) {
			mudar(id, "{\"situacao\":\"FEITA\"}").andExpect(status().isNoContent());
		}
		lista();
	}

	@Test
	void naoRepeteUmaAcaoQueAindaEstaSendoAcompanhada() throws Exception {
		comecar("chamadas").andExpect(status().isCreated());
		lista().andExpect(jsonPath("$[?(@.chave=='chamadas')]", hasSize(1)));
		// A da bio já tem resultado final, então pode ser tentada de novo.
		comecar("bio").andExpect(status().isCreated());
		lista().andExpect(jsonPath("$[?(@.chave=='bio')]", hasSize(2)));
	}

	@Test
	void conteudoIndicadoPrecisaSerPosteriorEDoMesmoFormato() throws Exception {
		long acao = banco.sql("select id from acoes where chave like 'refazer-%'").query(Long.class).single();
		mudar(acao, comConteudo("3 erros que travam suas vendas")).andExpect(status().isBadRequest()); // antes da decisão
		mudar(acao, comConteudo("Resultado em 30 dias")).andExpect(status().isBadRequest()); // é um story
		mudar(acao, comConteudo("5 mensagens prontas para vender")).andExpect(status().isNoContent());
		lista().andExpect(jsonPath("$[?(@.id==" + acao + ")].resultado.estado").value("NAO_BATEU"))
				.andExpect(jsonPath("$[?(@.id==" + acao + ")].resultado.depois")
						.value("Alcance de 1.600, 7 leads e 0 vendas"));
	}

	@Test
	void sairDeFeitaZeraAContagemETirarEscondeDaLista() throws Exception {
		long acao = banco.sql("select id from acoes where chave = 'chamadas'").query(Long.class).single();
		mudar(acao, "{\"situacao\":\"FAZENDO\"}").andExpect(status().isNoContent());
		assertThat(banco.sql("select count(*) from acoes where id = ? and feita_em is null").param(acao)
				.query(Long.class).single()).isEqualTo(1);
		mudar(acao, "{\"situacao\":\"DESCARTADA\"}").andExpect(status().isNoContent());
		lista().andExpect(jsonPath("$", hasSize(4)));
	}

	@Test
	void desfazerDevolveAAcaoFeitaComOResultado() throws Exception {
		long acao = banco.sql("select id from acoes where chave = 'caminho-stories-link'").query(Long.class).single();
		mudar(acao, "{\"situacao\":\"DESCARTADA\"}").andExpect(status().isNoContent());
		mudar(acao, "{\"situacao\":\"FEITA\"}").andExpect(status().isNoContent());
		lista().andExpect(jsonPath("$[?(@.id==" + acao + ")].feitaEm").value("2026-12-11"))
				.andExpect(jsonPath("$[?(@.id==" + acao + ")].resultado.estado").value("BATEU"));
	}

	@Test
	void recusaPedidosInvalidos() throws Exception {
		comecar("nao-existe").andExpect(status().isNotFound());
		post("{}").andExpect(status().isBadRequest());
		post("{\"chave\":\"bio\",\"inicio\":\"2026-12-30\",\"fim\":\"2026-12-01\"}").andExpect(status().isBadRequest());
		mudar(999999, "{\"situacao\":\"FEITA\"}").andExpect(status().isNotFound());
		long acao = banco.sql("select id from acoes where chave = 'pagina'").query(Long.class).single();
		mudar(acao, "{}").andExpect(status().isBadRequest());
		mudar(acao, "{\"situacao\":\"OUTRA\"}").andExpect(status().isBadRequest());
	}

	private ResultActions lista() throws Exception {
		return api.perform(get("/api/acoes")).andExpect(status().isOk());
	}

	private ResultActions comecar(String chave) throws Exception {
		return post("{\"chave\":\"%s\",\"inicio\":\"%s\",\"fim\":\"%s\"}".formatted(chave, INICIO, FIM));
	}

	private ResultActions post(String corpo) throws Exception {
		return api.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post("/api/acoes")
				.contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private ResultActions mudar(long id, String corpo) throws Exception {
		return api.perform(patch("/api/acoes/" + id).contentType(MediaType.APPLICATION_JSON).content(corpo));
	}

	private String comConteudo(String titulo) {
		return "{\"situacao\":\"FEITA\",\"conteudo\":%d}".formatted(
				banco.sql("select id from conteudos where titulo = ?").param(titulo).query(Long.class).single());
	}

}
