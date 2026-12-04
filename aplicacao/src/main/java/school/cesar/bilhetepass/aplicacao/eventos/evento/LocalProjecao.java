package school.cesar.bilhetepass.aplicacao.eventos.evento;

import java.util.Objects;

import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;

public final class LocalProjecao {
	private final LocalIdentificador identificador;
	private final String nome;
	private final int capacidade;

	public LocalProjecao(LocalIdentificador identificador, String nome, int capacidade) {
		this.identificador = Objects.requireNonNull(identificador);
		this.nome = Objects.requireNonNull(nome);
		this.capacidade = capacidade;
	}

	public LocalProjecao(String identificador, String nome, int capacidade) {
		this(new LocalIdentificador(identificador), nome, capacidade);
	}

	public LocalIdentificador getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public int getCapacidade() {
		return capacidade;
	}
}
