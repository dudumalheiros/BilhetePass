package school.cesar.bilhetepass.infraestrutura.eventos.evento;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.jspecify.annotations.Nullable;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.evento.CupomCodigo;
import school.cesar.bilhetepass.dominio.eventos.evento.TipoDesconto;

@jakarta.persistence.Embeddable
public class CupomJpa {
	@Column(name = "CUP_CD", updatable = false)
	@NotNull
	@Size(max = CupomCodigo.TAMANHO)
	private String codigo;

	@Enumerated(EnumType.STRING)
	@Column(name = "CUP_TIPO_DESCONTO", length = 20)
	@NotNull
	private TipoDesconto tipoDesconto;

	@Column(name = "CUP_VALOR_DESCONTO")
	private @Nullable BigDecimal valorDesconto;

	@Column(name = "CUP_PERCENTUAL_DESCONTO")
	private @Nullable BigDecimal percentualDesconto;

	@Column(name = "CUP_LIMITE_USOS")
	@NotNull
	private int limiteDeUsos;

	@Column(name = "CUP_USOS")
	@NotNull
	private int usos;

	@Column(name = "CUP_VIGENCIA_INICIO")
	@NotNull
	private LocalDateTime vigenciaInicio;

	@Column(name = "CUP_VIGENCIA_FIM")
	@NotNull
	private LocalDateTime vigenciaFim;

	@Column(name="CUP_ATIVO", columnDefinition="boolean default true")
	boolean ativo = true;

	public boolean isAtivo() { return ativo; }

	protected CupomJpa() {
	}

	public CupomJpa(String codigo, TipoDesconto tipoDesconto, @Nullable BigDecimal valorDesconto,
			@Nullable BigDecimal percentualDesconto, int limiteDeUsos, int usos, LocalDateTime vigenciaInicio,
			LocalDateTime vigenciaFim) {
		this.codigo = codigo;
		this.tipoDesconto = tipoDesconto;
		this.valorDesconto = valorDesconto;
		this.percentualDesconto = percentualDesconto;
		this.limiteDeUsos = limiteDeUsos;
		this.usos = usos;
		this.vigenciaInicio = vigenciaInicio;
		this.vigenciaFim = vigenciaFim;
	}

	public String getCodigo() {
		return codigo;
	}

	public TipoDesconto getTipoDesconto() {
		return tipoDesconto;
	}

	public @Nullable BigDecimal getValorDesconto() {
		return valorDesconto;
	}

	public @Nullable BigDecimal getPercentualDesconto() {
		return percentualDesconto;
	}

	public int getLimiteDeUsos() {
		return limiteDeUsos;
	}

	public int getUsos() {
		return usos;
	}

	public LocalDateTime getVigenciaInicio() {
		return vigenciaInicio;
	}

	public LocalDateTime getVigenciaFim() {
		return vigenciaFim;
	}
}
