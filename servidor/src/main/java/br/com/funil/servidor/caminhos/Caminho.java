package br.com.funil.servidor.caminhos;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Por onde a pessoa sai do conteúdo e chega à compra. */
enum Caminho {

	LINK, DIRECT, BIO;

	String texto() {
		return name().toLowerCase(Locale.ROOT);
	}

	static Optional<Caminho> deTexto(String texto) {
		return Arrays.stream(values()).filter(c -> c.texto().equals(texto)).findFirst();
	}

	/** Só o story tem link clicável no próprio conteúdo. Em reels e posts, "link" quer dizer "link na bio". */
	static Caminho de(String formato, String chamada) {
		if (chamada.equals("palavra-chave")) {
			return DIRECT;
		}
		return formato.equals("stories") && chamada.equals("link") ? LINK : BIO;
	}

}
