package br.com.funil.servidor.funil;

import java.time.LocalDate;
import java.util.List;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** Atende os pedidos da tela. */
@RestController
public class FunilControlador {

	private final FunilRepositorio repositorio;
	private final boolean dadosDeExemplo;

	public FunilControlador(FunilRepositorio repositorio, Environment ambiente) {
		this.repositorio = repositorio;
		this.dadosDeExemplo = ambiente.acceptsProfiles(Profiles.of("exemplo"));
	}

	/** Exemplo: /api/funil?inicio=2026-12-01&fim=2026-12-30&origem=stories */
	@GetMapping("/api/funil")
	public List<EtapaDoFunil> funil(@RequestParam LocalDate inicio, @RequestParam LocalDate fim,
			@RequestParam(required = false) String origem) {
		validar(inicio, fim);
		return repositorio.calcular(inicio, fim, filtro(origem));
	}

	/** Exemplo: /api/dias?inicio=2026-12-01&fim=2026-12-30&origem=stories */
	@GetMapping("/api/dias")
	public List<DiaDoFunil> dias(@RequestParam LocalDate inicio, @RequestParam LocalDate fim,
			@RequestParam(required = false) String origem) {
		validar(inicio, fim);
		return repositorio.diaADia(inicio, fim, filtro(origem));
	}

	private static void validar(LocalDate inicio, LocalDate fim) {
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A data de início deve vir antes da data de fim");
		}
	}

	/** "origem=" vazio no endereço significa "todas". */
	private static String filtro(String origem) {
		return origem == null || origem.isBlank() ? null : origem;
	}

	@GetMapping("/api/filtros")
	public OpcoesDeFiltro filtros() {
		var periodo = repositorio.periodoComDados();
		return new OpcoesDeFiltro(repositorio.origens(), periodo.primeiroDia(), periodo.ultimoDia(), dadosDeExemplo);
	}

}
