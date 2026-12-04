package school.cesar.bilhetepass.infraestrutura.vendas.pedido;

import java.time.Instant;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Embeddable
public class CheckinJpa {
	@Column(name = "CHK_REGISTRADO_EM")
	@NotNull
	private Instant registradoEm;

	@Column(name = "CHK_OPERADOR")
	@NotNull
	@Size(max = 100)
	private String operador;

	@Column(name = "CHK_REVERTIDO_EM")
	private @Nullable Instant revertidoEm;

	@Column(name = "CHK_REVERTIDO_POR")
	@Size(max = 100)
	private @Nullable String revertidoPor;

	protected CheckinJpa() {
	}

	public CheckinJpa(Instant registradoEm, String operador, @Nullable Instant revertidoEm,
			@Nullable String revertidoPor) {
		this.registradoEm = registradoEm;
		this.operador = operador;
		this.revertidoEm = revertidoEm;
		this.revertidoPor = revertidoPor;
	}

	public Instant getRegistradoEm() {
		return registradoEm;
	}

	public String getOperador() {
		return operador;
	}

	public @Nullable Instant getRevertidoEm() {
		return revertidoEm;
	}

	public @Nullable String getRevertidoPor() {
		return revertidoPor;
	}
}
