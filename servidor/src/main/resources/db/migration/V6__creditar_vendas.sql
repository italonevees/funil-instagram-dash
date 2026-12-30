-- De quem é a venda: do último contato (lead) que a pessoa fez ANTES de comprar.
-- Uma regra só, usada em todas as telas. Sem ela, quem passou por dois conteúdos contaria
-- como duas vendas, e uma compra antiga seria creditada a um conteúdo visto depois.
create view vendas_creditadas as
select distinct on (v.id)
       v.id, v.pessoa, v.ocorrido_em as vendeu_em,
       l.id as lead_id, l.origem, l.caminho, l.conteudo_id
from eventos v
join eventos l on l.pessoa = v.pessoa and l.etapa = 'lead' and l.ocorrido_em <= v.ocorrido_em
where v.etapa = 'venda'
order by v.id, l.ocorrido_em desc, l.id desc;
