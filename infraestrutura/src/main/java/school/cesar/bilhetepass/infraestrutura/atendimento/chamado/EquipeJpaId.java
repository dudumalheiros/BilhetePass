package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import java.io.Serializable;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

public class EquipeJpaId implements Serializable {
	private static final long serialVersionUID = 1L;

	private @Nullable String usuario;
	private @Nullable String evento;

	public EquipeJpaId() {
	}

	public EquipeJpaId(String usuario, String evento) {
		this.usuario = usuario;
		this.evento = evento;
	}

	@Override
	public boolean equals(@Nullable Object objeto) {
		if (this == objeto) {
			return true;
		}
		if (objeto == null || getClass() != objeto.getClass()) {
			return false;
		}
		var outro = (EquipeJpaId) objeto;
		return Objects.equals(usuario, outro.usuario) && Objects.equals(evento, outro.evento);
	}

	@Override
	public int hashCode() {
		return Objects.hash(usuario, evento);
	}
}
