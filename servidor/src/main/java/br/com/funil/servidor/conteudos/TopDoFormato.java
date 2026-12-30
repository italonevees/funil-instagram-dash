package br.com.funil.servidor.conteudos;

import java.util.Comparator;
import java.util.List;

import br.com.funil.servidor.conteudos.PainelDeConteudos.Analise;

/**
 * Os melhores conteúdos de um formato.
 *
 * @param publicados   quantos foram publicados no período
 * @param comResultado quantos tiveram ao menos 1 no número escolhido
 * @param informado    falso quando o Instagram não informa esse número para o formato
 */
public record TopDoFormato(String formato, int publicados, int comResultado, boolean informado,
		List<Analise> melhores) {

	static final int TAMANHO = 5;

	/** Só entra quem teve resultado: completar a lista com zeros faria parecer que deram certo. */
	static TopDoFormato montar(PainelDeConteudos painel, Ordem ordem) {
		var todos = painel.conteudos();
		var comResultado = todos.stream()
				.filter(a -> ordem.valor(a.resultado()) != null && ordem.valor(a.resultado()) > 0)
				// Empate: vence quem vendeu mais, depois quem trouxe mais leads e, por fim, quem alcançou mais.
				.sorted(Comparator.comparing((Analise a) -> ordem.valor(a.resultado()))
						.thenComparing(a -> a.resultado().vendas())
						.thenComparing(a -> a.resultado().leads())
						.thenComparing(a -> a.resultado().alcance())
						.reversed())
				.toList();
		boolean informado = todos.isEmpty() || todos.stream().anyMatch(a -> ordem.valor(a.resultado()) != null);
		return new TopDoFormato(painel.formato(), todos.size(), comResultado.size(), informado,
				comResultado.stream().limit(TAMANHO).toList());
	}

}
