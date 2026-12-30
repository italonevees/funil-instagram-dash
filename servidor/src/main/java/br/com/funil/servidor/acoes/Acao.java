package br.com.funil.servidor.acoes;

import java.time.LocalDate;

/** Uma linha da tabela acoes. As datas estão no horário de São Paulo. */
record Acao(long id, String chave, String area, String fazer, String porque, String meta, Medida.Tipo medida,
		String formato, long antesParte, long antesTotal, long metaParte, long metaTotal, long metaVendas,
		Situacao situacao, Long conteudoNovo, String tituloNovo, LocalDate criadaEm, LocalDate feitaEm) {
}
