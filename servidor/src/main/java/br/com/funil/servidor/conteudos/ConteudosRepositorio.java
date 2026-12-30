package br.com.funil.servidor.conteudos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Busca os conteúdos no banco, usando a consulta de sql/conteudos.sql. */
@Repository
public class ConteudosRepositorio {

	private final JdbcClient banco;
	private final String consulta;

	public ConteudosRepositorio(JdbcClient banco, @Value("classpath:sql/conteudos.sql") Resource arquivo)
			throws IOException {
		this.banco = banco;
		this.consulta = arquivo.getContentAsString(StandardCharsets.UTF_8);
	}

	public List<ResultadoDoConteudo> publicadosEntre(LocalDate inicio, LocalDate fim, String formato) {
		return banco.sql(consulta)
				.param("inicio", inicio)
				.param("fim", fim)
				.param("formato", formato)
				.query(ResultadoDoConteudo.class)
				.list();
	}

	/** Dos leads do período, de quantos sabemos o conteúdo de origem. */
	public PainelDeConteudos.Cobertura cobertura(LocalDate inicio, LocalDate fim, String formato) {
		return banco.sql("""
				select count(distinct pessoa) as leads,
				       count(distinct pessoa) filter (where conteudo_id is not null) as identificados
				from eventos
				where etapa = 'lead' and origem = :formato
				  and ocorrido_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
				  and ocorrido_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
				""")
				.param("inicio", inicio)
				.param("fim", fim)
				.param("formato", formato)
				.query(PainelDeConteudos.Cobertura.class)
				.single();
	}

}
