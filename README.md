<p align="center">
  <img src="docs/img/capa.webp" alt="Do número à ação: um dashboard do funil do Instagram que mostra o que vende, diz o que fazer e confere se funcionou. 5 telas, 3 formatos, 3 caminhos e 54 testes" width="100%">
</p>

<h1 align="center">Funil do Instagram</h1>

<p align="center">
  Um dashboard que mostra de onde vem cada venda,<br>
  diz o que fazer em seguida e confere se funcionou.
</p>

<p align="center">
  <img alt="Java 21" src="https://img.shields.io/badge/Java-21-0f4c81?style=flat-square&logo=openjdk&logoColor=white">
  <img alt="Spring Boot 4.2" src="https://img.shields.io/badge/Spring_Boot-4.2-0d6b63?style=flat-square&logo=springboot&logoColor=white">
  <img alt="PostgreSQL 18" src="https://img.shields.io/badge/PostgreSQL-18-4c1fb8?style=flat-square&logo=postgresql&logoColor=white">
  <img alt="JavaScript sem framework" src="https://img.shields.io/badge/JavaScript-sem_framework-b02848?style=flat-square&logo=javascript&logoColor=white">
  <img alt="Docker Compose" src="https://img.shields.io/badge/Docker-Compose-26323f?style=flat-square&logo=docker&logoColor=white">
  <img alt="54 testes" src="https://img.shields.io/badge/testes-54-b8430f?style=flat-square">
</p>

<p align="center"><sub>Os números das imagens são inventados e não representam um perfil real.</sub></p>

---

## Índice

1. [Em resumo](#em-resumo)
2. [Um exemplo](#um-exemplo)
3. [As cinco telas](#as-cinco-telas)
4. [Apresentar ao time](#apresentar-ao-time)
5. [Como o dashboard decide](#como-o-dashboard-decide)
6. [Como a venda é rastreada](#como-a-venda-é-rastreada)
7. [Palavras usadas aqui](#palavras-usadas-aqui)
8. [Decisões principais](#decisões-principais)
9. [Problemas que deram trabalho](#problemas-que-deram-trabalho)
10. [Como foi feito](#como-foi-feito)
11. [Qualidade e limites](#qualidade-e-limites)
12. [Rodar e manter](#rodar-e-manter)
13. [Ferramentas e autoria](#ferramentas-e-autoria)

---

## Em resumo

Quem vende pelo Instagram costuma receber um relatório com alcance, curtidas e seguidores. Ele conta o que aconteceu, mas não diz o que fazer na próxima semana.

Este dashboard faz essa ponte: **número → motivo → ação → meta → resultado**. Ele mostra onde as pessoas param, quais conteúdos e caminhos vendem, sugere a próxima ação e depois confere se a meta foi batida. O critério principal é a venda. Os outros números entram para explicar o resultado.

| | |
|---|---|
| **O que é** | Dashboard do funil do Instagram, do alcance à venda |
| **Para quem** | Quem decide o próximo conteúdo: social media, copy e gestão |
| **O que responde** | Onde as pessoas param, o que vende, o que fazer agora e se funcionou |
| **Feito com** | Java, SQL, JavaScript, HTML e CSS |
| **Dados** | De exemplo, inventados para demonstrar o uso |

---

## Um exemplo

Em 30 dias, o perfil de exemplo alcançou 48.128 e fez 21 vendas. De onde elas vieram?

<p align="center">
  <img src="docs/img/exemplo.webp" alt="Reels: 56% do alcance e 2 vendas. Posts: 25% do alcance e 3 vendas. Stories: 19% do alcance e 16 vendas, ou 76% do total" width="100%">
</p>

Só pelo alcance, a decisão seria fazer mais reels. Mas os reels trouxeram 2 vendas, e os stories, com 19% do alcance, trouxeram 16.

O dashboard vai além e mostra o caminho: 10 das 21 vendas vieram de quem viu um story e tocou no link dele. A sugestão é colocar o link com código em mais stories, com a meta de pelo menos 10 vendas nos próximos 42 leads.

---

## As cinco telas

Cada tela responde a uma pergunta. O período escolhido em uma continua valendo nas telas que têm filtro de datas.

### 1. Funil de vendas

<p align="center">
  <img src="docs/img/funil.webp" alt="Tela do funil: alcance de 48.128, 132 leads e 21 vendas; o alcance dia a dia; as seis etapas; e a simulação de 5 vendas a mais se a visita ao perfil passar de 8,2% para 10%" width="100%">
</p>

| O que dá para fazer | Para que serve |
|---|---|
| Clicar em Alcance, Leads ou Vendas | Ver esse número dia a dia |
| Clicar em uma etapa | Saber quantas pessoas pararam ali e o que costuma ajudar |
| Arrastar a barra "E se esta etapa melhorasse?" | Estimar quantas vendas viriam a mais |
| Clicar em um formato, no gráfico do fim da página | Ver o funil só dos reels, posts ou stories |

As seis etapas são alcance, visita ao perfil, clique no link, lead, conversa e venda.

### 2. Melhores conteúdos

<p align="center">
  <img src="docs/img/melhores-conteudos.webp" alt="Os 5 stories que mais venderam, com as capas em ordem: Últimas vagas do mês, com 4 vendas, vem primeiro" width="100%">
</p>

Os cinco melhores reels, posts e stories, com as capas. A ordem pode ser por **vendas, leads, cliques ou alcance**, e trocar de uma para outra mostra que o mais visto pode não ter vendido nada. Se só dois conteúdos venderam, aparecem dois: a lista não é completada com quem ficou em zero.

### 3. O que replicar

<p align="center">
  <img src="docs/img/o-que-replicar.webp" alt="Decisão para cada reel: dois para replicar e um para testar de novo, cada um comparado com a média, com o que fazer e a meta" width="100%">
</p>

Cada conteúdo recebe uma decisão, o motivo, o que fazer e a meta. A marca branca na barra é a média do formato. No fim da página ficam os temas, ganchos e chamadas que mais trazem leads e a tabela com todos os números.

### 4. De onde vem a venda

<p align="center">
  <img src="docs/img/de-onde-vem-a-venda.webp" alt="Mapa que liga stories, reels e posts ao link, ao direct e à bio, e depois à compra. Nos stories, a orientação é ampliar o link, manter o direct e rever a bio" width="100%">
</p>

O mapa liga o formato que a pessoa viu ao caminho que ela usou: **link do story, direct ou bio**. A faixa laranja é quem comprou. Cada caminho recebe uma orientação, e a página entrega links prontos para copiar, um para cada conteúdo.

### 5. Plano do time

<p align="center">
  <img src="docs/img/plano-do-time.webp" alt="Três ações feitas: uma bateu a meta, com 4 vendas de 11 leads contra 3 antes; uma não bateu; e uma ainda tem poucos dados" width="100%">
</p>

O botão **Vamos fazer** leva uma sugestão para o quadro, que tem três colunas: A fazer, Fazendo e Feitas. O número daquele dia fica guardado. Depois de feita, o dashboard compara o antes com o depois e responde: **bateu a meta**, **não bateu a meta** ou **ainda há poucos dados**.

---

## Apresentar ao time

<p align="center">
  <img src="docs/img/apresentacao.webp" alt="Quatro dos seis slides: o resultado do período, os melhores stories, o que replicar e evitar, e o que cada área faz agora" width="100%">
</p>

O botão **Apresentar ao time**, em Melhores conteúdos, transforma o período em seis slides. O último separa as ações por área: social media, copy, e perfil e páginas. Dá para escolher as ações ali mesmo, durante a reunião.

---

## Como o dashboard decide

<p align="center">
  <img src="docs/img/decisao.webp" alt="O caminho de um reel: 7 leads e nenhuma venda; 2,1 vezes a média de leads; decisão de testar de novo, mantendo o conteúdo e revendo a conversa e a oferta; meta de 1 venda entre os próximos 7 leads" width="100%">
</p>

Reels são comparados só com reels, posts com posts e stories com stories.

**Para cada conteúdo**, a régua é a média de leads a cada mil de alcance daquele formato no período:

| Decisão | Regra |
|---|---|
| ✓ **Replicar** | Pelo menos 1,5 vez a média de leads e ao menos 1 venda |
| ✕ **Evitar** | Metade da média de leads ou menos e nenhuma venda |
| ↻ **Testar de novo** | Todo o resto, inclusive quando o alcance foi pequeno demais para concluir |

**Para cada caminho**, a régua é quantos leads compram, contra os outros caminhos do mesmo formato:

| Orientação | Regra |
|---|---|
| ↑ **Ampliar** | Vende pelo menos 1,25 vez o que os outros caminhos vendem |
| = **Manter** | Vende perto dos outros, ou é o único caminho do formato |
| ! **Rever** | Os outros caminhos vendem pelo menos 1,25 vez o que ele vende |
| … **Aguardar** | Ainda são poucos leads para concluir |

**Para cada ação feita**, a régua é a meta guardada no dia da decisão. Quando ela depende de vendas ou de um conteúdo novo, há uma espera de 7 dias antes de dizer que não bateu, porque quem chegou por último ainda pode comprar.

Os limites são escolhas deste projeto, não uma regra de mercado, e podem ser ajustados.

---

## Como a venda é rastreada

<p align="center">
  <img src="docs/img/rastreio.webp" alt="O link com código do story 13; o toque é contado sem guardar nada sobre a pessoa; o código vai junto para a página de pagamento; e o dash compara link, direct e bio" width="100%">
</p>

Cada conteúdo tem um link com código, como `/ir/s13-link`: **s** de story, **13** é o número do conteúdo e **link** é o caminho. Quem toca nele vai direto para a página de pagamento, que recebe:

| O que vai no link | Exemplo | Para que serve |
|---|---|---|
| `sck` | `s13-link` | Código de origem que plataformas como a Hotmart devolvem com a venda |
| `utm_source` | `instagram` | De qual rede a pessoa veio |
| `utm_medium` | `stories` | De qual formato |
| `utm_content` | `s13-link` | De qual conteúdo e caminho |

**E se a pessoa passou por dois conteúdos?** A venda é do último lead que ela fez antes de comprar. É uma regra só, usada em todas as telas, para nenhuma venda ser contada duas vezes.

---

## Palavras usadas aqui

| Palavra | O que significa |
|---|---|
| **Funil** | O caminho da pessoa, de ver um conteúdo até comprar. A cada etapa, menos gente continua |
| **Alcance** | Quantas pessoas viram o conteúdo |
| **Lead** | Quem demonstrou interesse e pode ser contatado |
| **Gancho** | O começo do conteúdo, que faz a pessoa parar para ver |
| **Chamada** | O pedido de ação, como "comente a palavra" ou "toque no link" |
| **Direct** | A conversa por mensagem dentro do Instagram |
| **UTM** | Etiqueta no fim de um link que diz de onde a pessoa veio |

---

## Decisões principais

| Decisão | Por quê |
|---|---|
| Venda acima de alcance | O conteúdo mais visto nem sempre é o que vende |
| Taxa no lugar do total | Dez leads em mil pessoas valem mais do que dez em vinte mil |
| Toda ação tem meta | Sem meta, não dá para saber se funcionou |
| A meta é calculada no servidor | A tela envia só qual ação foi escolhida, então ninguém guarda uma meta inventada |
| A decisão guarda uma cópia dos números | A sugestão muda com o período. O que o time combinou, não |
| Código errado no link não barra a pessoa | Ela chega à página de pagamento do mesmo jeito, só que sem origem |
| Sugestões só para o que é do Instagram | Conteúdo, mensagens, perfil e páginas, sem depender de anúncio pago |
| SQL direto, sem gerador de consultas | A conta fica em arquivos comentados, fáceis de conferir |
| Dados de exemplo em um espaço separado do banco | O inventado nunca se mistura com o real |
| Tela sem framework | São poucas páginas. Um framework seria peso a mais |

---

## Problemas que deram trabalho

| Problema | Solução |
|---|---|
| **A mesma venda contada em dois conteúdos** | Quem passou por dois conteúdos somava duas vendas. Agora existe uma regra única no banco, com testes só para ela |
| **Dizer "não bateu" cedo demais** | O time abandonaria uma ideia boa. O dashboard espera ter dados suficientes e mostra quanto falta |
| **Clique que não era de pessoa** | Alguns aplicativos abrem o link para montar a prévia da mensagem. Os que se identificam não são contados |
| **O Instagram não informa seguidores por reel** | Estimativa: os seguidores do dia que não vieram de posts e stories são divididos entre os reels conforme o alcance. Aparece como estimativa e não entra na decisão |
| **Diagnóstico apontava a causa errada** | Os sinais seguem a ordem em que a pessoa vive o conteúdo. Se ela saiu nos 3 primeiros segundos, o problema é o começo, não a falta de compartilhamento |
| **Conversão distorcida em períodos curtos** | Parte das vendas é de quem chegou antes do período. A tela avisa quando há menos de 14 dias |

---

## Como foi feito

### Tecnologias

| Parte | Linguagem ou ferramenta | Papel no projeto |
|---|---|---|
| **Servidor** | Java 21 e Spring Boot 4.2 | Recebe os pedidos da tela, aplica as regras e devolve os dados em JSON |
| **Banco de dados** | PostgreSQL 18 | Guarda os totais do dia, os conteúdos, os passos de cada pessoa, os cliques e as ações do time |
| **Consultas** | SQL, com o `JdbcClient` do Spring | Calcula o funil, os conteúdos e os caminhos |
| **Versões do banco** | Flyway | Cria as tabelas e registra cada mudança em um arquivo numerado |
| **Telas** | HTML, CSS e JavaScript | Montam as páginas, o mapa e a apresentação, sem framework |
| **Gráficos** | Chart.js 4.6 | Mostra o dia a dia e compara os formatos. O arquivo fica no projeto, sem depender de outro site |
| **Ambiente** | Docker Compose | Liga o banco com um comando, sem instalá-lo no computador |
| **Testes** | JUnit, AssertJ e MockMvc | Conferem as contas, as regras e as respostas da API |

### Caminho dos dados

```mermaid
flowchart LR
    T[Telas<br>HTML, CSS e JS] -- período e escolhas --> A[API<br>Java]
    A -- SQL --> B[(PostgreSQL)]
    B -- resultados --> A
    A -- JSON --> T
    L[Link com código<br>/ir/s13-link] -- toque --> A
    A -- leva com código e UTMs --> P[Página de<br>pagamento]
    style T fill:#0f4c81,stroke:#0f4c81,color:#ffffff
    style A fill:#b8430f,stroke:#b8430f,color:#ffffff
    style B fill:#4c1fb8,stroke:#4c1fb8,color:#ffffff
    style L fill:#b02848,stroke:#b02848,color:#ffffff
    style P fill:#0d6b63,stroke:#0d6b63,color:#ffffff
```

<details>
<summary><strong>Endereços da API</strong></summary>

| Endereço | O que faz |
|---|---|
| `GET /api/funil?inicio=&fim=&origem=` | Volume e conversão das seis etapas. `origem` é opcional |
| `GET /api/dias?inicio=&fim=&origem=` | Alcance, leads e vendas de cada dia |
| `GET /api/top?inicio=&fim=&ordem=` | Os cinco melhores de cada formato. `ordem` aceita `vendas`, `leads`, `cliques` ou `alcance` |
| `GET /api/conteudos?inicio=&fim=&formato=` | Decisão, motivo, ação e meta. `formato` aceita `reels`, `post` ou `stories` |
| `GET /api/caminhos?inicio=&fim=` | Leads, vendas e orientação de cada caminho |
| `GET /api/links?inicio=&fim=` | O link com código de cada conteúdo |
| `GET /api/plano?inicio=&fim=` | As sugestões de cada área |
| `GET /api/acoes` | As ações escolhidas pelo time, com o resultado |
| `POST /api/acoes` | Guarda uma ação escolhida |
| `PATCH /api/acoes/{id}` | Muda a ação de coluna ou informa o conteúdo que saiu dela |
| `GET /api/filtros` | Formatos e datas que existem no banco |
| `GET /ir/{codigo}` | Conta o toque e leva à página de pagamento |

</details>

O topo e o fundo do funil ficam em tabelas diferentes. O Instagram informa alcance, visitas e cliques só como total. A partir do lead, cada pessoa tem um código, e nunca o nome.

### Pastas

```
funil-instagram-dash/
├── docs/img/                      → imagens deste README
└── servidor/
    ├── compose.yaml               → liga o PostgreSQL no Docker
    ├── pom.xml                    → bibliotecas do projeto
    └── src/
        ├── main/java/.../funil/       → etapas, dia a dia e filtros
        ├── main/java/.../conteudos/   → decisões, cinco melhores e sugestões
        ├── main/java/.../caminhos/    → caminhos da venda e links com código
        ├── main/java/.../acoes/       → plano do time e conferência da meta
        ├── main/resources/
        │   ├── db/migration/      → criação das tabelas, em ordem
        │   ├── db/exemplo/        → dados inventados
        │   ├── sql/               → consultas comentadas
        │   └── static/            → as cinco telas e a apresentação
        └── test/java/             → testes
```

---

## Qualidade e limites

- **Testes:** 54 no total. Cobrem os números, os filtros, as entradas inválidas, as regras de decisão, os links, o crédito da venda e a conferência das metas.
- **Segurança:** os filtros entram no SQL como parâmetros, nunca colados no texto. O link com código só leva ao destino configurado no servidor. Servidor e banco só aceitam acesso do próprio computador.
- **Privacidade:** as pessoas são registradas por código, sem nome nem telefone. O toque no link guarda só o conteúdo, o caminho e a hora.
- **Telas:** testadas em 390, 768, 900 e 1100 px de largura, sem rolagem lateral na página.

**O que considerar ao ler os números**

- O projeto é uma demonstração com dados de exemplo. Ele não se conecta a uma conta do Instagram nem recebe avisos de compra de uma plataforma de pagamento.
- O alcance é a soma dos dias: quem viu em dois dias conta duas vezes.
- A simulação de vendas supõe que as outras etapas continuam iguais.
- Comparar antes e depois é uma pista, não uma prova: outras coisas também podem ter influenciado.

---

## Rodar e manter

Precisa de **Java 21** e **Docker**. O Maven vem junto com o projeto.

```bash
cd servidor
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=exemplo
```

Depois, abra `http://localhost:8080`. Sem a parte `-Dspring-boot.run.profiles=exemplo`, o servidor usa as tabelas oficiais, que começam vazias.

Para rodar os testes, com o banco ligado: `./mvnw test`.

| Quero… | Onde mexer |
|---|---|
| Mudar quando um conteúdo vira "replicar" ou "evitar" | Limites no topo do `AnalisadorDeConteudos.java` |
| Mudar quando um caminho vira "ampliar" ou "rever" | Limites no topo do `AnalisadorDeCaminhos.java` |
| Mudar a espera antes de "não bateu a meta" | `DIAS_DE_ESPERA`, no `AvaliadorDeAcoes.java` |
| Definir a página de pagamento dos links | `rastreamento.destino`, no `application.properties` |
| Mudar o cálculo do funil | `sql/funil.sql` |
| Mudar uma tabela | Criar um novo arquivo em `db/migration`, como `V7__...sql`. Os já aplicados não são editados |
| Mudar uma cor | Variáveis no `:root` do `estilo.css` |
| Trocar os dados de exemplo | `db/exemplo/R__dados_de_exemplo.sql` |

---

## Ferramentas e autoria

**Como foi feito:** projeto dirigido por Ítalo Neves e construído em conjunto com o Claude Code, no desenho, no código e na documentação.

**Ferramentas:** Claude Code · IntelliJ IDEA · Docker · Git e GitHub.

**Autoria:** Ítalo Neves · [GitHub](https://github.com/italonevees) · [LinkedIn](https://www.linkedin.com/in/%C3%ADtalo-neves-447ba0246/) · [Instagram](https://www.instagram.com/italo.nevees/)

O Chart.js é distribuído com licença MIT.
