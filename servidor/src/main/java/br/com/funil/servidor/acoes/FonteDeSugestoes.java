package br.com.funil.servidor.acoes;

import java.time.LocalDate;
import java.util.List;

/** Quem recomenda ações. O acompanhamento consulta todas as fontes sem precisar conhecer cada uma. */
public interface FonteDeSugestoes {

	List<Sugestao> sugestoes(LocalDate inicio, LocalDate fim);

}
