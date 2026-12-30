package br.com.funil.servidor.funil;

import java.math.BigDecimal;

/**
 * Uma linha do funil, no formato que a API devolve.
 * conversaoPct é nula na primeira etapa, porque não existe etapa anterior.
 */
public record EtapaDoFunil(int ordem, String etapa, String nome, long volume, BigDecimal conversaoPct) {
}
