package br.com.funil.servidor.conteudos;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Function;
import java.util.function.ToDoubleFunction;

import br.com.funil.servidor.conteudos.PainelDeConteudos.Analise;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Cobertura;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Padrao;

/**
 * A ponte entre o número e a ação. Compara conteúdos do MESMO formato entre si.
 *
 * O critério principal é trazer leads que compram. Os outros números não mudam o veredito:
 * eles explicam o resultado e indicam o que mudar.
 */
final class AnalisadorDeConteudos {

	/** Abaixo disso, o alcance foi pequeno demais para tirar conclusão. */
	static final double MINIMO_DE_LEADS_ESPERADOS = 2;
	/** 50% acima do normal já é destaque; metade do normal ou menos é sinal ruim. */
	static final double MUITO_ACIMA = 1.5;
	static final double MUITO_ABAIXO = 0.5;
	/** Um sinal só vira explicação se estiver ao menos 25% pior que o normal. */
	static final double DIFERENCA_QUE_IMPORTA = 1.25;

	private static final Locale BRASIL = Locale.of("pt", "BR");

	private AnalisadorDeConteudos() {
	}

	static PainelDeConteudos analisar(String formato, List<ResultadoDoConteudo> resultados, Cobertura cobertura) {
		long alcance = resultados.stream().mapToLong(ResultadoDoConteudo::alcance).sum();
		long leads = resultados.stream().mapToLong(ResultadoDoConteudo::leads).sum();
		double normal = porMil(leads, alcance);

		var sinais = sinaisDe(formato, resultados);
		var analises = resultados.stream()
				.map(r -> analisarUm(r, normal, sinais))
				.sorted(Comparator.comparing(Analise::veredito)
						.thenComparing(a -> a.resultado().vendas(), Comparator.reverseOrder())
						.thenComparing(Analise::leadsPorMil, Comparator.reverseOrder()))
				.toList();
		return new PainelDeConteudos(formato, normal, analises, padroes(resultados), cobertura);
	}

	private static Analise analisarUm(ResultadoDoConteudo r, double normal, List<Sinal> sinais) {
		double taxa = porMil(r.leads(), r.alcance());
		double esperado = normal * r.alcance() / 1000;
		String meta = "Pelo menos %s com um alcance parecido.".formatted(leads(paraCima(esperado)));

		if (normal == 0) {
			return new Analise(r, taxa, Veredito.TESTAR, "Este formato ainda não trouxe leads identificados.",
					"Coloque uma palavra-chave própria em cada conteúdo, para saber de onde a pessoa veio.",
					"Identificar o primeiro lead.");
		}
		if (esperado < MINIMO_DE_LEADS_ESPERADOS) {
			return new Analise(r, taxa, Veredito.TESTAR,
					"Alcance de só %s: pouco para concluir.".formatted(inteiro(r.alcance())),
					"Publique de novo em outro dia ou horário antes de decidir.",
					"Alcance de pelo menos %s, para dar para comparar."
							.formatted(inteiro(paraCima(1000 * MINIMO_DE_LEADS_ESPERADOS / normal))));
		}

		double vezes = taxa / normal;
		if (vezes >= MUITO_ACIMA && r.vendas() > 0) {
			return new Analise(r, taxa, Veredito.REPLICAR,
					"Trouxe %s vezes o normal de leads e %s.".formatted(decimal(vezes), vendas(r.vendas())),
					"Faça outro com a mesma receita: %s, gancho de %s e %s. Mude só o assunto."
							.formatted(r.tema(), r.gancho(), chamada(r)),
					"Pelo menos %s e 1 venda, com um alcance parecido."
							.formatted(leads(paraCima(esperado * MUITO_ACIMA))));
		}
		if (vezes >= MUITO_ACIMA) {
			return new Analise(r, taxa, Veredito.TESTAR,
					"Trouxe %s vezes o normal de leads, mas nenhum comprou até agora.".formatted(decimal(vezes)),
					"Mantenha o conteúdo. Reveja a conversa e a oferta que vêm depois do lead.",
					"1 venda entre os próximos %s.".formatted(leads(r.leads())));
		}

		String ajuste = ajuste(r, sinais);
		if (vezes <= MUITO_ABAIXO && r.vendas() == 0) {
			String motivo = r.leads() == 0
					? "Alcance de %s e nenhum lead.".formatted(inteiro(r.alcance()))
					: "Trouxe só %s do normal de leads.".formatted(porcento(vezes));
			return new Analise(r, taxa, Veredito.EVITAR, motivo, "Não repita do jeito que está. " + ajuste,
					"Se refizer: " + meta.toLowerCase(BRASIL));
		}
		return new Analise(r, taxa, Veredito.TESTAR,
				"Trouxe %s do normal de leads e %s.".formatted(porcento(vezes), vendas(r.vendas())), ajuste, meta);
	}

	// ---------- Diagnóstico: qual sinal explica o resultado ----------

	/** Um número de apoio, o normal dele no formato e o que fazer quando está ruim. */
	private record Sinal(ToDoubleFunction<ResultadoDoConteudo> medida, boolean maiorEPior, double normal,
			String acao) {

		/** 1 = normal; 2 = duas vezes pior que o normal. */
		double quantoPior(ResultadoDoConteudo r) {
			double valor = medida.applyAsDouble(r);
			if (normal == 0) {
				return 1;
			}
			return maiorEPior ? valor / normal : normal / Math.max(valor, normal / 100);
		}
	}

	private static List<Sinal> sinaisDe(String formato, List<ResultadoDoConteudo> todos) {
		return switch (formato) {
			case "reels" -> List.of(
					sinal(todos, r -> r.pulosPct() == null ? 0 : r.pulosPct().doubleValue(), true,
							"Muita gente saiu nos 3 primeiros segundos: comece direto pelo problema ou pelo resultado."),
					sinal(todos, r -> r.porMil(r.compartilhamentos()), false,
							"Foi pouco compartilhado: traga uma ideia que a pessoa queira mandar para alguém."));
			case "stories" -> List.of(
					sinal(todos, r -> r.porMil(r.saidas()), true,
							"Muita gente saiu no meio: encurte e diga o assunto na primeira tela."),
					sinal(todos, r -> r.porMil(r.visitasPerfil()), false,
							"Levou pouca gente ao perfil: mostre com clareza o que você oferece."));
			default -> List.of(
					sinal(todos, r -> r.porMil(r.salvamentos()), false,
							"Foi pouco salvo: transforme em algo útil para guardar, como lista ou passo a passo."),
					sinal(todos, r -> r.porMil(r.visitasPerfil()), false,
							"Levou pouca gente ao perfil: mostre com clareza o que você oferece."));
		};
	}

	private static Sinal sinal(List<ResultadoDoConteudo> todos, ToDoubleFunction<ResultadoDoConteudo> medida,
			boolean maiorEPior, String acao) {
		return new Sinal(medida, maiorEPior, mediana(todos, medida), acao);
	}

	private static String ajuste(ResultadoDoConteudo r, List<Sinal> sinais) {
		var partes = new ArrayList<String>();
		// Os sinais estão na ordem em que a pessoa vive o conteúdo. Vale o primeiro que falhou:
		// se ela saiu no começo, não adianta discutir por que não compartilhou.
		sinais.stream()
				.filter(s -> s.quantoPior(r) >= DIFERENCA_QUE_IMPORTA)
				.findFirst()
				.ifPresent(s -> partes.add(s.acao()));
		if (r.chamada().equals("nenhuma")) {
			partes.add("Não tinha chamada: peça uma ação, como comentar uma palavra-chave.");
		}
		return partes.isEmpty() ? "Mude uma coisa por vez, começando pelo gancho." : String.join(" ", partes);
	}

	/** O valor do meio. Diferente da média, um único conteúdo fora da curva não o distorce. */
	static double mediana(List<ResultadoDoConteudo> todos, ToDoubleFunction<ResultadoDoConteudo> medida) {
		double[] v = todos.stream().mapToDouble(medida).sorted().toArray();
		if (v.length == 0) {
			return 0;
		}
		int meio = v.length / 2;
		return v.length % 2 == 1 ? v[meio] : (v[meio - 1] + v[meio]) / 2;
	}

	// ---------- Padrões: o que os bons têm em comum ----------

	private static List<Padrao> padroes(List<ResultadoDoConteudo> resultados) {
		var padroes = new ArrayList<Padrao>();
		padroes.addAll(agrupar("tema", resultados, ResultadoDoConteudo::tema));
		padroes.addAll(agrupar("gancho", resultados, ResultadoDoConteudo::gancho));
		padroes.addAll(agrupar("chamada", resultados, ResultadoDoConteudo::chamada));
		return padroes;
	}

	private static List<Padrao> agrupar(String dimensao, List<ResultadoDoConteudo> resultados,
			Function<ResultadoDoConteudo, String> campo) {
		Map<String, List<ResultadoDoConteudo>> grupos = new LinkedHashMap<>();
		resultados.forEach(r -> grupos.computeIfAbsent(campo.apply(r), k -> new ArrayList<>()).add(r));
		return grupos.entrySet().stream().map(g -> {
			long alcance = g.getValue().stream().mapToLong(ResultadoDoConteudo::alcance).sum();
			long leads = g.getValue().stream().mapToLong(ResultadoDoConteudo::leads).sum();
			long vendas = g.getValue().stream().mapToLong(ResultadoDoConteudo::vendas).sum();
			return new Padrao(dimensao, g.getKey(), g.getValue().size(), alcance, leads, vendas, porMil(leads, alcance));
		}).sorted(Comparator.comparingDouble(Padrao::leadsPorMil).reversed()).toList();
	}

	// ---------- Texto ----------

	private static double porMil(long valor, long alcance) {
		return alcance == 0 ? 0 : 1000.0 * valor / alcance;
	}

	/** Arredonda para cima, ignorando sobras minúsculas da conta com casas decimais. */
	private static long paraCima(double valor) {
		return (long) Math.ceil(valor - 1e-9);
	}

	private static String leads(long quantidade) {
		return quantidade == 1 ? "1 lead" : inteiro(quantidade) + " leads";
	}

	private static String decimal(double valor) {
		return String.format(BRASIL, "%.1f", valor);
	}

	private static String inteiro(long valor) {
		return String.format(BRASIL, "%,d", valor);
	}

	private static String porcento(double vezes) {
		return Math.round(vezes * 100) + "%";
	}

	private static String vendas(long quantidade) {
		return switch ((int) quantidade) {
			case 0 -> "nenhuma venda";
			case 1 -> "1 venda";
			default -> quantidade + " vendas";
		};
	}

	private static String chamada(ResultadoDoConteudo r) {
		return r.chamada().equals("nenhuma") ? "sem chamada" : "chamada por " + r.chamada();
	}

}
