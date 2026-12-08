package school.cesar.bilhetepass.infraestrutura.eventos.programacaodoevento;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class ApresentacaoJpa {
	@Column(name = "ATR_CODIGO")
	@NotNull
	private String codigo;

	@Column(name = "ATR_NOME")
	@NotNull
	private String nome;

	@Column(name = "PAL_NOME")
	@NotNull
	private String palco;

	@Column(name = "ATR_INICIO")
	@NotNull
	private LocalDateTime inicio;

	@Column(name = "ATR_FIM")
	@NotNull
	private LocalDateTime fim;

	@Column(name = "ATR_CANCELADA")
	@NotNull
	private boolean cancelada;

	protected ApresentacaoJpa() {
	}

	public ApresentacaoJpa(String codigo, String nome, String palco, LocalDateTime inicio, LocalDateTime fim,
			boolean cancelada) {
		this.codigo = codigo;
		this.nome = nome;
		this.palco = palco;
		this.inicio = inicio;
		this.fim = fim;
		this.cancelada = cancelada;
	}

	public String getCodigo() {
		return codigo;
	}

	public String getNome() {
		return nome;
	}

	public String getPalco() {
		return palco;
	}

	public LocalDateTime getInicio() {
		return inicio;
	}

	public LocalDateTime getFim() {
		return fim;
	}

	public boolean isCancelada() {
		return cancelada;
	}
}
