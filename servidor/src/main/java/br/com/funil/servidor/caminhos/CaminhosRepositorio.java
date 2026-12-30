package br.com.funil.servidor.caminhos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class CaminhosRepositorio {

	private final JdbcClient banco;
	private final String consulta;

	CaminhosRepositorio(JdbcClient banco, @Value("classpath:sql/caminhos.sql") Resource arquivo) throws IOException {
		this.banco = banco;
		this.consulta = arquivo.getContentAsString(StandardCharsets.UTF_8);
	}

	List<PainelDeCaminhos.Resultado> resultados(LocalDate inicio, LocalDate fim) {
		return banco.sql(consulta).param("inicio", inicio).param("fim", fim)
				.query(PainelDeCaminhos.Resultado.class).list();
	}

	/** Os conteúdos que venderam por cada caminho, do que mais vendeu para o que menos vendeu. */
	List<PainelDeCaminhos.Destaque> destaques(LocalDate inicio, LocalDate fim) {
		return banco.sql("""
				select l.origem as formato, l.caminho, c.titulo, count(distinct v.pessoa) as vendas
				from eventos l
				join eventos v on v.pessoa = l.pessoa and v.etapa = 'venda'
				join conteudos c on c.id = l.conteudo_id
				where l.etapa = 'lead' and l.caminho is not null
				  and l.ocorrido_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
				  and l.ocorrido_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
				group by l.origem, l.caminho, c.id, c.titulo
				order by vendas desc, c.titulo
				""").param("inicio", inicio).param("fim", fim).query(PainelDeCaminhos.Destaque.class).list();
	}

	record ConteudoComCliques(long id, String formato, String titulo, String chamada, long cliques) {
	}

	List<ConteudoComCliques> conteudos(LocalDate inicio, LocalDate fim) {
		return banco.sql("""
				select c.id, c.formato, c.titulo, c.chamada, count(k.id) as cliques
				from conteudos c
				left join cliques k on k.conteudo_id = c.id
				where c.publicado_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
				  and c.publicado_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
				group by c.id
				order by c.publicado_em desc, c.id desc
				""").param("inicio", inicio).param("fim", fim).query(ConteudoComCliques.class).list();
	}

	boolean existe(Codigo codigo) {
		return codigo.conteudo() == null
				|| banco.sql("select exists (select 1 from conteudos where id = :id and formato = :formato)")
						.param("id", codigo.conteudo()).param("formato", codigo.formato()).query(Boolean.class).single();
	}

	void registrarClique(Codigo codigo) {
		banco.sql("insert into cliques (conteudo_id, caminho) values (:conteudo, :caminho)")
				.param("conteudo", codigo.conteudo()).param("caminho", codigo.caminho().texto()).update();
	}

}
