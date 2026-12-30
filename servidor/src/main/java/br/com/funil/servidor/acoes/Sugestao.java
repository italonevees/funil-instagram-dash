package br.com.funil.servidor.acoes;

/** Uma ação que o dash recomenda: o que fazer, por quê, a meta e como conferi-la. */
public record Sugestao(String fazer, String porque, String meta, Medida medida) {
}
