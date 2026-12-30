-- Calcula o funil de um período. Parâmetros:
--   :inicio e :fim  primeiro e último dia, ambos incluídos
--   :origem         reels, stories, post... ou null para todas

-- 1. As etapas na ordem certa, para aparecerem mesmo quando o volume é zero.
with etapas (ordem, etapa, nome) as (
    values (1, 'alcance',       'Alcance'),
           (2, 'visita_perfil', 'Visita ao perfil'),
           (3, 'clique_link',   'Clique no link'),
           (4, 'lead',          'Lead'),
           (5, 'conversa',      'Conversa'),
           (6, 'venda',         'Venda')
),

-- 2. O volume de cada etapa, juntando as duas tabelas.
volumes as (
    select etapa, sum(quantidade) as volume
    from totais_diarios
    where dia between cast(:inicio as date) and cast(:fim as date)
      and (cast(:origem as text) is null or origem = cast(:origem as text))
    group by etapa

    union all

    -- "distinct" conta pessoas, não ações: quem compra duas vezes conta uma.
    select etapa, count(distinct pessoa) as volume
    from eventos
    where ocorrido_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
      and ocorrido_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
      and (cast(:origem as text) is null or origem = cast(:origem as text))
    group by etapa
),

funil as (
    select e.ordem, e.etapa, e.nome, coalesce(v.volume, 0) as volume
    from etapas e
    left join volumes v on v.etapa = e.etapa
)

-- 3. A conversão: volume da etapa dividido pelo da etapa anterior (lag).
--    "nullif" evita a divisão por zero.
select ordem,
       etapa,
       nome,
       volume,
       round(100.0 * volume / nullif(lag(volume) over (order by ordem), 0), 1) as conversao_pct
from funil
order by ordem
