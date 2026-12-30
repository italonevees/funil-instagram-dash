-- Leads que chegaram no período, por formato e caminho, e quantos deles compraram até hoje.
-- Parâmetros: :inicio e :fim

select l.origem as formato,
       l.caminho,
       count(distinct l.pessoa) as leads,
       count(distinct v.pessoa) as vendas
from eventos l
left join eventos v on v.pessoa = l.pessoa and v.etapa = 'venda'
where l.etapa = 'lead'
  and l.ocorrido_em >= cast(:inicio as date)::timestamp at time zone 'America/Sao_Paulo'
  and l.ocorrido_em < (cast(:fim as date) + 1)::timestamp at time zone 'America/Sao_Paulo'
group by l.origem, l.caminho
order by vendas desc, leads desc, formato, caminho
