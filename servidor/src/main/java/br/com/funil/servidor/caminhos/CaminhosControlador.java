package br.com.funil.servidor.caminhos;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import br.com.funil.servidor.acoes.FonteDeSugestoes;
import br.com.funil.servidor.acoes.Sugestao;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.LinkPronto;
import br.com.funil.servidor.caminhos.PainelDeCaminhos.Rota;

@RestController
public class CaminhosControlador implements FonteDeSugestoes {

	/** Programas que abrem o link só para montar a prévia da mensagem. Não são pessoas clicando. */
	private static final Pattern ROBOS = Pattern.compile("bot|crawler|spider|facebookexternalhit|preview",
			Pattern.CASE_INSENSITIVE);

	private final CaminhosRepositorio repositorio;
	private final String destino;
	private final String parametro;

	CaminhosControlador(CaminhosRepositorio repositorio, @Value("${rastreamento.destino:}") String destino,
			@Value("${rastreamento.parametro:sck}") String parametro) {
		this.repositorio = repositorio;
		this.destino = destino;
		this.parametro = parametro;
	}

	/** Exemplo: /api/caminhos?inicio=2026-12-01&fim=2026-12-30 */
	@GetMapping("/api/caminhos")
	public PainelDeCaminhos caminhos(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
		validar(inicio, fim);
		return AnalisadorDeCaminhos.analisar(repositorio.resultados(inicio, fim), repositorio.destaques(inicio, fim));
	}

	@Override
	public List<Sugestao> sugestoes(LocalDate inicio, LocalDate fim) {
		return caminhos(inicio, fim).rotas().stream().map(Rota::sugestao).filter(Objects::nonNull).toList();
	}

	/** O link com código de cada conteúdo publicado no período. */
	@GetMapping("/api/links")
	public List<LinkPronto> links(@RequestParam LocalDate inicio, @RequestParam LocalDate fim) {
		validar(inicio, fim);
		return repositorio.conteudos(inicio, fim).stream().map(c -> {
			var codigo = new Codigo(c.formato(), c.id(), Caminho.de(c.formato(), c.chamada()));
			return new LinkPronto(c.formato(), c.titulo(), codigo.caminho().texto(), codigo.texto(),
					"/ir/" + codigo.texto(), c.cliques());
		}).toList();
	}

	/**
	 * O link que vai no story, no direct ou na bio. Conta o clique e leva à página de pagamento com o código.
	 * O destino vem só da configuração: ninguém consegue usar este endereço para levar a outro site.
	 */
	@GetMapping("/ir/{texto}")
	public ResponseEntity<Void> ir(@PathVariable String texto, HttpServletRequest pedido) {
		if (destino.isBlank()) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Falta configurar rastreamento.destino");
		}
		var endereco = UriComponentsBuilder.fromUriString(destino);
		// Código errado não pode custar uma venda: a pessoa chega ao destino, só que sem origem.
		Codigo.deTexto(texto).filter(repositorio::existe).ifPresent(codigo -> {
			// O código volta em cada venda; as UTMs alimentam os relatórios da plataforma e do Google Analytics.
			endereco.replaceQueryParam(parametro, codigo.texto())
					.replaceQueryParam("utm_source", "instagram")
					.replaceQueryParam("utm_medium", codigo.formato() == null ? "bio" : codigo.formato())
					.replaceQueryParam("utm_content", codigo.texto());
			if (ehPessoa(pedido)) {
				repositorio.registrarClique(codigo);
			}
		});
		return ResponseEntity.status(HttpStatus.FOUND)
				.cacheControl(CacheControl.noStore()) // sem isso, o navegador pularia a contagem no segundo clique
				.location(URI.create(endereco.build().toUriString()))
				.build();
	}

	private static boolean ehPessoa(HttpServletRequest pedido) {
		String navegador = pedido.getHeader("User-Agent");
		return pedido.getMethod().equals("GET") && navegador != null && !ROBOS.matcher(navegador).find();
	}

	private static void validar(LocalDate inicio, LocalDate fim) {
		if (inicio.isAfter(fim)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Período inválido");
		}
	}

}
