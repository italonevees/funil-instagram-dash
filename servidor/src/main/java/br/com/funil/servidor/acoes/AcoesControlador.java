package br.com.funil.servidor.acoes;

import java.time.LocalDate;
import java.util.List;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.funil.servidor.acoes.Resultado.Estado;
import br.com.funil.servidor.funil.FunilRepositorio;

/** O que o time decidiu fazer e o que aconteceu depois. */
@RestController
public class AcoesControlador {

	private final AcoesRepositorio repositorio;
	private final FunilRepositorio funil;
	private final List<FonteDeSugestoes> fontes;

	AcoesControlador(AcoesRepositorio repositorio, FunilRepositorio funil, List<FonteDeSugestoes> fontes) {
		this.repositorio = repositorio;
		this.funil = funil;
		this.fontes = fontes;
	}

	/**
	 * @param emAberto verdadeiro enquanto a ação não tem resultado final: a mesma sugestão não pode entrar de novo
	 * @param opcoes os conteúdos que podem ter saído desta ação, quando ela precisa de um
	 * @param resultado nulo enquanto a ação não foi feita
	 */
	public record Acompanhamento(long id, String chave, String area, String fazer, String porque, String meta,
			Situacao situacao, LocalDate criadaEm, LocalDate feitaEm, boolean emAberto, boolean precisaDeConteudo,
			String conteudo, List<AcoesRepositorio.Opcao> opcoes, Resultado resultado) {
	}

	public record Pedido(String chave, LocalDate inicio, LocalDate fim) {
	}

	public record Mudanca(Situacao situacao, Long conteudo) {
	}

	@GetMapping("/api/acoes")
	public List<Acompanhamento> acoes() {
		LocalDate dadosAte = funil.periodoComDados().ultimoDia();
		return repositorio.todas().stream().map(a -> acompanhar(a, dadosAte)).toList();
	}

	/**
	 * O botão "Vamos fazer". A tela manda só a chave e o período; o texto e a meta são refeitos aqui.
	 * Assim ninguém consegue guardar uma meta que o sistema não calculou.
	 */
	@PostMapping("/api/acoes")
	@ResponseStatus(HttpStatus.CREATED)
	public void comecar(@RequestBody Pedido pedido) {
		if (pedido.chave() == null || pedido.inicio() == null || pedido.fim() == null
				|| pedido.inicio().isAfter(pedido.fim())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Pedido incompleto ou período inválido");
		}
		var sugestao = fontes.stream()
				.flatMap(f -> f.sugestoes(pedido.inicio(), pedido.fim()).stream())
				.filter(s -> s.medida().chave().equals(pedido.chave()))
				.findFirst()
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Sugestão não encontrada no período"));
		if (acoes().stream().noneMatch(a -> a.emAberto() && a.chave().equals(pedido.chave()))) {
			repositorio.guardar(sugestao);
		}
	}

	@PatchMapping("/api/acoes/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void mudar(@PathVariable long id, @RequestBody Mudanca mudanca) {
		var acao = repositorio.uma(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
		if (mudanca.situacao() == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta a situação");
		}
		if (mudanca.conteudo() != null && (!acao.medida().precisaDeConteudo() || repositorio.conteudosPossiveis(id)
				.stream().noneMatch(o -> o.id() == mudanca.conteudo()))) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Este conteúdo não pode ter saído desta ação");
		}
		try {
			repositorio.mudar(id, mudanca.situacao(), mudanca.conteudo());
		} catch (DuplicateKeyException erro) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Esta ação já está aberta");
		}
	}

	private Acompanhamento acompanhar(Acao a, LocalDate dadosAte) {
		var resultado = a.situacao() == Situacao.FEITA
				? AvaliadorDeAcoes.avaliar(a, repositorio.medir(a), dadosAte)
				: null;
		boolean precisa = a.medida().precisaDeConteudo();
		return new Acompanhamento(a.id(), a.chave(), a.area(), a.fazer(), a.porque(), a.meta(), a.situacao(),
				a.criadaEm(), a.feitaEm(), resultado == null || resultado.estado() == Estado.ACOMPANHANDO, precisa,
				a.tituloNovo(), precisa && a.conteudoNovo() == null ? repositorio.conteudosPossiveis(a.id()) : List.of(),
				resultado);
	}

}
