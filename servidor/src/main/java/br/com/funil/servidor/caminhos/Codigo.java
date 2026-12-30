package br.com.funil.servidor.caminhos;

import java.util.Optional;
import java.util.regex.Pattern;

/**
 * O código que viaja no link e volta com a venda. Exemplos: s12-link, r20-direct e bio.
 * É legível de propósito: dá para entender a origem olhando o relatório da plataforma de pagamento.
 *
 * @param conteudo nulo no link geral da bio, que não pertence a um conteúdo
 */
record Codigo(String formato, Long conteudo, Caminho caminho) {

	static final Codigo BIO = new Codigo(null, null, Caminho.BIO);

	private static final Pattern MODELO = Pattern.compile("([rps])(\\d{1,18})-(link|direct|bio)");

	String texto() {
		return conteudo == null ? caminho.texto() : formato.charAt(0) + "" + conteudo + "-" + caminho.texto();
	}

	static Optional<Codigo> deTexto(String texto) {
		if (texto.equals("bio")) {
			return Optional.of(BIO);
		}
		var partes = MODELO.matcher(texto);
		if (!partes.matches()) {
			return Optional.empty();
		}
		String formato = switch (partes.group(1)) {
			case "r" -> "reels";
			case "p" -> "post";
			default -> "stories";
		};
		return Caminho.deTexto(partes.group(3)).map(c -> new Codigo(formato, Long.valueOf(partes.group(2)), c));
	}

}
