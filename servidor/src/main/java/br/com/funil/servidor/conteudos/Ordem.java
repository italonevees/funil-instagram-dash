package br.com.funil.servidor.conteudos;

import java.util.Arrays;
import java.util.Optional;
import java.util.function.Function;

/** Por qual número o Top 5 é ordenado. */
public enum Ordem {

	VENDAS(ResultadoDoConteudo::vendas),
	LEADS(ResultadoDoConteudo::leads),
	CLIQUES(ResultadoDoConteudo::toquesLink),
	ALCANCE(ResultadoDoConteudo::alcance);

	private final Function<ResultadoDoConteudo, Long> medida;

	Ordem(Function<ResultadoDoConteudo, Long> medida) {
		this.medida = medida;
	}

	/** Nulo quando o Instagram não informa este número para o formato. */
	Long valor(ResultadoDoConteudo resultado) {
		return medida.apply(resultado);
	}

	static Optional<Ordem> deTexto(String texto) {
		return Arrays.stream(values()).filter(o -> o.name().equalsIgnoreCase(texto)).findFirst();
	}

}
