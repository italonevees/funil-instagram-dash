package br.com.funil.servidor.conteudos;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.com.funil.servidor.acoes.FonteDeSugestoes;
import br.com.funil.servidor.acoes.Sugestao;
import br.com.funil.servidor.conteudos.PainelDeConteudos.Analise;
import br.com.funil.servidor.funil.FunilRepositorio;

@RestController
public class ConteudosControlador implements FonteDeSugestoes {

	private static final List<String> FORMATOS = List.of("reels", "post", "stories");

	private final ConteudosRepositorio repositorio;
	private final FunilRepositorio funil;

	public ConteudosControlador(ConteudosRepositorio repositorio, FunilRepositorio funil) {
		this.repositorio = repositorio;
		this.funil = funil;
	}

	/** Exemplo: /api/conteudos?inicio=2026-12-01&fim=2026-12-30&formato=reels */
	@GetMapping("/api/conteudos")
	public PainelDeConteudos conteudos(@RequestParam LocalDate inicio, @RequestParam LocalDate fim,
			@RequestParam String formato) {
		if (inicio.isAfter(fim) || !FORMATOS.contains(formato)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período ou formato inválido");
		}
		return painel(inicio, fim, formato);
	}

	/** Exemplo: /api/top?inicio=2026-12-01&fim=2026-12-30&ordem=vendas */
	@GetMapping("/api/top")
	public List<TopDoFormato> top(@RequestParam LocalDate inicio, @RequestParam LocalDate fim,
			@RequestParam(defaultValue = "vendas") String ordem) {
		var escolhida = Ordem.deTexto(ordem);
		if (inicio.isAfter(fim) || escolhida.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período ou ordem inválida");
		}
		return FORMATOS.stream()
				.map(formato -> TopDoFormato.montar(painel(inicio, fim, formato), escolhida.get()))
				.toList();
	}

	/** O que cada área faz agora. Exemplo: /api/plano?inicio=2026-12-01&fim=2026-12-30 */
	@GetMapping("/api/plano")
	public PlanoDoTime plano(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido");
		}
		return PlanoDoTime.montar(FORMATOS.stream().map(formato -> painel(inicio, fim, formato)).toList(),
				funil.calcular(inicio, fim, null));
	}

	/** Tudo o que o plano do time e a página de conteúdos recomendam. */
	@Override
	public List<Sugestao> sugestoes(LocalDate inicio, LocalDate fim) {
		return Stream.concat(
				plano(inicio, fim).areas().stream().flatMap(area -> area.acoes().stream()),
				FORMATOS.stream().flatMap(formato -> painel(inicio, fim, formato).conteudos().stream())
						.map(Analise::sugestao).filter(Objects::nonNull))
				.toList();
	}

	private PainelDeConteudos painel(LocalDate inicio, LocalDate fim, String formato) {
		return AnalisadorDeConteudos.analisar(formato, repositorio.publicadosEntre(inicio, fim, formato),
				repositorio.cobertura(inicio, fim, formato));
	}

}
