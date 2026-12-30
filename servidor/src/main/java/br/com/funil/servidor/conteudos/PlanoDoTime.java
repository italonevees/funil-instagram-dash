package br.com.funil.servidor.conteudos;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import br.com.funil.servidor.acoes.Medida;
import br.com.funil.servidor.acoes.Sugestao;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Analise;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Padrao;
import br.com.funil.servidor.funil.EtapaDoFunil;

/**
 * Quem faz o quê agora. Divide as ações entre as áreas que cuidam do Instagram.
 * Toda ação nasce de um número do período. Sem número que a sustente, ela não aparece.
 */
public record PlanoDoTime(List<Area> areas) {

	/** Ponto de partida para a meta do perfil e da página: melhorar 20% o que existe hoje. */
	static final double MELHORA_ESPERADA = 1.2;
	/** Um gancho usado uma única vez pode ter dado certo por acaso. */
	static final int MINIMO_DE_CONTEUDOS = 2;

	private static final Map<String, String> NOS = Map.of("reels", "Nos reels", "post", "Nos posts", "stories", "Nos stories");

	public record Area(String nome, List<Sugestao> acoes) {
	}

	static PlanoDoTime montar(List<PainelDeConteudos> paineis, List<EtapaDoFunil> funil) {
		return new PlanoDoTime(List.of(
				new Area(Medida.SOCIAL_MEDIA, socialMedia(paineis)),
				new Area(Medida.COPY, copy(paineis)),
				new Area(Medida.PERFIL_E_PAGINAS, perfilEPaginas(funil))));
	}

	/** O melhor conteúdo para replicar de cada formato, começando por quem mais vendeu. */
	private static List<Sugestao> socialMedia(List<PainelDeConteudos> paineis) {
		return paineis.stream()
				.flatMap(p -> p.conteudos().stream()
						.filter(a -> a.veredito() == Veredito.REPLICAR)
						.findFirst().stream()) // o painel já vem do melhor para o pior
				.sorted(Comparator.comparing((Analise a) -> a.resultado().vendas()).reversed())
				.map(Analise::sugestao)
				.toList();
	}

	private static List<Sugestao> copy(List<PainelDeConteudos> paineis) {
		return Stream.of(melhorGancho(paineis), semChamada(paineis), interesseSemVenda(paineis))
				.flatMap(Optional::stream)
				.toList();
	}

	/** No formato que mais vende, o gancho que mais traz leads. */
	private static Optional<Sugestao> melhorGancho(List<PainelDeConteudos> paineis) {
		return paineis.stream()
				.filter(p -> vendas(p) > 0)
				.max(Comparator.comparingLong(PlanoDoTime::vendas))
				.flatMap(p -> p.padroes().stream()
						.filter(g -> g.dimensao().equals("gancho") && g.conteudos() >= MINIMO_DE_CONTEUDOS)
						.filter(g -> g.leadsPorMil() > p.leadsPorMilNormal())
						.max(Comparator.comparingDouble(Padrao::leadsPorMil))
						.map(g -> {
							double alcanceMedio = p.conteudos().stream()
									.mapToLong(a -> a.resultado().alcance()).average().orElse(0);
							long meta = (long) Math.ceil(g.leadsPorMil() * alcanceMedio / 1000 - 1e-9);
							return new Sugestao(
									"%s, começar com gancho de %s.".formatted(NOS.get(p.formato()), g.valor()),
									"Em proporção ao alcance, foi o gancho que mais trouxe leads: %d em %d conteúdos.".formatted(g.leads(), g.conteudos()),
									"Pelo menos %s por %s, com um alcance parecido.".formatted(leads(meta),
											AnalisadorDeConteudos.UM.get(p.formato())),
									Medida.conteudoNovo("gancho-" + p.formato() + "-" + g.valor(), Medida.COPY, p.formato(), null,
											Math.round((double) g.leads() / g.conteudos()), g.alcance() / g.conteudos(), meta, 0));
						}));
	}

	private static Optional<Sugestao> semChamada(List<PainelDeConteudos> paineis) {
		var todos = paineis.stream().flatMap(p -> p.conteudos().stream()).map(Analise::resultado).toList();
		var mudos = todos.stream()
				.filter(r -> r.chamada().equals("nenhuma")).toList();
		if (mudos.isEmpty()) {
			return Optional.empty();
		}
		long leads = mudos.stream().mapToLong(ResultadoDoConteudo::leads).sum();
		long vendas = mudos.stream().mapToLong(ResultadoDoConteudo::vendas).sum();
		return Optional.of(new Sugestao("Terminar todo conteúdo com uma chamada: palavra-chave ou link.",
				"%s sem chamada e %s %s e %s.".formatted(
						mudos.size() == 1 ? "1 conteúdo saiu" : mudos.size() + " conteúdos saíram",
						mudos.size() == 1 ? "trouxe" : "trouxeram",
						leads == 0 ? "nenhum lead" : leads(leads),
						vendas == 0 ? "nenhuma venda" : vendas == 1 ? "1 venda" : vendas + " vendas"),
				"Nenhum sem chamada nos próximos 10 conteúdos.",
				Medida.chamadas(todos.size() - mudos.size(), todos.size())));
	}

	/** Trouxe muita gente interessada e ninguém comprou: o que falhou veio depois do conteúdo. */
	private static Optional<Sugestao> interesseSemVenda(List<PainelDeConteudos> paineis) {
		return paineis.stream()
				.flatMap(p -> p.conteudos().stream().filter(a -> a.veredito() == Veredito.TESTAR
						&& a.resultado().vendas() == 0
						&& a.resultado().leads() >= AnalisadorDeConteudos.MINIMO_DE_LEADS_ESPERADOS
						&& a.leadsPorMil() >= AnalisadorDeConteudos.MUITO_ACIMA * p.leadsPorMilNormal()))
				.max(Comparator.comparingLong(a -> a.resultado().leads()))
				.map(Analise::sugestao);
	}

	private static List<Sugestao> perfilEPaginas(List<EtapaDoFunil> funil) {
		var acoes = new ArrayList<Sugestao>();
		conversao(funil, "clique_link").ifPresent(taxa -> acoes.add(new Sugestao(
				"Na bio, dizer em uma frase o que a pessoa ganha ao tocar no link.",
				"De cada 100 visitas ao perfil, %d viram clique no link.".formatted(Math.round(taxa)),
				"Chegar a %d cliques a cada 100 visitas, nas próximas 1.000 visitas.".formatted(metaDe(taxa)),
				Medida.cliquesDaBio(volume(funil, "clique_link"), volume(funil, "visita_perfil"), metaDe(taxa)))));
		conversao(funil, "lead").ifPresent(taxa -> acoes.add(new Sugestao(
				"Na página do link, deixar um só pedido principal, visível sem rolar.",
				"Para cada 100 cliques entram %d leads, já contando os que chegam por palavra-chave."
						.formatted(Math.round(taxa)),
				"Chegar a %d leads a cada 100 cliques, nos próximos 200 cliques.".formatted(metaDe(taxa)),
				Medida.leadsDaPagina(volume(funil, "lead"), volume(funil, "clique_link"), metaDe(taxa)))));
		return acoes;
	}

	/** Vazio quando não houve ninguém na etapa anterior, ou quando não há o que melhorar. */
	private static Optional<Double> conversao(List<EtapaDoFunil> funil, String etapa) {
		return funil.stream().filter(e -> e.etapa().equals(etapa)).map(EtapaDoFunil::conversaoPct)
				.filter(Objects::nonNull).map(BigDecimal::doubleValue)
				.filter(taxa -> taxa * MELHORA_ESPERADA <= 100).findFirst();
	}

	private static long volume(List<EtapaDoFunil> funil, String etapa) {
		return funil.stream().filter(e -> e.etapa().equals(etapa)).mapToLong(EtapaDoFunil::volume).sum();
	}

	private static long metaDe(double taxa) {
		return Math.max((long) Math.ceil(taxa * MELHORA_ESPERADA - 1e-9), 1);
	}

	private static long vendas(PainelDeConteudos painel) {
		return painel.conteudos().stream().mapToLong(a -> a.resultado().vendas()).sum();
	}

	private static String leads(long quantidade) {
		return quantidade == 1 ? "1 lead" : quantidade + " leads";
	}

}
