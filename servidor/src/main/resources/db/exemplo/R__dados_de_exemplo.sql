-- DADOS INVENTADOS, de 01/12/2026 a 30/12/2026. Não representam o Instagram real.

-- Trava de segurança: este arquivo só pode rodar no espaço "exemplo".
do $$
begin
    if current_schema() <> 'exemplo' then
        raise exception 'Dados de exemplo só podem ir para o schema exemplo';
    end if;
end $$;

truncate acoes, cliques, eventos, totais_diarios, metricas_conteudo, conteudos, seguidores_diarios restart identity;

-- Topo do funil: um total por dia, origem e etapa.
-- "variacao" faz os números subirem e descerem um pouco a cada dia.
insert into totais_diarios (dia, origem, etapa, quantidade)
select date '2026-12-01' + n, b.origem, b.etapa, round(b.media * v.variacao)
from generate_series(0, 29) as n
cross join (values
    ('reels',   'alcance',       900),
    ('reels',   'visita_perfil',  54),
    ('reels',   'clique_link',     5),
    ('stories', 'alcance',       300),
    ('stories', 'visita_perfil',  45),
    ('stories', 'clique_link',     9),
    ('post',    'alcance',       400),
    ('post',    'visita_perfil',  32),
    ('post',    'clique_link',     4)
) as b (origem, etapa, media)
cross join lateral (select 0.8 + (n * 7 % 11) * 0.04 as variacao) as v;

-- Conteúdos fictícios. As colunas "por mil" são a cada 1.000 pessoas alcançadas.
create temporary table roteiro on commit drop as
select *
from (values
    -- formato, dia, título, tema, gancho, chamada, alcance, compart, salvos, visitas, seguid, toques, respostas, saídas, pulos, leads, conversas, vendas
    ('reels',    2, '3 erros que travam suas vendas',      'tutorial',   'erro comum', 'palavra-chave', 2100, 24, 38, null, null, null, null, null, 31.0, 7, 4, 1),
    ('reels',    5, 'Um dia comigo no escritório',         'bastidores', 'história',   'nenhuma',       1800,  5,  4, null, null, null, null, null, 58.0, 0, 0, 0),
    ('reels',    8, 'Como responder "tá caro"',            'tutorial',   'pergunta',   'palavra-chave', 1500, 27, 41, null, null, null, null, null, 34.0, 6, 3, 1),
    ('reels',   11, 'Minha mesa de trabalho',              'bastidores', 'história',   'nenhuma',       1700,  4,  5, null, null, null, null, null, 55.0, 1, 0, 0),
    ('reels',   14, 'Cliente conta o resultado',           'depoimento', 'história',   'link',          1300, 12, 14, null, null, null, null, null, 44.0, 3, 2, 0),
    ('reels',   17, 'Áudio do momento',                    'tendência',  'pergunta',   'nenhuma',       1900, 31,  6, null, null, null, null, null, 39.0, 1, 0, 0),
    ('reels',   20, '5 mensagens prontas para vender',     'tutorial',   'número',     'palavra-chave', 1600, 29, 52, null, null, null, null, null, 33.0, 7, 2, 0),
    ('reels',   23, 'Aviso rápido sobre as vagas',         'oferta',     'pergunta',   'link',           500,  6,  4, null, null, null, null, null, 47.0, 1, 0, 0),

    ('post',     1, 'Checklist para vender no direct',     'tutorial',   'número',     'palavra-chave', 1150, 21, 62,   74,    9, null, null, null, null, 6, 4, 2),
    ('post',     5, 'Foto da equipe',                      'bastidores', 'história',   'nenhuma',       1100,  3,  3,   48,    2, null, null, null, null, 0, 0, 0),
    ('post',     9, 'Antes e depois de uma cliente',       'depoimento', 'história',   'link',           900, 14, 22,   80,    6, null, null, null, null, 4, 2, 1),
    ('post',    13, 'Frase motivacional',                  'tendência',  'história',   'nenhuma',       1000, 18,  9,   22,    3, null, null, null, null, 0, 0, 0),
    ('post',    17, 'Como montar sua oferta',              'tutorial',   'pergunta',   'palavra-chave', 1050, 17, 55,   66,    7, null, null, null, null, 5, 2, 0),
    ('post',    21, 'Promoção de fim de ano',              'oferta',     'número',     'link',          1000,  8, 10,   60,    2, null, null, null, null, 2, 1, 0),
    ('post',    24, 'Bastidores da entrega',               'bastidores', 'história',   'link',           600,  5,  7,   50,    3, null, null, null, null, 1, 0, 0),

    ('stories',  1, 'Enquete: vender no direct é difícil?','tutorial',   'pergunta',   'palavra-chave',  210, 10, null, 90,   10,   52,   67,   70, null,  9, 6, 2),
    ('stories',  3, 'Café da manhã',                       'bastidores', 'história',   'nenhuma',        230,  4, null, 30,    4,    0,   13,  170, null,  1, 0, 0),
    ('stories',  5, 'Mensagem de uma cliente',             'depoimento', 'história',   'link',           220, 14, null, 95,    9,  118,   32,   68, null, 11, 7, 3),
    ('stories',  7, 'Caixinha de perguntas',               'tutorial',   'pergunta',   'palavra-chave',  240,  8, null, 88,    8,   50,   92,   75, null, 10, 6, 2),
    ('stories',  9, 'Repost de um meme',                   'tendência',  'história',   'nenhuma',        250, 28, null, 20,    0,    0,   16,  148, null,  1, 0, 0),
    ('stories', 11, 'Últimas vagas do mês',                'oferta',     'número',     'link',           230,  9, null, 91,    4,  139,   26,   83, null, 12, 8, 4),
    ('stories', 13, 'Chegando no escritório',              'bastidores', 'história',   'nenhuma',        215,  5, null, 33,    5,    0,   19,  163, null,  2, 1, 0),
    ('stories', 15, 'Resultado em 30 dias',                'depoimento', 'número',     'link',           225, 13, null, 84,    9,  107,   27,   76, null,  9, 6, 2),
    ('stories', 17, 'Dica rápida de roteiro',              'tutorial',   'pergunta',   'link',           220, 14, null, 77,    5,   86,   36,   82, null,  6, 3, 1),
    ('stories', 19, 'Sequência longa sobre a rotina',      'bastidores', 'história',   'link',           235,  4, null, 38,    0,   34,   13,  213, null,  3, 1, 0),
    ('stories', 21, 'Promoção relâmpago',                  'oferta',     'pergunta',   'link',            50, 20, null, 80,    0,  100,   20,   80, null,  1, 1, 0),
    ('stories', 23, 'Perguntas sobre o método',            'tutorial',   'pergunta',   'palavra-chave',  225,  9, null, 84,    9,   58,   71,   80, null,  7, 4, 1)
) as r (formato, dia, titulo, tema, gancho, chamada, alcance, compart, salvos, visitas, seguidores,
        toques, respostas, saidas, pulos, leads, conversas, vendas);

insert into conteudos (formato, titulo, tema, gancho, chamada, capa, publicado_em)
select formato, titulo, tema, gancho, chamada,
       'capas/exemplo/' || formato || '-' || lpad(dia::text, 2, '0') || '.svg',
       (date '2026-11-30' + dia + time '09:00') at time zone 'America/Sao_Paulo'
from roteiro
order by dia, formato;

-- Divide o total de cada conteúdo pelos dias em que ele circulou: reels 5, posts 4 e stories 1.
-- Arredondar o acumulado, e não cada dia, faz a soma dos dias bater com o total.
insert into metricas_conteudo (conteudo_id, dia, alcance, compartilhamentos, salvamentos, visitas_perfil,
                               seguidores, toques_link, respostas, saidas, pulos_pct)
select c.id,
       date '2026-11-30' + r.dia + d,
       round(r.alcance * f.ate) - round(r.alcance * f.antes),
       round(r.alcance * r.compart    / 1000.0 * f.ate) - round(r.alcance * r.compart    / 1000.0 * f.antes),
       round(r.alcance * r.salvos     / 1000.0 * f.ate) - round(r.alcance * r.salvos     / 1000.0 * f.antes),
       round(r.alcance * r.visitas    / 1000.0 * f.ate) - round(r.alcance * r.visitas    / 1000.0 * f.antes),
       round(r.alcance * r.seguidores / 1000.0 * f.ate) - round(r.alcance * r.seguidores / 1000.0 * f.antes),
       round(r.alcance * r.toques     / 1000.0 * f.ate) - round(r.alcance * r.toques     / 1000.0 * f.antes),
       round(r.alcance * r.respostas  / 1000.0 * f.ate) - round(r.alcance * r.respostas  / 1000.0 * f.antes),
       round(r.alcance * r.saidas     / 1000.0 * f.ate) - round(r.alcance * r.saidas     / 1000.0 * f.antes),
       r.pulos
from roteiro r
join conteudos c on c.titulo = r.titulo
cross join lateral (select case r.formato when 'reels' then 5 when 'post' then 4 else 1 end as dias) as v
cross join lateral generate_series(0, v.dias - 1) as d
cross join lateral (select d::numeric / v.dias as antes, (d + 1)::numeric / v.dias as ate) as f;

-- Cliques nos links com código. Nos stories, a mesma quantidade que o Instagram informa em toques_link.
insert into cliques (conteudo_id, caminho, ocorrido_em)
select c.id,
       case
           when c.chamada = 'palavra-chave' then 'direct'
           when c.chamada = 'link' and c.formato = 'stories' then 'link'
           else 'bio'
       end,
       c.publicado_em + make_interval(mins => 20 * n)
from roteiro r
join conteudos c on c.titulo = r.titulo
left join (select conteudo_id, sum(toques_link)::int as toques from metricas_conteudo group by conteudo_id) m
       on m.conteudo_id = c.id
cross join lateral generate_series(1, coalesce(m.toques, 4 * r.leads + r.dia % 4)) as n;

insert into seguidores_diarios (dia, novos)
select date '2026-12-01' + n, 8 + n * 5 % 7
from generate_series(0, 29) as n;

-- Fundo do funil: pessoas fictícias. Algumas não têm conteúdo identificado, como na vida real.
with grupos as (
    select r.formato as origem, c.id as conteudo_id, r.dia, r.leads, r.conversas, r.vendas
    from roteiro r
    join conteudos c on c.titulo = r.titulo
    union all
    values ('reels', null::bigint, 6, 4, 1, 0), ('post', null, 10, 3, 1, 0), ('stories', null, 14, 9, 5, 1)
),
pessoas as (
    select g.origem,
           g.origem || '-' || lpad((row_number() over (partition by g.origem order by g.dia, i))::text, 3, '0') as pessoa,
           g.conteudo_id,
           -- Só o story tem link próprio. Sem conteúdo, a maioria veio pelo link geral da bio; de alguns, não sabemos.
           case
               when g.conteudo_id is null then case when i not in (1, 5) then 'bio' end
               when c.chamada = 'palavra-chave' then 'direct'
               when c.chamada = 'link' and c.formato = 'stories' then 'link'
               else 'bio'
           end as caminho,
           i,
           g.conversas,
           g.vendas,
           -- vira lead de 1 hora a 2 dias depois da publicação
           (date '2026-11-30' + g.dia + i % 3 + make_interval(hours => 10 + i))
               at time zone 'America/Sao_Paulo' as virou_lead_em
    from grupos g
    left join conteudos c on c.id = g.conteudo_id
    cross join lateral generate_series(1, g.leads) as i
)
insert into eventos (pessoa, origem, etapa, ocorrido_em, conteudo_id, caminho)
select pessoa, origem, 'lead', virou_lead_em, conteudo_id, caminho from pessoas
union all
select pessoa, origem, 'conversa', virou_lead_em + interval '1 day', null, null from pessoas where i <= conversas
union all
select pessoa, origem, 'venda', virou_lead_em + interval '3 days', null, null from pessoas where i <= vendas;

-- Ações que o time fictício assumiu em 10/12, com os textos e números que o dash mostrava naquele dia.
insert into acoes (chave, area, fazer, porque, meta, medida, formato, caminho, conteudo_base, antes_parte, antes_total,
                   meta_parte, meta_total, meta_vendas, situacao, criada_em, feita_em)
select a.chave || coalesce(c.id::text, ''), a.area, a.fazer, a.porque, a.meta, a.medida, a.formato, a.caminho, c.id,
       a.antes_parte, a.antes_total, a.meta_parte, a.meta_total, a.meta_vendas, a.situacao,
       timestamp '2026-12-10 18:00' at time zone 'America/Sao_Paulo',
       a.feita_em at time zone 'America/Sao_Paulo'
from (values
    ('caminho-stories-link', 'Social media', 'Colocar o link com código em mais stories.',
     'De cada 100 leads, 27 compram. Nos outros caminhos dos stories, 19.', 'Pelo menos 3 vendas nos próximos 11 leads.',
     'VENDAS_DO_CAMINHO', 'stories', 'link', null, 3, 11, 3, 11, 0, 'FEITA', timestamp '2026-12-11 09:00'),
    ('bio', 'Perfil e páginas', 'Na bio, dizer em uma frase o que a pessoa ganha ao tocar no link.',
     'De cada 100 visitas ao perfil, 14 viram clique no link.',
     'Chegar a 17 cliques a cada 100 visitas, nas próximas 1.000 visitas.',
     'CLIQUES_DA_BIO', null, null, null, 180, 1315, 170, 1000, 0, 'FEITA', timestamp '2026-12-12 10:00'),
    ('chamadas', 'Copy', 'Terminar todo conteúdo com uma chamada: palavra-chave ou link.',
     '4 conteúdos saíram sem chamada e trouxeram 2 leads e nenhuma venda.', 'Nenhum sem chamada nos próximos 10 conteúdos.',
     'CHAMADAS', null, null, null, 7, 11, 10, 10, 0, 'FEITA', timestamp '2026-12-18 15:00'),
    ('refazer-', 'Social media', 'Publicar outro reel na linha de “Como responder ''tá caro''”.',
     'Trouxe 1,7 vez a média de leads e 1 venda.', 'Pelo menos 6 leads e 1 venda, com um alcance parecido.',
     'CONTEUDO_NOVO', 'reels', null, 'Como responder "tá caro"', 6, 1500, 6, 1200, 1, 'FAZENDO', null),
    ('pagina', 'Perfil e páginas', 'Na página do link, deixar um só pedido principal, visível sem rolar.',
     'Para cada 100 cliques entram 33 leads, já contando os que chegam por palavra-chave.',
     'Chegar a 40 leads a cada 100 cliques, nos próximos 200 cliques.',
     'LEADS_DA_PAGINA', null, null, null, 59, 180, 80, 200, 0, 'A_FAZER', null)
) as a (chave, area, fazer, porque, meta, medida, formato, caminho, base, antes_parte, antes_total,
        meta_parte, meta_total, meta_vendas, situacao, feita_em)
left join conteudos c on c.titulo = a.base;
