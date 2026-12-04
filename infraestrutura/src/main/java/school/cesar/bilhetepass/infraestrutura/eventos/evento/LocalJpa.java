package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.evento.LocalIdentificador;

@Entity
@Table(name = "LOC_LOCAL")
public class LocalJpa {
	@Id
	@Column(name = "LOC_ID", updatable = false)
	@NotNull
	@Size(max = LocalIdentificador.TAMANHO)
	private String identificador;

	@Column(name = "LOC_NM")
	@NotNull
	@Size(max = 100)
	private String nome;

	@Column(name = "LOC_CAPACIDADE")
	@NotNull
	private int capacidade;

	protected LocalJpa() {
	}

	public LocalJpa(String identificador, String nome, int capacidade) {
		this.identificador = identificador;
		this.nome = nome;
		this.capacidade = capacidade;
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public int getCapacidade() {
		return capacidade;
	}
}
