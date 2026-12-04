package school.cesar.bilhetepass.ui.backend.eventos.evento;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.AgregadoControladorAbstrato;
import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoAplicacaoServico;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoConsulta;
import school.cesar.bilhetepass.aplicacao.eventos.evento.EventoProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.LocalProjecao;
import school.cesar.bilhetepass.aplicacao.eventos.evento.spi.ILocalAplicacaoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoAutorizacoes;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoServico;

@RestController
@RequestMapping(Backend.PREFIXO + "eventos/evento")
public class EventoControlador extends
		AgregadoControladorAbstrato<EventoIdentificador, Evento, EventoAutorizacoes, EventoProjecao, EventoConsulta> {
	private final EventoServico servico;
	private final ILocalAplicacaoRepositorio locais;

	public EventoControlador(EventoServico servico, EventoAplicacaoServico servicoAplicacao,
			ILocalAplicacaoRepositorio locais) {
		super(servico, servicoAplicacao);

		this.servico = Objects.requireNonNull(servico);
		this.locais = Objects.requireNonNull(locais);
	}

	@GetMapping("locais")
	public List<LocalProjecao> locais() {
		return locais.listar();
	}

	@PostMapping("{identificador}/publicar")
	public void publicar(@PathVariable EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.publicar(identificador);
	}

	@PostMapping("{identificador}/reagendar")
	public void reagendar(@PathVariable EventoIdentificador identificador,
			@RequestBody ReagendamentoRecurso recurso) {
		Objects.requireNonNull(identificador);
		Objects.requireNonNull(recurso);

		servico.reagendar(identificador, recurso.novoInicio(), recurso.novoTermino());
	}

	@PostMapping("{identificador}/cancelar")
	public void cancelar(@PathVariable EventoIdentificador identificador) {
		Objects.requireNonNull(identificador);

		servico.cancelar(identificador);
	}
}
