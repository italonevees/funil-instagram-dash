package br.com.funil.servidor.funil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Busca o funil no banco, usando a consulta de sql/funil.sql. */
@Repository
public class FunilRepositorio {

	private final JdbcClient banco;
	private final String consulta;
	private final String consultaDiaria;

	public FunilRepositorio(JdbcClient banco, @Value("classpath:sql/funil.sql") Resource arquivo,
			@Value("classpath:sql/dia_a_dia.sql") Resource arquivoDiario) throws IOException {
		this.banco = banco;
		this.consulta = arquivo.getContentAsString(StandardCharsets.UTF_8);
		this.consultaDiaria = arquivoDiario.getContentAsString(StandardCharsets.UTF_8);
	}

	/** @param origem reels, stories, post... ou null para todas */
	public List<EtapaDoFunil> calcular(LocalDate inicio, LocalDate fim, String origem) {
		// Os valores entram como parâmetros, nunca colados no texto do SQL.
		// Isso impede que alguém injete comandos no banco pelo endereço.
		return banco.sql(consulta)
				.param("inicio", inicio)
				.param("fim", fim)
				.param("origem", origem)
				.query(EtapaDoFunil.class)
				.list();
	}

	public List<DiaDoFunil> diaADia(LocalDate inicio, LocalDate fim, String origem) {
		return banco.sql(consultaDiaria).param("inicio", inicio).param("fim", fim).param("origem", origem)
				.query(DiaDoFunil.class).list();
	}

	/** As origens que aparecem nos dados, em ordem alfabética. */
	public List<String> origens() {
		return banco.sql("select origem from totais_diarios union select origem from eventos order by origem")
				.query(String.class)
				.list();
	}

	/** O primeiro e o último dia com dados. Os dois são nulos se não houver nenhum. */
	public Periodo periodoComDados() {
		return banco.sql("""
				select min(dia) as primeiro_dia, max(dia) as ultimo_dia
				from (
				    select dia from totais_diarios
				    union all
				    select cast(ocorrido_em at time zone 'America/Sao_Paulo' as date) from eventos
				) as dias
				""")
				.query(Periodo.class)
				.single();
	}

	public record Periodo(LocalDate primeiroDia, LocalDate ultimoDia) {
	}

}
