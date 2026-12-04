package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.evento.LoteIdentificador;

@Entity
@Table(name = "LOT_LOTE")
public class LoteJpa {
	@Id
	@Column(name = "LOT_ID", updatable = false)
	@NotNull
	@Size(max = LoteIdentificador.TAMANHO)
	private String identificador;

	@Column(name = "LOT_NM")
	@NotNull
	@Size(max = 100)
	private String nome;

	@Column(name = "LOT_QT")
	@NotNull
	private int quantidade;

	@Column(name = "LOT_PRECO")
	@NotNull
	private BigDecimal preco;

	@Column(name = "LOT_VIGENCIA_INICIO")
	@NotNull
	private LocalDate vigenciaInicio;

	@Column(name = "LOT_VIGENCIA_FIM")
	@NotNull
	private LocalDate vigenciaFim;

	protected LoteJpa() {
	}

	public LoteJpa(String identificador, String nome, int quantidade, BigDecimal preco, LocalDate vigenciaInicio,
			LocalDate vigenciaFim) {
		this.identificador = identificador;
		this.nome = nome;
		this.quantidade = quantidade;
		this.preco = preco;
		this.vigenciaInicio = vigenciaInicio;
		this.vigenciaFim = vigenciaFim;
	}

	public String getIdentificador() {
		return identificador;
	}

	public String getNome() {
		return nome;
	}

	public int getQuantidade() {
		return quantidade;
	}

	public BigDecimal getPreco() {
		return preco;
	}

	public LocalDate getVigenciaInicio() {
		return vigenciaInicio;
	}

	public LocalDate getVigenciaFim() {
		return vigenciaFim;
	}
}
