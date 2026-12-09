package school.cesar.bilhetepass.dominio.eventos.patrocinador;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Objects;
import java.util.Optional;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IAgregado;

public final class Patrocinador implements IAgregado<PatrocinadorIdentificador> {
	public static final String SITE_INVALIDO = "O site deve ser um endereço http:// ou https:// com domínio";

	private final Optional<PatrocinadorIdentificador> identificador;
	private final String razaoSocial;
	private final String nomeFantasia;
	private final Cnpj cnpj;
	private final CotaPatrocinio cota;
	private final Optional<String> site;
	private final boolean ativo;

	public Patrocinador(Optional<PatrocinadorIdentificador> identificador, String razaoSocial, String nomeFantasia,
			Cnpj cnpj, CotaPatrocinio cota, Optional<String> site, boolean ativo) {
		this.identificador = Objects.requireNonNull(identificador);
		this.razaoSocial = Validate.notBlank(razaoSocial, "A razão social do patrocinador é obrigatória").strip();
		this.nomeFantasia = Validate.notBlank(nomeFantasia, "O nome fantasia do patrocinador é obrigatório").strip();
		this.cnpj = Objects.requireNonNull(cnpj, "O CNPJ do patrocinador é obrigatório");
		this.cota = Objects.requireNonNull(cota, "A cota do patrocinador é obrigatória");
		this.site = Objects.requireNonNull(site).map(String::strip).filter(valor -> !valor.isEmpty());
		this.site.ifPresent(valor -> Validate.isTrue(siteValido(valor), SITE_INVALIDO));
		this.ativo = ativo;
	}

	private static boolean siteValido(String valor) {
		try {
			var uri = new URI(valor);
			var esquema = uri.getScheme();
			var dominio = uri.getHost();
			return ("http".equalsIgnoreCase(esquema) || "https".equalsIgnoreCase(esquema)) && dominio != null
					&& dominio.contains(".");
		} catch (URISyntaxException excecao) {
			return false;
		}
	}

	@Override
	public Optional<PatrocinadorIdentificador> getIdentificador() {
		return identificador;
	}

	public String getRazaoSocial() {
		return razaoSocial;
	}

	public String getNomeFantasia() {
		return nomeFantasia;
	}

	public Cnpj getCnpj() {
		return cnpj;
	}

	public CotaPatrocinio getCota() {
		return cota;
	}

	public Optional<String> getSite() {
		return site;
	}

	public boolean isAtivo() {
		return ativo;
	}

	public boolean mesmosDados(Patrocinador outro) {
		Objects.requireNonNull(outro);

		return razaoSocial.equals(outro.razaoSocial) && nomeFantasia.equals(outro.nomeFantasia)
				&& cnpj.equals(outro.cnpj) && cota == outro.cota && site.equals(outro.site);
	}
}
