package school.cesar.bilhetepass.ui.backend.financeiro.repasse;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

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
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseConsulta;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseProjecao;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseIdentificador;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseServico;
import school.cesar.bilhetepass.dominio.financeiro.repasse.spi.IEventoFinanceiroConsulta;

@RestController
@RequestMapping(Backend.PREFIXO + "financeiro/repasse")
public class RepasseControlador extends AgregadoControladorAbstrato<RepasseIdentificador, Repasse,
		AgregadoAutorizacoes<Repasse>, RepasseProjecao, RepasseConsulta> {
	private final RepasseServico servico;
	private final IEventoFinanceiroConsulta eventos;
	private final ISegurancaServico seguranca;
	private final Clock relogio;

	public RepasseControlador(RepasseServico servico, RepasseAplicacaoServico aplicacao,
			IEventoFinanceiroConsulta eventos, ISegurancaServico seguranca, Clock relogio) {
		super(servico, aplicacao);
		this.servico = servico;
		this.eventos = eventos;
		this.seguranca = seguranca;
		this.relogio = relogio;
	}

	public record Solicitar(String evento, String chavePix) {
	}

	public record Recusar(String motivo) {
	}

	public record EventoRepassavel(String identificador, String nome, LocalDateTime termino, BigDecimal arrecadacao,
			LocalDateTime liberadoEm, boolean liberado) {
	}

	@GetMapping("eventos")
	public List<EventoRepassavel> eventos() {
		var agora = LocalDateTime.now(relogio);
		return eventos.eventosDaEquipe(seguranca.getUsuario()).stream().map(e -> {
			var liberado = e.termino().plusDays(RepasseServico.CARENCIA_EM_DIAS);
			return new EventoRepassavel(e.identificador(), e.nome(), e.termino(), e.arrecadacao().getValor(), liberado,
					!agora.isBefore(liberado));
		}).toList();
	}

	@PostMapping("solicitar")
	public RepasseIdentificador solicitar(@RequestBody Solicitar r) {
		return servico.solicitar(r.evento(), r.chavePix()).getIdentificador().orElseThrow();
	}

	@PostMapping("{id}/pagar")
	public void pagar(@PathVariable RepasseIdentificador id) {
		servico.pagar(id);
	}

	@PostMapping("{id}/recusar")
	public void recusar(@PathVariable RepasseIdentificador id, @RequestBody Recusar r) {
		servico.recusar(id, r.motivo());
	}
}
