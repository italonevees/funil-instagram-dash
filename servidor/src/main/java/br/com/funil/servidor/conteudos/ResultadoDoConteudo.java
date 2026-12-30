package br.com.funil.servidor.conteudos;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * O que um conteúdo rendeu, como veio do banco.
 * Os campos nulos são os que o Instagram não informa para aquele formato.
 * "cliques" são os toques informados pelo Instagram (stories) ou os contados pelos nossos links com código.
 */
public record ResultadoDoConteudo(long id, String titulo, String capa, String tema, String gancho, String chamada,
		LocalDate publicadoEm, long alcance, long compartilhamentos, Long salvamentos, Long visitasPerfil,
		Long seguidores, Long toquesLink, Long cliques, Long respostas, Long saidas, BigDecimal pulosPct, long leads, long vendas) {

	/** Quantos a cada 1.000 pessoas alcançadas. Permite comparar conteúdos de tamanhos diferentes. */
	double porMil(Long valor) {
		return valor == null || alcance == 0 ? 0 : 1000.0 * valor / alcance;
	}

}
