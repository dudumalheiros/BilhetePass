package school.cesar.bilhetepass.aplicacao.eventos.evento;

import java.time.LocalDateTime;
import java.util.Objects;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.eventos.evento.CategoriaEvento;
import school.cesar.bilhetepass.dominio.eventos.evento.Evento;
import school.cesar.bilhetepass.dominio.eventos.evento.EventoIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;
import school.cesar.bilhetepass.dominio.eventos.evento.SituacaoEvento;

public final class EventoProjecao implements IProjecao<Evento> {
	private final EventoIdentificador identificador;
	private final String nome;
	private final CategoriaEvento categoria;
	private final LocalIdentificador local;
	private final LocalDateTime inicio;
	private final LocalDateTime termino;
	private final SituacaoEvento situacao;

	public EventoProjecao(EventoIdentificador identificador, String nome, CategoriaEvento categoria,
			LocalIdentificador local, LocalDateTime inicio, LocalDateTime termino, SituacaoEvento situacao) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Objects.requireNonNull(nome);
		this.categoria = Objects.requireNonNull(categoria);
		this.local = Objects.requireNonNull(local);
		this.inicio = Objects.requireNonNull(inicio);
		this.termino = Objects.requireNonNull(termino);
		this.situacao = Objects.requireNonNull(situacao);
	}

	public EventoProjecao(String identificador, String nome, CategoriaEvento categoria, String local,
			LocalDateTime inicio, LocalDateTime termino, SituacaoEvento situacao) {
		this(new EventoIdentificador(identificador), nome, categoria, new LocalIdentificador(local), inicio, termino,
				situacao);
	}

	public EventoIdentificador getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public CategoriaEvento getCategoria() {
		return categoria;
	}

	public LocalIdentificador getLocal() {
		return local;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public LocalDateTime getTermino() {
		return termino;
	}

	public SituacaoEvento getSituacao() {
		return situacao;
	}
}
