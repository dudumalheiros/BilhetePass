package school.cesar.bilhetepass.infraestrutura.atendimento.chamado;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "EQU_EQUIPE")
@IdClass(EquipeJpaId.class)
public class EquipeJpa {
	@Id
	@Column(name = "EQU_USUARIO", updatable = false)
	@NotNull
	@Size(max = 100)
	private String usuario;

	@Id
	@Column(name = "EVE_ID", updatable = false)
	@NotNull
	@Size(max = 40)
	private String evento;

	protected EquipeJpa() {
	}

	public EquipeJpa(String usuario, String evento) {
		this.usuario = usuario;
		this.evento = evento;
	}

	public String getUsuario() {
		return usuario;
	}

	public String getEvento() {
		return evento;
	}
}
