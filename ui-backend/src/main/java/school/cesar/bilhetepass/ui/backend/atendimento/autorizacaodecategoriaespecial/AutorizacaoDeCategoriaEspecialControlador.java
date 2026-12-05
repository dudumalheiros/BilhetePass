package school.cesar.bilhetepass.ui.backend.atendimento.autorizacaodecategoriaespecial;

import java.time.Instant;
import org.springframework.web.bind.annotation.*;
import dev.sauloaraujo.d5.framework.ui.*;
import dev.sauloaraujo.d5.framework.dominio.impl.AgregadoAutorizacoes;
import school.cesar.bilhetepass.aplicacao.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial.*;
import school.cesar.bilhetepass.dominio.atendimento.chamado.EventoIdentificador;

@RestController
@RequestMapping(Backend.PREFIXO + "atendimento/autorizacao-de-categoria-especial")
public class AutorizacaoDeCategoriaEspecialControlador extends AgregadoControladorAbstrato<AutorizacaoIdentificador, AutorizacaoDeCategoriaEspecial,
		AgregadoAutorizacoes<AutorizacaoDeCategoriaEspecial>, AutorizacaoDeCategoriaEspecialProjecao, AutorizacaoDeCategoriaEspecialConsulta> {
	private final AutorizacaoDeCategoriaEspecialServico servico;

	public AutorizacaoDeCategoriaEspecialControlador(AutorizacaoDeCategoriaEspecialServico servico, AutorizacaoDeCategoriaEspecialAplicacaoServico aplicacao) {
		super(servico, aplicacao);
		this.servico = servico;
	}

	public record Solicitacao(EventoIdentificador evento, String categoria, String comprovante) {}

	public record Vigencia(Instant inicio, Instant vencimento) {}

	public record Recusa(String motivo) {}

	@PostMapping("solicitar")
	public AutorizacaoIdentificador solicitar(@RequestBody Solicitacao r) {
		return servico.solicitar(r.evento(), r.categoria(), r.comprovante()).getIdentificador().orElseThrow();
	}

	@PostMapping("{id}/aprovar")
	public void aprovar(@PathVariable AutorizacaoIdentificador id, @RequestBody(required = false) Vigencia r) {
		if (r == null || (r.inicio() == null && r.vencimento() == null)) {
			servico.aprovar(id);
		} else {
			if (r.inicio() == null || r.vencimento() == null) throw new IllegalArgumentException("Vigência incompleta");
			servico.aprovar(id, r.inicio(), r.vencimento());
		}
	}

	@PostMapping("{id}/recusar")
	public void recusar(@PathVariable AutorizacaoIdentificador id, @RequestBody Recusa r) {
		servico.recusar(id, r.motivo());
	}
}
