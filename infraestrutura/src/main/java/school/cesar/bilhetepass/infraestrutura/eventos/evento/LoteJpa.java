package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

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
	private LocalDateTime vigenciaInicio;

	@Column(name = "LOT_VIGENCIA_FIM")
	@NotNull
	private LocalDateTime vigenciaFim;

	@Column(name="TIP_CD", columnDefinition="varchar(100) default 'GERAL'")
	String tipo = "GERAL";
	@Column(name="LOT_ENCERRADO", columnDefinition="boolean default false")
	boolean encerrado;

	public boolean isEncerrado() { return encerrado; }

	protected LoteJpa() {
	}

	public LoteJpa(String identificador, String nome, int quantidade, BigDecimal preco, LocalDateTime vigenciaInicio,
			LocalDateTime vigenciaFim) {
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

	public LocalDateTime getVigenciaInicio() {
		return vigenciaInicio;
	}

	public LocalDateTime getVigenciaFim() {
		return vigenciaFim;
	}
}
