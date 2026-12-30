package br.com.funil.servidor.conteudos;

import java.time.LocalDate;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class ConteudosControlador {

	private static final Set<String> FORMATOS = Set.of("post", "reels", "stories");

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
		return AnalisadorDeConteudos.analisar(formato, repositorio.publicadosEntre(inicio, fim, formato),
				repositorio.cobertura(inicio, fim, formato));
	}

}
