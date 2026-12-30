package br.com.funil.servidor.conteudos;

import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ConteudosControlador {

	private static final List<String> FORMATOS = List.of("reels", "post", "stories");

	private final ConteudosRepositorio repositorio;

	public ConteudosControlador(ConteudosRepositorio repositorio) {
		this.repositorio = repositorio;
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

	private PainelDeConteudos painel(LocalDate inicio, LocalDate fim, String formato) {
		return AnalisadorDeConteudos.analisar(formato, repositorio.publicadosEntre(inicio, fim, formato),
				repositorio.cobertura(inicio, fim, formato));
	}

}
