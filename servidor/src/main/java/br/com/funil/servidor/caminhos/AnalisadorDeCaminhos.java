package br.com.funil.servidor.caminhos;

import java.util.List;
import java.util.Locale;
import java.util.Map;

import br.com.funil.servidor.acoes.Medida;
import br.com.funil.servidor.acoes.Sugestao;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.Destaque;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.Resultado;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.Rota;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.Situacao;

/**
 * Diz quais caminhos ampliar e quais rever, pela parte dos leads que compra.
 * Cada caminho é comparado só com os outros caminhos do MESMO formato.
 */
final class AnalisadorDeCaminhos {

	/** Com menos do que isso, uma venda a mais ou a menos muda tudo. */
	static final double MINIMO_DE_VENDAS_ESPERADAS = 2;
	/** Só conta como diferença estar 25% acima ou abaixo dos outros caminhos. */
	static final double DIFERENCA_QUE_IMPORTA = 1.25;

	private static final Locale BRASIL = Locale.of("pt", "BR");
	private static final Map<String, String> PLURAL = Map.of("reels", "reels", "post", "posts", "stories", "stories");

	private AnalisadorDeCaminhos() {
	}

	static PainelDeCaminhos analisar(List<Resultado> resultados, List<Destaque> destaques) {
		long leads = resultados.stream().mapToLong(Resultado::leads).sum();
		long vendas = resultados.stream().mapToLong(Resultado::vendas).sum();
		var semOrigem = resultados.stream().filter(r -> r.caminho() == null).toList();

		var rotas = resultados.stream()
				.filter(r -> r.caminho() != null)
				.map(r -> analisarUm(r, doFormato(resultados, r.formato()), destaques.stream()
						.filter(d -> d.formato().equals(r.formato()) && d.caminho().equals(r.caminho())).toList()))
				.toList();
		return new PainelDeCaminhos(leads, vendas, semOrigem.stream().mapToLong(Resultado::leads).sum(),
				semOrigem.stream().mapToLong(Resultado::vendas).sum(), rotas);
	}

	/** A soma de todos os caminhos do formato, inclusive os leads sem origem. */
	private static Resultado doFormato(List<Resultado> resultados, String formato) {
		var iguais = resultados.stream().filter(r -> r.formato().equals(formato)).toList();
		return new Resultado(formato, null, iguais.stream().mapToLong(Resultado::leads).sum(),
				iguais.stream().mapToLong(Resultado::vendas).sum());
	}

	private static Rota analisarUm(Resultado r, Resultado total, List<Destaque> destaques) {
		double taxa = (double) r.vendas() / r.leads();
		double media = (double) total.vendas() / total.leads();
		long outrosLeads = total.leads() - r.leads();
		double outros = outrosLeads == 0 ? taxa : (double) (total.vendas() - r.vendas()) / outrosLeads;
		double esperadas = media * r.leads();
		var caminho = Caminho.deTexto(r.caminho()).orElseThrow();
		String formato = PLURAL.getOrDefault(r.formato(), r.formato());

		if (esperadas < MINIMO_DE_VENDAS_ESPERADAS) {
			String meta = media == 0 ? "Chegar à primeira venda."
					: "Chegar a %d leads por este caminho.".formatted(paraCima(MINIMO_DE_VENDAS_ESPERADAS / media));
			return rota(r, taxa, Situacao.AGUARDAR, "Ainda são poucos leads para concluir.",
					"Continuar usando antes de decidir.", meta, destaques, null);
		}

		String comparacao = outrosLeads == 0 ? "É o único caminho usado nos %s.".formatted(formato)
				: "De cada 100 leads, %d compram. Nos outros caminhos dos %s, %d."
						.formatted(Math.round(100 * taxa), formato, Math.round(100 * outros));
		if (outrosLeads > 0 && taxa >= outros * DIFERENCA_QUE_IMPORTA) {
			String acao = switch (caminho) {
				case LINK -> "Colocar o link com código em mais %s.";
				case DIRECT -> "Usar chamada por palavra-chave em mais %s.";
				case BIO -> "Chamar para o link da bio em mais %s.";
			};
			return rota(r, taxa, Situacao.AMPLIAR, comparacao, acao.formatted(formato), meta(r.vendas(), r.leads()),
					destaques, medida(r, Medida.SOCIAL_MEDIA, r.vendas()));
		}
		if (outrosLeads > 0 && taxa <= outros / DIFERENCA_QUE_IMPORTA) {
			String acao = switch (caminho) {
				case LINK -> "Rever a página para onde o link leva: ela cumpre o que o conteúdo prometeu?";
				case DIRECT -> "Rever as mensagens e a oferta enviadas no direct.";
				case BIO -> "Rever a frase da bio e a página do link.";
			};
			long metaDeVendas = paraCima(outros * r.leads());
			return rota(r, taxa, Situacao.REVER, comparacao, acao, meta(metaDeVendas, r.leads()), destaques,
					medida(r, caminho == Caminho.DIRECT ? Medida.COPY : Medida.PERFIL_E_PAGINAS, metaDeVendas));
		}
		return rota(r, taxa, Situacao.MANTER, comparacao, "Manter e mudar uma coisa por vez.",
				meta(r.vendas(), r.leads()), destaques, null);
	}

	private static Rota rota(Resultado r, double taxa, Situacao situacao, String motivo, String acao, String meta,
			List<Destaque> destaques, Medida medida) {
		var sugestao = medida == null ? null
				: new Sugestao(situacao == Situacao.REVER
						? "Para quem vem dos %s: %s".formatted(PLURAL.get(r.formato()), acao.replaceFirst("Rever", "rever"))
						: acao, motivo, meta, medida);
		return new Rota(r.formato(), r.caminho(), r.leads(), r.vendas(), 100 * taxa, situacao, motivo, acao, meta,
				destaques, sugestao);
	}

	private static Medida medida(Resultado r, String area, long metaDeVendas) {
		return Medida.vendasDoCaminho(area, r.formato(), r.caminho(), r.vendas(), r.leads(), metaDeVendas);
	}

	private static String meta(long vendas, long leads) {
		return String.format(BRASIL, "Pelo menos %s nos próximos %,d leads.",
				vendas == 1 ? "1 venda" : vendas + " vendas", leads);
	}

	private static long paraCima(double valor) {
		return (long) Math.ceil(valor - 1e-9);
	}

}
