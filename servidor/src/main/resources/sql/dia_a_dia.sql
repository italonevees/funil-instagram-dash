-- Alcance, leads e vendas de cada dia. Dias sem nada aparecem com zero, para o gráfico não pular datas.
-- Parâmetros: :inicio, :fim e :origem (ou null para todas)

with limites as (
    -- Nunca vai além dos dias que têm dados: um período enorme não vira milhares de barras vazias.
    select greatest(cast(:inicio as date), min(dia)) as primeiro, least(cast(:fim as date), max(dia)) as ultimo
    from (
        select dia from totais_diarios
        union all
        select cast(ocorrido_em at time zone 'America/Sao_Paulo' as date) from eventos
    ) as com_dados
),
dias as (
    select cast(d as date) as dia from limites, generate_series(primeiro, ultimo, interval '1 day') as d
),
alcance as (
    select dia, sum(quantidade) as total
    from totais_diarios
    where etapa = 'alcance' and (cast(:origem as text) is null or origem = cast(:origem as text))
    group by dia
),
pessoas as (
    select cast(ocorrido_em at time zone 'America/Sao_Paulo' as date) as dia,
           count(distinct pessoa) filter (where etapa = 'lead') as leads,
           count(distinct pessoa) filter (where etapa = 'venda') as vendas
    from eventos
    where cast(:origem as text) is null or origem = cast(:origem as text)
    group by 1
)
select d.dia, coalesce(a.total, 0) as alcance, coalesce(p.leads, 0) as leads, coalesce(p.vendas, 0) as vendas
from dias d
left join alcance a on a.dia = d.dia
left join pessoas p on p.dia = d.dia
order by d.dia
