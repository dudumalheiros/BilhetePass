package school.cesar.bilhetepass.aplicacao.eventos.patrocinador;

import java.util.Objects;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.CotaPatrocinio;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;

public final class PatrocinadorProjecao implements IProjecao<Patrocinador> {
	private final PatrocinadorIdentificador identificador;
	private final String nomeFantasia;
	private final String razaoSocial;
	private final String cnpj;
	private final CotaPatrocinio cota;
	private final @Nullable String site;
	private final boolean ativo;

	public PatrocinadorProjecao(Long identificador, String nomeFantasia, String razaoSocial, String cnpj,
			CotaPatrocinio cota, @Nullable String site, boolean ativo) {
		this.identificador = new PatrocinadorIdentificador(Objects.requireNonNull(identificador).toString());
		this.nomeFantasia = Objects.requireNonNull(nomeFantasia);
		this.razaoSocial = Objects.requireNonNull(razaoSocial);
		this.cnpj = Objects.requireNonNull(cnpj);
		this.cota = Objects.requireNonNull(cota);
		this.site = site;
		this.ativo = ativo;
	}

	public PatrocinadorIdentificador getIdentificador() {
		return identificador;
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public String getRazaoSocial() {
		return razaoSocial;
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
