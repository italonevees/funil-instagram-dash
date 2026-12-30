package br.com.funil.servidor.conteudos;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

/** Por qual número o Top 5 é ordenado. */
public enum Ordem {

	VENDAS(ResultadoDoConteudo::vendas),
	LEADS(ResultadoDoConteudo::leads),
	CLIQUES(ResultadoDoConteudo::cliques),
	ALCANCE(ResultadoDoConteudo::alcance);

	private final Function<ResultadoDoConteudo, Long> medida;

	Ordem(Function<ResultadoDoConteudo, Long> medida) {
		this.medida = medida;
	}

	/** Nulo quando não temos este número: o Instagram não informa e não há link com código. */
	Long valor(ResultadoDoConteudo resultado) {
		return medida.apply(resultado);
	}

	static Optional<Ordem> deTexto(String texto) {
		return Arrays.stream(values()).filter(o -> o.name().equalsIgnoreCase(texto)).findFirst();
	}

}
