package br.com.funil.servidor.funil;

import java.time.LocalDate;
import java.util.List;

/**
 * O que a tela precisa para montar os filtros.
 * As datas são nulas enquanto não houver dados.
 */
public record OpcoesDeFiltro(List<String> origens, LocalDate primeiroDia, LocalDate ultimoDia, boolean dadosDeExemplo) {
}
