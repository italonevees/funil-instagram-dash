-- Topo do funil: o Instagram só informa o total do dia, sem dizer quem é cada pessoa.
create table totais_diarios (
    dia         date    not null,
    origem      text    not null,
    etapa       text    not null check (etapa in ('alcance', 'visita_perfil', 'clique_link')),
    quantidade  integer not null check (quantidade >= 0),

    -- Um único total por dia, origem e etapa: evita contar o mesmo dia duas vezes.
    primary key (dia, origem, etapa)
);

-- Fundo do funil: cada linha é algo que uma pessoa identificada fez.
create table eventos (
    id           bigint generated always as identity primary key,
    pessoa       text        not null, -- um código, nunca o nome ou o telefone
    origem       text        not null,
    etapa        text        not null check (etapa in ('lead', 'conversa', 'venda')),
    ocorrido_em  timestamptz not null
);

-- O dashboard vai filtrar por período; o índice acelera essa busca.
create index eventos_ocorrido_em_idx on eventos (ocorrido_em);
