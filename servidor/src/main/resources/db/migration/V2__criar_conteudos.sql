-- Cada post, reel ou story publicado, com o que nós sabemos sobre ele.
create table conteudos (
    id            bigint generated always as identity primary key,
    formato       text        not null check (formato in ('post', 'reels', 'stories')),
    titulo        text        not null,
    tema          text        not null, -- tutorial, bastidores, depoimento...
    gancho        text        not null, -- como começa: pergunta, número, história...
    chamada       text        not null, -- o que pede no fim: palavra-chave, link ou nenhuma
    publicado_em  timestamptz not null
);

-- O que cada conteúdo ganhou em cada dia.
-- Nulo significa "o Instagram não informa isso para este formato", que é diferente de zero.
create table metricas_conteudo (
    conteudo_id        bigint  not null references conteudos,
    dia                date    not null,
    alcance            integer not null check (alcance >= 0),
    compartilhamentos  integer not null check (compartilhamentos >= 0),
    salvamentos        integer check (salvamentos >= 0),
    visitas_perfil     integer check (visitas_perfil >= 0),
    seguidores         integer check (seguidores >= 0),
    toques_link        integer check (toques_link >= 0),
    respostas          integer check (respostas >= 0),
    saidas             integer check (saidas >= 0),
    pulos_pct          numeric(5, 2) check (pulos_pct between 0 and 100), -- saiu nos 3 primeiros segundos

    primary key (conteudo_id, dia)
);

-- Novos seguidores da conta inteira, por dia. Serve para estimar os dos reels.
create table seguidores_diarios (
    dia    date    primary key,
    novos  integer not null check (novos >= 0)
);

-- Qual conteúdo trouxe a pessoa. Preenchido no lead; nulo quando não sabemos.
alter table eventos add column conteudo_id bigint references conteudos;
create index eventos_conteudo_idx on eventos (conteudo_id);
