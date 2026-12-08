package school.cesar.bilhetepass.ui.backend.comunicacao.seguimento;

import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.dominio.spi.ISegurancaServico;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi.IEquipeConsulta;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.SeguimentoServico;
import school.cesar.bilhetepass.dominio.comunicacao.seguimento.spi.ISeguimentoRepositorio;

@RestController
@RequestMapping(Backend.PREFIXO + "comunicacao/seguimento")
public class SeguimentoControlador {
	private final SeguimentoServico servico;
	private final ISeguimentoRepositorio seguimentos;
	private final IEquipeConsulta equipe;
	private final ISegurancaServico seguranca;

	public SeguimentoControlador(SeguimentoServico servico, ISeguimentoRepositorio seguimentos, IEquipeConsulta equipe,
			ISegurancaServico seguranca) {
		this.servico = servico;
		this.seguimentos = seguimentos;
		this.equipe = equipe;
		this.seguranca = seguranca;
	}

	public record Organizador(String usuario, boolean seguindo) {
	}

	public record Alvo(String organizador) {
	}

	@GetMapping("organizadores")
	public List<Organizador> organizadores() {
		var usuario = seguranca.getUsuario();
		var seguidos = seguimentos.seguidosPor(usuario);
		return equipe.organizadores().stream().filter(o -> !o.equals(usuario))
				.map(o -> new Organizador(o, seguidos.contains(o))).toList();
	}

	@PostMapping("seguir")
	public void seguir(@RequestBody Alvo r) {
		servico.seguir(r.organizador());
	}

	@PostMapping("deixar-de-seguir")
	public void deixarDeSeguir(@RequestBody Alvo r) {
		servico.deixarDeSeguir(r.organizador());
	}
}
