-- O resultado de cada conteúdo de um formato, publicado no período.
-- Os números somam tudo o que ele rendeu até hoje, mesmo depois do período.
-- Parâmetros: :inicio, :fim e :formato (post, reels ou stories)

with metricas as (
    select conteudo_id,
           sum(alcance)           as alcance,
           sum(compartilhamentos) as compartilhamentos,
           sum(salvamentos)       as salvamentos,
           sum(visitas_perfil)    as visitas_perfil,
           sum(seguidores)        as seguidores,
           sum(toques_link)       as toques_link,
           sum(respostas)         as respostas,
           sum(saidas)            as saidas,
           -- média que dá mais peso aos dias com mais gente
           round(sum(pulos_pct * alcance) / nullif(sum(alcance), 0), 1) as pulos_pct
    from metricas_conteudo
    group by conteudo_id
),

-- ESTIMATIVA dos seguidores dos reels, que o Instagram não informa:
-- 1. novos seguidores do dia, menos os que vieram de posts e stories
sobra as (
    select s.dia, greatest(s.novos - coalesce(sum(m.seguidores), 0), 0) as seguidores
    from seguidores_diarios s
    left join metricas_conteudo m on m.dia = s.dia
    group by s.dia, s.novos
),
-- 2. cada reel leva a parte da sobra proporcional ao alcance dele no dia.
--    O que veio de reels antigos ou de outras fontes fica sem dono, em vez de inflar os novos.
alcance_dos_reels as (
    select m.conteudo_id, m.dia, m.alcance,
           greatest(sum(m.alcance) over (partition by m.dia), coalesce(t.quantidade, 0)) as alcance_do_dia
    from metricas_conteudo m
    join conteudos c on c.id = m.conteudo_id and c.formato = 'reels'
    left join totais_diarios t on t.dia = m.dia and t.origem = 'reels' and t.etapa = 'alcance'
),
estimativa as (
    select a.conteudo_id, round(sum(s.seguidores * a.alcance::numeric / nullif(a.alcance_do_dia, 0))) as seguidores
    from alcance_dos_reels a
    join sobra s on s.dia = a.dia
    group by a.conteudo_id
),

-- A venda é do último conteúdo que trouxe a pessoa antes da compra (V6__creditar_vendas.sql).
resultado as (
    select l.conteudo_id, count(distinct l.pessoa) as leads, count(distinct v.pessoa) as vendas
    from eventos l
    left join vendas_creditadas v on v.lead_id = l.id
    where l.etapa = 'lead' and l.conteudo_id is not null
    group by l.conteudo_id
)

select c.id, c.titulo, c.capa, c.tema, c.gancho, c.chamada,
       cast(c.publicado_em at time zone 'America/Sao_Paulo' as date) as publicado_em,
       coalesce(m.alcance, 0) as alcance,
       coalesce(m.compartilhamentos, 0) as compartilhamentos,
       m.salvamentos, m.visitas_perfil,
       coalesce(m.seguidores, e.seguidores) as seguidores,
       m.toques_link,
       coalesce(m.toques_link, k.cliques) as cliques,
       m.respostas, m.saidas, m.pulos_pct,
       coalesce(r.leads, 0) as leads,
       coalesce(r.vendas, 0) as vendas
from conteudos c
left join metricas m on m.conteudo_id = c.id
left join estimativa e on e.conteudo_id = c.id
left join resultado r on r.conteudo_id = c.id
left join (select conteudo_id, count(*) as cliques from cliques group by conteudo_id) k on k.conteudo_id = c.id
where c.formato = :formato
  and c.publicado_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
  and c.publicado_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
order by c.publicado_em
