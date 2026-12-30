-- O que o time decidiu fazer, com a meta e o número do dia da decisão.
-- Guarda uma cópia dos textos e dos números: a sugestão muda com o período, a decisão não.
create table acoes (
    id             bigint generated always as identity primary key,
    chave          text        not null, -- identifica a sugestão, para não entrar duas vezes
    area           text        not null check (area in ('Social media', 'Copy', 'Perfil e páginas')),
    fazer          text        not null,
    porque         text        not null,
    meta           text        not null,

    -- Como conferir a meta (Medida.java explica cada tipo)
    medida         text        not null check (medida in ('VENDAS_DO_CAMINHO', 'VENDAS_DO_CONTEUDO', 'CONTEUDO_NOVO',
                                                          'ALCANCE_NOVO', 'CHAMADAS', 'CLIQUES_DA_BIO', 'LEADS_DA_PAGINA')),
    formato        text,
    caminho        text,
    conteudo_base  bigint      references conteudos, -- o conteúdo que inspirou a ação
    antes_parte    integer     not null,
    antes_total    integer     not null,
    meta_parte     integer     not null,
    meta_total     integer     not null,
    meta_vendas    integer     not null default 0,

    situacao       text        not null default 'A_FAZER' check (situacao in ('A_FAZER', 'FAZENDO', 'FEITA', 'DESCARTADA')),
    conteudo_novo  bigint      references conteudos, -- o conteúdo que saiu da ação
    criada_em      timestamptz not null default now(),
    feita_em       timestamptz, -- a contagem do resultado começa aqui

    -- Uma ação feita e depois tirada da lista mantém a data, para poder voltar com o resultado.
    check (situacao = 'DESCARTADA' or (situacao = 'FEITA') = (feita_em is not null))
);

-- A mesma sugestão não pode estar aberta duas vezes, nem com dois cliques seguidos.
create unique index acoes_abertas_idx on acoes (chave) where situacao in ('A_FAZER', 'FAZENDO');
