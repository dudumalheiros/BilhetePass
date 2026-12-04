package school.cesar.bilhetepass.aplicacao.eventos.evento;

import java.time.LocalDate;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;

public final class EventoProjecao implements IProjecao<Evento> {
	private final EventoIdentificador identificador;
	private final String nome;
	private final LocalIdentificador local;
	private final LocalDate data;
	private final SituacaoEvento situacao;

	public EventoProjecao(EventoIdentificador identificador, String nome, LocalIdentificador local, LocalDate data,
			SituacaoEvento situacao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Objects.requireNonNull(nome);
		this.local = Objects.requireNonNull(local);
		this.data = Objects.requireNonNull(data);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public EventoProjecao(String identificador, String nome, String local, LocalDate data, SituacaoEvento situacao) {
		this(new EventoIdentificador(identificador), nome, new LocalIdentificador(local), data, situacao);
	}

	public EventoIdentificador getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public LocalIdentificador getLocal() {
		return local;
	}

	public LocalDate getData() {
		return data;
	}

	public SituacaoEvento getSituacao() {
		return situacao;
	}
}
