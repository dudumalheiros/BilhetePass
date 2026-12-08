package school.cesar.bilhetepass.ui.backend.eventos.programacaodoevento;

import java.util.List;
import java.util.Objects;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import dev.sauloaraujo.d5.framework.ui.Backend;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.Apresentacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.GradeProgramacao;
import school.cesar.bilhetepass.dominio.eventos.programacaodoevento.ProgramacaoDoEventoServico;

/**
 * Operações da programação do evento. O rascunho e a publicação são restritos
 * ao organizador responsável pelo evento, verificado pelo serviço de domínio; a
 * grade publicada é pública e alimenta a página do evento.
 */
@RestController
@RequestMapping(Backend.PREFIXO + "eventos/programacao-do-evento")
public class ProgramacaoDoEventoControlador {
	private final ProgramacaoDoEventoServico servico;

	public ProgramacaoDoEventoControlador(ProgramacaoDoEventoServico servico) {
		this.servico = Objects.requireNonNull(servico);
	}

	@GetMapping("{evento}/rascunho")
	public GradeProgramacao abrirRascunho(@PathVariable EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		return servico.abrirRascunho(evento);
	}

	@PostMapping("{evento}/salvar")
	public void salvarRascunho(@PathVariable EventoIdentificador evento, @RequestBody GradeProgramacao grade) {
		Objects.requireNonNull(evento);
		Objects.requireNonNull(grade);

		servico.salvarRascunho(evento, grade);
	}

	@PostMapping("{evento}/publicar")
	public void publicar(@PathVariable EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		servico.publicar(evento);
	}

	@GetMapping("{evento}/publicada")
	public List<Apresentacao> listarPublicadas(@PathVariable EventoIdentificador evento) {
		Objects.requireNonNull(evento);

		return servico.listarPublicadas(evento);
	}
}
