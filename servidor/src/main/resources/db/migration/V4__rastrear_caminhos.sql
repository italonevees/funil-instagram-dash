-- Por onde a pessoa chegou, anotado quando ela vira lead:
--   link   = tocou no link do story
--   direct = comentou ou respondeu uma palavra-chave e recebeu o link no direct
--   bio    = foi ao perfil e tocou no link da bio
-- Nulo significa "não sabemos", e a tela mostra quantos são.
alter table eventos add column caminho text check (caminho in ('link', 'direct', 'bio'));

-- Cliques nos nossos links com código. Guarda só o conteúdo, o caminho e a hora: nada sobre a pessoa.
create table cliques (
    id          bigint generated always as identity primary key,
    conteudo_id bigint      references conteudos, -- nulo no link geral da bio
    caminho     text        not null check (caminho in ('link', 'direct', 'bio')),
    ocorrido_em timestamptz not null default now()
);
create index cliques_conteudo_idx on cliques (conteudo_id);
