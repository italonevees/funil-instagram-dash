package br.com.funil.servidor.funil;

import java.time.LocalDate;

/** O que aconteceu em um dia, para o gráfico "dia a dia". */
public record DiaDoFunil(LocalDate dia, long alcance, long leads, long vendas) {
}
