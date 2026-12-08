package school.cesar.bilhetepass.ui.backend.comunicacao.comunicado;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoConsulta;
import school.cesar.bilhetepass.aplicacao.comunicacao.comunicado.ComunicadoProjecao;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoIdentificador;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/comunicado")
public class ComunicadoControlador extends AgregadoControladorAbstrato<ComunicadoIdentificador, Comunicado,
		AgregadoAutorizacoes<Comunicado>, ComunicadoProjecao, ComunicadoConsulta> {
	private final ComunicadoServico servico;
	private final ISegurancaServico seguranca;

	public ComunicadoControlador(ComunicadoServico servico, ComunicadoAplicacaoServico aplicacao,
			ISegurancaServico seguranca) {
		super(servico, aplicacao);
		this.servico = servico;
		this.seguranca = seguranca;
	}

	public record EnviarPorLote(String evento, String lote, String assunto, String texto,
			@Nullable List<String> opcoes) {
	}

	public record EnviarAosSeguidores(String evento, String assunto, String texto, @Nullable List<String> opcoes) {
	}

	public record Votar(int opcao) {
	}

	public record Detalhe(String evento, @Nullable String lote, String audiencia, String autor, String assunto,
			String texto, Instant enviadoEm, int destinatarios, List<String> opcoes, List<Integer> apuracao,
			Optional<Integer> meuVoto, boolean podeVotar) {
	}

	@PostMapping("enviar-por-lote")
	public ComunicadoIdentificador enviarPorLote(@RequestBody EnviarPorLote r) {
		return servico.enviarPorLote(r.evento(), r.lote(), r.assunto(), r.texto(), opcoes(r.opcoes())).getIdentificador()
				.orElseThrow();
	}

	@PostMapping("enviar-aos-seguidores")
	public ComunicadoIdentificador enviarAosSeguidores(@RequestBody EnviarAosSeguidores r) {
		return servico.enviarAosSeguidores(r.evento(), r.assunto(), r.texto(), opcoes(r.opcoes())).getIdentificador()
				.orElseThrow();
	}

	@PostMapping("{id}/votar")
	public void votar(@PathVariable ComunicadoIdentificador id, @RequestBody Votar r) {
		servico.votar(id, r.opcao());
	}

	@GetMapping("{id}/detalhe")
	public Detalhe detalhe(@PathVariable ComunicadoIdentificador id) {
		var c = servico.buscar(id);
		var usuario = seguranca.getUsuario();
		var meuVoto = c.votoDe(usuario);
		return new Detalhe(c.evento(), c.lote().orElse(null), c.audiencia().name(), c.autor(), c.assunto(), c.texto(),
				c.enviadoEm(), c.destinatarios().size(), c.opcoes(), c.apuracao(), meuVoto,
				c.temEnquete() && c.destinadoA(usuario) && meuVoto.isEmpty());
	}

	private static List<String> opcoes(@Nullable List<String> opcoes) {
		return opcoes == null ? List.of() : opcoes;
	}
}
