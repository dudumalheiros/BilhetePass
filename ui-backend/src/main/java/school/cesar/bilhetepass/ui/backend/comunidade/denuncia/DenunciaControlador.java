package school.cesar.bilhetepass.ui.backend.comunidade.denuncia;

import school.cesar.bilhetepass.dominio.comunidade.publicacao.spi.IPublicacaoRepositorio;
import org.springframework.web.bind.annotation.*;
import dev.sauloaraujo.d5.framework.ui.*;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.comunidade.denuncia.*;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.*;

@RestController
@RequestMapping(Backend.PREFIXO + "comunidade/denuncia")
public class DenunciaControlador extends AgregadoControladorAbstrato<DenunciaIdentificador, Denuncia,
		AgregadoAutorizacoes<Denuncia>, DenunciaProjecao, DenunciaConsulta> {
	private final DenunciaServico servico;
	private final IPublicacaoRepositorio publicacoes;

	public DenunciaControlador(DenunciaServico servico, DenunciaAplicacaoServico aplicacao, IPublicacaoRepositorio publicacoes) {
		super(servico, aplicacao);
		this.servico = servico;
		this.publicacoes = publicacoes;
	}

	public record Denunciar(PublicacaoIdentificador publicacao, String motivo) {}

	public record Decidir(DecisaoModeracao.Acao acao, String motivo) {}

	@PostMapping("denunciar")
	public DenunciaIdentificador denunciar(@RequestBody Denunciar r) {
		return servico.denunciar(r.publicacao(), r.motivo()).getIdentificador().orElseThrow();
	}

	@PostMapping("{id}/decidir")
	public void decidir(@PathVariable DenunciaIdentificador id, @RequestBody Decidir r) {
		servico.decidir(id, r.acao(), r.motivo());
	}

	@GetMapping("{id}/historico")
	public Publicacao historico(@PathVariable DenunciaIdentificador id) {
		return publicacoes.buscarPorIdentificador(servico.buscar(id).publicacao());
	}
}
