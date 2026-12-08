package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import java.io.Serializable;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

public class GradeProgramacaoJpaId implements Serializable {
	private static final long serialVersionUID = 1L;

	private @Nullable String evento;
	private @Nullable TipoGrade tipo;

	public GradeProgramacaoJpaId() {
	}

	public GradeProgramacaoJpaId(String evento, TipoGrade tipo) {
		this.evento = evento;
		this.tipo = tipo;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (GradeProgramacaoJpaId) objeto;
		return Objects.equals(evento, outro.evento) && tipo == outro.tipo;
	}

	@Override
	public int hashCode() {
		return Objects.hash(evento, tipo);
	}
}
