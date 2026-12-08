package school.cesar.bilhetepass.infraestrutura.eventos.patrocinador;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.infraestrutura.IAgregadoJpa;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Cnpj;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.CotaPatrocinio;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;

@Entity
@Table(name = "PAT_PATROCINADOR")
public class PatrocinadorJpa implements IAgregadoJpa<Patrocinador> {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "PAT_ID", updatable = false)
	private @Nullable Long identificador;

	@Column(name = "PAT_RAZAO_SOCIAL")
	@NotNull
	@Size(max = 150)
	private String razaoSocial;

	@Column(name = "PAT_NOME_FANTASIA")
	@NotNull
	@Size(max = 100)
	private String nomeFantasia;

	@Column(name = "PAT_CNPJ", unique = true)
	@NotNull
	@Size(max = Cnpj.TAMANHO)
	private String cnpj;

	@Enumerated(EnumType.STRING)
	@Column(name = "PAT_COTA")
	@NotNull
	private CotaPatrocinio cota;

	@Column(name = "PAT_SITE")
	@Size(max = 200)
	private @Nullable String site;

	@Column(name = "PAT_ATIVO")
	private boolean ativo;

	protected PatrocinadorJpa() {
		razaoSocial = "";
		nomeFantasia = "";
		cnpj = "";
		cota = CotaPatrocinio.BRONZE;
	}

	public PatrocinadorJpa(@Nullable Long identificador, String razaoSocial, String nomeFantasia, String cnpj,
			CotaPatrocinio cota, @Nullable String site, boolean ativo) {
		this.identificador = identificador;
		this.razaoSocial = razaoSocial;
		this.nomeFantasia = nomeFantasia;
		this.cnpj = cnpj;
		this.cota = cota;
		this.site = site;
		this.ativo = ativo;
	}

	public @Nullable Long getIdentificador() {
		return identificador;
	}

	public String getRazaoSocial() {
		return razaoSocial;
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public String getCnpj() {
		return cnpj;
	}

	public CotaPatrocinio getCota() {
		return cota;
	}

	public @Nullable String getSite() {
		return site;
	}

	public boolean isAtivo() {
		return ativo;
	}
}
