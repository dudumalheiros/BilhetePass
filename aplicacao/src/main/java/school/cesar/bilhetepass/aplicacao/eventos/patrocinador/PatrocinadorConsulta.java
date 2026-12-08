package school.cesar.bilhetepass.aplicacao.eventos.patrocinador;

import java.util.Objects;
import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.CotaPatrocinio;

public final class PatrocinadorConsulta extends Consulta<PatrocinadorOrdenacao> {
	private final Optional<String> nome;
	private final Optional<CotaPatrocinio> cota;
	private final Optional<Boolean> ativo;

	public PatrocinadorConsulta(Optional<PatrocinadorOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina, Optional<String> nome,
			Optional<CotaPatrocinio> cota, Optional<Boolean> ativo) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);

		this.nome = Objects.requireNonNull(nome);
		this.cota = Objects.requireNonNull(cota);
		this.ativo = Objects.requireNonNull(ativo);
	}

	public Optional<String> getNome() {
		return nome;
	}

	public Optional<CotaPatrocinio> getCota() {
		return cota;
	}

	public Optional<Boolean> getAtivo() {
		return ativo;
	}
}
