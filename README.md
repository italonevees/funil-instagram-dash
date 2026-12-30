<p align="center">
  <img src="docs/img/capa.webp" alt="Do número à ação: um dashboard do funil do Instagram que diz o que replicar, testar de novo ou evitar. 6 etapas, 3 formatos, 2 telas e 17 testes" width="100%">
</p>

<h1 align="center">Funil do Instagram</h1>

<p align="center">
  Um dashboard que mostra onde as pessoas param antes de comprar<br>
  e transforma cada número em uma ação, com meta para saber se funcionou.
</p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-338CED?style=flat-square&logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2" src="https://img.shields.io/badge/Spring_Boot-4.2-338CED?style=flat-square&logo=springboot&logoColor=white">
  <img alt="PostgreSQL 18" src="https://img.shields.io/badge/PostgreSQL-18-338CED?style=flat-square&logo=postgresql&logoColor=white">
  <img alt="JavaScript sem framework" src="https://img.shields.io/badge/JavaScript-sem_framework-338CED?style=flat-square&logo=javascript&logoColor=white">
  <img alt="Docker Compose" src="https://img.shields.io/badge/Docker-Compose-191919?style=flat-square&logo=docker&logoColor=white">
  <img alt="17 testes" src="https://img.shields.io/badge/testes-17-E76624?style=flat-square">
</p>

<p align="center"><sub>Os números das imagens são inventados e não representam um perfil real.</sub></p>

---

## Índice

1. [Em resumo](#em-resumo)
2. [Um exemplo](#um-exemplo)
3. [As duas telas](#as-duas-telas)
4. [Como o dashboard decide](#como-o-dashboard-decide)
5. [Palavras usadas aqui](#palavras-usadas-aqui)
6. [Decisões principais](#decisões-principais)
7. [Problemas que deram trabalho](#problemas-que-deram-trabalho)
8. [Como foi feito](#como-foi-feito)
9. [Qualidade e limites](#qualidade-e-limites)
10. [Rodar e manter](#rodar-e-manter)
11. [Ferramentas e autoria](#ferramentas-e-autoria)

---

## Em resumo

Quem vende pelo Instagram costuma receber um relatório com alcance, curtidas e seguidores. Ele conta o que aconteceu, mas não diz o que fazer na próxima semana.

Este dashboard faz essa ponte. Ele acompanha o caminho até a compra, compara os conteúdos e diz **o que replicar, o que testar de novo e o que evitar**. O critério principal é a venda. Os outros números entram para explicar o resultado.

| | |
|---|---|
| **O que é** | Dashboard do funil do Instagram, do alcance à venda |
| **Para quem** | Quem decide o próximo conteúdo: social media, copy, tráfego e gestão |
| **O que responde** | Em qual etapa as pessoas param, o que traz venda e o que fazer agora |
| **Feito com** | Java, SQL, JavaScript, HTML e CSS |
| **Dados** | De exemplo, inventados para demonstrar o uso |

---

## Um exemplo

Em 30 dias, o perfil de exemplo alcançou 48.128 e fez 21 vendas. De onde elas vieram?

<p align="center">
  <img src="docs/img/exemplo.webp" alt="Reels: 56% do alcance e 2 vendas. Posts: 25% do alcance e 3 vendas. Stories: 19% do alcance e 16 vendas, ou 76% do total" width="100%">
</p>

Só pelo alcance, a decisão seria fazer mais reels. Mas os reels trouxeram 2 vendas, e os stories, com 19% do alcance, trouxeram 16.

E o conteúdo com mais leads em relação ao normal? O reel "5 mensagens prontas para vender" não vendeu nada. O dashboard não manda descartá-lo: mostra que o conteúdo funcionou e que o ponto a rever é a conversa depois do lead. O caminho completo está em [Como o dashboard decide](#como-o-dashboard-decide).

---

## As duas telas

### Funil

<p align="center">
  <img src="docs/img/funil.webp" alt="Tela do funil: alcance de 48.128, 132 leads e 21 vendas; a passagem de cada etapa para a próxima; e um gráfico em que os reels trazem 56% do alcance e os stories, 76% das vendas" width="100%">
</p>

| Bloco | Pergunta que responde |
|---|---|
| **Quatro números** | Como foi o período: alcance, leads, vendas e vendas a cada 100 leads |
| **Quantos passam para a próxima etapa** | Onde as pessoas param |
| **Quem traz alcance e quem traz venda** | Qual origem merece mais esforço |

As seis etapas são alcance, visita ao perfil, clique no link, lead, conversa e venda.

### Conteúdos

<p align="center">
  <img src="docs/img/conteudos.webp" alt="Tela de conteúdos com o plano de ação dos reels: dois para replicar e um para testar de novo, cada um com o motivo, o que fazer e a meta" width="100%">
</p>

| Bloco | Pergunta que responde |
|---|---|
| **Plano de ação** | O que replicar, testar de novo ou evitar, e por quê |
| **O que os melhores têm em comum** | Quais temas, ganchos e chamadas trazem mais leads |
| **Todos os números** | O que cada conteúdo rendeu, só com o que o Instagram informa para aquele formato |

---

## Como o dashboard decide

Cada conteúdo faz o mesmo caminho, do número à ação:

<p align="center">
  <img src="docs/img/decisao.webp" alt="O caminho de um reel: 7 leads e nenhuma venda; 2,1 vezes o normal de leads; veredito testar de novo, mantendo o conteúdo e revendo a conversa e a oferta; meta de 1 venda entre os próximos 7 leads" width="100%">
</p>

Reels são comparados só com reels, posts com posts e stories com stories. O **normal** é a média de leads a cada mil de alcance daquele formato no período.

| Veredito | Regra |
|---|---|
| ✓ **Replicar** | Pelo menos 1,5 vez o normal de leads e ao menos 1 venda |
| ✕ **Evitar** | Metade do normal de leads ou menos e nenhuma venda |
| ↻ **Testar de novo** | Todo o resto, inclusive quando o alcance foi pequeno demais para concluir |

Os limites são escolhas deste projeto, não uma regra de mercado, e podem ser ajustados.

---

## Palavras usadas aqui

| Palavra | O que significa |
|---|---|
| **Funil** | O caminho da pessoa, de ver um conteúdo até comprar. A cada etapa, menos gente continua |
| **Alcance** | Quantas pessoas viram o conteúdo |
| **Lead** | Quem demonstrou interesse e pode ser contatado |
| **Conversão** | A parte das pessoas que passou de uma etapa para a próxima |
| **Gancho** | O começo do conteúdo, que faz a pessoa parar para ver |
| **Chamada** | O pedido de ação, como "comente a palavra" ou "toque no link" |

---

## Decisões principais

| Decisão | Por quê |
|---|---|
| Venda acima de alcance | O conteúdo mais visto nem sempre é o que vende |
| Taxa no lugar do total | Dez leads em mil pessoas valem mais do que dez em vinte mil |
| Toda recomendação tem meta | Sem meta, não dá para saber se a ação funcionou |
| SQL direto, sem gerador de consultas | A conta fica em um arquivo comentado, fácil de conferir |
| Barra do funil em porcentagem, não em volume | Ao lado de 48 mil de alcance, 21 vendas seriam invisíveis |
| Dados de exemplo em um espaço separado do banco | O inventado nunca se mistura com o real |
| Tela sem framework | São duas páginas. Um framework seria peso a mais |

---

## Problemas que deram trabalho

| Problema | Solução |
|---|---|
| **O Instagram não informa seguidores por reel** | Estimativa: tira do total do dia os seguidores que vieram de posts e stories e dá a cada reel só a parte proporcional ao alcance dele. Aparece como estimativa e não entra no veredito |
| **Conversão distorcida em períodos curtos** | Parte das vendas é de quem chegou antes do período. A tela avisa quando há menos de 14 dias |
| **Diagnóstico apontava a causa errada** | Os sinais seguem a ordem em que a pessoa vive o conteúdo. Se ela saiu nos 3 primeiros segundos, o problema é o começo, não a falta de compartilhamento |
| **Meta abstrata demais** | Em vez de "42 leads a cada mil", a meta é o número de leads esperado para um alcance parecido |

---

## Como foi feito

### Tecnologias

| Parte | Linguagem ou ferramenta | Papel no projeto |
|---|---|---|
| **Servidor** | Java 21 e Spring Boot 4.2 | Recebe os pedidos da tela, aplica as regras e devolve os dados em JSON |
| **Banco de dados** | PostgreSQL 18 | Guarda os totais do dia, os conteúdos e os passos de cada pessoa |
| **Consultas** | SQL, com o `JdbcClient` do Spring | Calcula o funil e o resultado de cada conteúdo |
| **Versões do banco** | Flyway | Cria as tabelas e registra cada mudança em um arquivo numerado |
| **Tela** | HTML, CSS e JavaScript | Monta as páginas e reage aos filtros, sem framework |
| **Gráfico** | Chart.js 4.6 | Compara as origens. O arquivo fica no projeto, sem depender de outro site |
| **Ambiente** | Docker Compose | Liga o banco com um comando, sem instalá-lo no computador |
| **Testes** | JUnit, AssertJ e MockMvc | Conferem as contas, as regras e as respostas da API |

### Caminho dos dados

```mermaid
flowchart LR
    T[Tela<br>HTML, CSS e JS] -- período, origem e formato --> A[API<br>Java]
    A -- SQL --> B[(PostgreSQL)]
    B -- resultados --> A
    A -- JSON --> T
    style T fill:#338ced,stroke:#338ced,color:#0b0b0b
    style A fill:#e76624,stroke:#e76624,color:#0b0b0b
    style B fill:#fbb315,stroke:#fbb315,color:#0b0b0b
```

| Endereço | O que devolve |
|---|---|
| `/api/funil?inicio=&fim=&origem=` | Volume e conversão das seis etapas. `origem` é opcional |
| `/api/conteudos?inicio=&fim=&formato=` | Veredito, motivo, ação e meta de cada conteúdo. `formato` aceita `reels`, `post` ou `stories` |
| `/api/filtros` | Origens e datas que existem no banco |

O topo do funil e o fundo ficam em tabelas diferentes. O Instagram informa alcance, visitas e cliques só como total. A partir do lead, cada pessoa tem um código, e nunca o nome.

### Pastas

```
funil-instagram-dash/
├── docs/img/                      → imagens deste README
└── servidor/
    ├── compose.yaml               → liga o PostgreSQL no Docker
    ├── pom.xml                    → bibliotecas do projeto
    └── src/
        ├── main/java/.../funil/       → API do funil e dos filtros
        ├── main/java/.../conteudos/   → API e regras de decisão dos conteúdos
        ├── main/resources/
        │   ├── db/migration/      → criação das tabelas, em ordem
        │   ├── db/exemplo/        → dados inventados
        │   ├── sql/               → consultas do funil e dos conteúdos
        │   └── static/            → as duas páginas
        └── test/java/             → testes
```

---

## Qualidade e limites

- **Testes:** 17 no total. Cobrem os números do funil, os filtros, as entradas inválidas e as regras de decisão.
- **Segurança:** os filtros entram no SQL como parâmetros, nunca colados no texto. Servidor e banco só aceitam acesso do próprio computador.
- **Privacidade:** as pessoas são registradas por código, sem nome nem telefone.
- **Telas:** testado em 390 e 1100 px de largura, sem rolagem lateral na página.

**O que considerar ao ler os números**

- O projeto é uma demonstração com dados de exemplo e não se conecta a uma conta do Instagram.
- O alcance é a soma dos dias: quem viu em dois dias conta duas vezes.
- Com poucas vendas, o veredito é uma pista para o próximo teste, não uma prova.

---

## Rodar e manter

Precisa de **Java 21** e **Docker**. O Maven vem junto com o projeto.

```bash
cd servidor
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=exemplo
```

Depois, abra `http://localhost:8080`. Sem a parte `-Dspring-boot.run.profiles=exemplo`, o servidor usa as tabelas oficiais, que começam vazias e prontas para dados reais.

Para rodar os testes, com o banco ligado: `./mvnw test`.

| Quero… | Onde mexer |
|---|---|
| Mudar quando um conteúdo vira "replicar" ou "evitar" | Limites no topo do `AnalisadorDeConteudos.java` |
| Mudar o cálculo do funil | `sql/funil.sql` |
| Mudar uma tabela | Criar um novo arquivo em `db/migration`, como `V3__...sql`. Os já aplicados não são editados |
| Mudar uma cor | Variáveis no `:root` do `estilo.css` |
| Trocar os dados de exemplo | `db/exemplo/R__dados_de_exemplo.sql` |

---

## Ferramentas e autoria

**Como foi feito:** projeto dirigido por Ítalo Neves e construído em conjunto com o Claude Code, no desenho, no código e na documentação.

**Ferramentas:** Claude Code · IntelliJ IDEA · Docker · Git e GitHub.

**Autoria:** Ítalo Neves · [GitHub](https://github.com/italonevees) · [LinkedIn](https://www.linkedin.com/in/%C3%ADtalo-neves-447ba0246/) · [Instagram](https://www.instagram.com/italo.nevees/)

O Chart.js é distribuído com licença MIT.
