package school.cesar.bilhetepass.infraestrutura.comunicacao.comunicado;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class VotoJpa {
	@Column(name = "VOT_USUARIO", nullable = false)
	String usuario;

	@Column(name = "VOT_OPCAO", nullable = false)
	int opcao;

	protected VotoJpa() {
	}

	VotoJpa(String usuario, int opcao) {
		this.usuario = usuario;
		this.opcao = opcao;
	}
}
