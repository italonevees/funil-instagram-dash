package br.com.funil.servidor.acoes;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import br.com.funil.servidor.acoes.Resultado.Medicao;

@Repository
class AcoesRepositorio {

	private static final String ACOES = """
			select a.id, a.chave, a.area, a.fazer, a.porque, a.meta, a.medida, a.formato, a.antes_parte, a.antes_total,
			       a.meta_parte, a.meta_total, a.meta_vendas, a.situacao, a.conteudo_novo, n.titulo as titulo_novo,
			       cast(a.criada_em at time zone 'America/Sao_Paulo' as date) as criada_em,
			       cast(a.feita_em at time zone 'America/Sao_Paulo' as date) as feita_em
			from acoes a
			left join conteudos n on n.id = a.conteudo_novo
			""";

	private final JdbcClient banco;

	AcoesRepositorio(JdbcClient banco) {
		this.banco = banco;
	}

	List<Acao> todas() {
		return banco.sql(ACOES + "where a.situacao <> 'DESCARTADA' order by a.feita_em desc nulls first, a.id desc")
				.query(Acao.class).list();
	}

	Optional<Acao> uma(long id) {
		return banco.sql(ACOES + "where a.id = :id").param("id", id).query(Acao.class).optional();
	}

	/** Se a mesma ação já estiver aberta, o banco ignora o pedido. */
	void guardar(Sugestao s) {
		var m = s.medida();
		banco.sql("""
				insert into acoes (chave, area, fazer, porque, meta, medida, formato, caminho, conteudo_base,
				                   antes_parte, antes_total, meta_parte, meta_total, meta_vendas)
				values (:chave, :area, :fazer, :porque, :meta, :medida, :formato, :caminho, :base,
				        :antesParte, :antesTotal, :metaParte, :metaTotal, :metaVendas)
				on conflict (chave) where situacao in ('A_FAZER', 'FAZENDO') do nothing
				""")
				.param("chave", m.chave()).param("area", m.area())
				.param("fazer", s.fazer()).param("porque", s.porque()).param("meta", s.meta())
				.param("medida", m.tipo().name()).param("formato", m.formato()).param("caminho", m.caminho())
				.param("base", m.conteudoBase())
				.param("antesParte", m.antesParte()).param("antesTotal", m.antesTotal())
				.param("metaParte", m.metaParte()).param("metaTotal", m.metaTotal()).param("metaVendas", m.metaVendas())
				.update();
	}

	/** A data é marcada ao virar "feita". Voltar para trás zera a contagem; tirar da lista, não. */
	void mudar(long id, Situacao situacao, Long conteudoNovo) {
		banco.sql("""
				update acoes
				set situacao = :situacao,
				    feita_em = case :situacao when 'FEITA' then coalesce(feita_em, now()) when 'DESCARTADA' then feita_em end,
				    conteudo_novo = case when :situacao in ('FEITA', 'DESCARTADA') then coalesce(:conteudo, conteudo_novo) end
				where id = :id
				""")
				.param("id", id).param("situacao", situacao.name())
				.param("conteudo", conteudoNovo, java.sql.Types.BIGINT).update();
	}

	record Opcao(long id, String titulo, LocalDate publicadoEm) {
	}

	/** Os conteúdos que podem ter saído da ação: mesmo formato, publicados desde o dia da decisão. */
	List<Opcao> conteudosPossiveis(long id) {
		return banco.sql("""
				select c.id, c.titulo, cast(c.publicado_em at time zone 'America/Sao_Paulo' as date) as publicado_em
				from acoes a
				join conteudos c on c.formato = a.formato and c.id is distinct from a.conteudo_base
				 and cast(c.publicado_em at time zone 'America/Sao_Paulo' as date)
				     >= cast(a.criada_em at time zone 'America/Sao_Paulo' as date)
				where a.id = :id
				order by c.publicado_em desc, c.id desc
				""").param("id", id).query(Opcao.class).list();
	}

	/** Conta só o que veio depois da ação, e só até o tamanho combinado na meta. */
	Medicao medir(Acao acao) {
		return banco.sql(switch (acao.medida()) {
			case VENDAS_DO_CAMINHO, VENDAS_DO_CONTEUDO -> """
					with a as (select * from acoes where id = :id),
					proximos as (
					    select e.pessoa, min(e.ocorrido_em) as chegou_em
					    from a
					    join eventos e on e.etapa = 'lead' and e.ocorrido_em >= a.feita_em
					     and case a.medida
					             when 'VENDAS_DO_CAMINHO' then e.origem = a.formato and e.caminho = a.caminho
					             else e.conteudo_id = a.conteudo_base
					         end
					    group by e.pessoa
					    order by chegou_em, e.pessoa
					    limit (select meta_total from a)
					)
					select count(distinct v.pessoa) as parte, count(distinct p.pessoa) as total,
					       count(distinct v.pessoa) as vendas,
					       cast(max(p.chegou_em) at time zone 'America/Sao_Paulo' as date) as ultimo_dia
					from proximos p
					cross join a
					left join vendas_creditadas v on v.pessoa = p.pessoa and v.vendeu_em >= p.chegou_em
					 and case a.medida
					         when 'VENDAS_DO_CAMINHO' then v.origem = a.formato and v.caminho = a.caminho
					         else v.conteudo_id = a.conteudo_base
					     end
					""";
			case CONTEUDO_NOVO, ALCANCE_NOVO -> """
					select case a.medida when 'ALCANCE_NOVO' then alcance else leads end as parte,
					       alcance as total, vendas,
					       cast(c.publicado_em at time zone 'America/Sao_Paulo' as date) as ultimo_dia
					from acoes a
					join conteudos c on c.id = a.conteudo_novo
					cross join lateral (
					    select coalesce(sum(alcance), 0) as alcance from metricas_conteudo where conteudo_id = c.id
					) m
					cross join lateral (
					    select count(distinct l.pessoa) as leads, count(distinct v.pessoa) as vendas
					    from eventos l
					    left join vendas_creditadas v on v.lead_id = l.id
					    where l.etapa = 'lead' and l.conteudo_id = c.id
					) r
					where a.id = :id
					""";
			case CHAMADAS -> """
					with proximos as (
					    select c.chamada, c.publicado_em
					    from acoes a
					    join conteudos c on c.publicado_em >= a.feita_em
					    where a.id = :id
					    order by c.publicado_em, c.id
					    limit (select meta_total from acoes where id = :id)
					)
					select count(*) filter (where chamada <> 'nenhuma') as parte, count(*) as total, 0 as vendas,
					       cast(max(publicado_em) at time zone 'America/Sao_Paulo' as date) as ultimo_dia
					from proximos
					""";
			// O Instagram só dá o total do dia. Por isso a conta começa no dia seguinte à ação
			// e termina no dia em que chegou gente suficiente.
			case CLIQUES_DA_BIO, LEADS_DA_PAGINA -> """
					with a as (
					    select *, cast(feita_em at time zone 'America/Sao_Paulo' as date) as dia_da_acao
					    from acoes where id = :id
					),
					dias as (
					    select t.dia,
					           sum(t.quantidade) filter (where t.etapa = 'visita_perfil') as visitas,
					           sum(t.quantidade) filter (where t.etapa = 'clique_link') as cliques,
					           (select count(distinct e.pessoa) from eventos e
					            where e.etapa = 'lead'
					              and e.ocorrido_em >= t.dia::timestamp at time zone 'America/Sao_Paulo'
					              and e.ocorrido_em < (t.dia + 1)::timestamp at time zone 'America/Sao_Paulo') as leads
					    from a
					    join totais_diarios t on t.dia > a.dia_da_acao
					    group by t.dia
					),
					contas as (
					    select d.dia,
					           case a.medida when 'CLIQUES_DA_BIO' then d.cliques else d.leads end as parte,
					           case a.medida when 'CLIQUES_DA_BIO' then d.visitas else d.cliques end as total
					    from dias d cross join a
					),
					acumulado as (
					    select *, coalesce(sum(total) over (order by dia rows between unbounded preceding and 1 preceding), 0) as ja_tinha
					    from contas
					)
					select coalesce(sum(parte), 0) as parte, coalesce(sum(total), 0) as total, 0 as vendas, max(dia) as ultimo_dia
					from acumulado
					where ja_tinha < (select meta_total from a)
					""";
		}).param("id", acao.id()).query(Medicao.class).optional().orElse(new Medicao(0, 0, 0, null));
	}

}
