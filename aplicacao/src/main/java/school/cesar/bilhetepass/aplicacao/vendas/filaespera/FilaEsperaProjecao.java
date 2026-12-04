package school.cesar.bilhetepass.aplicacao.vendas.filaespera;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import dev.sauloaraujo.d5.framework.aplicacao.IProjecao;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEspera;
import school.cesar.bilhetepass.dominio.vendas.filaespera.FilaEsperaIdentificador;
import school.cesar.bilhetepass.dominio.vendas.filaespera.SituacaoFilaEspera;

public final class FilaEsperaProjecao implements IProjecao<FilaEspera> {
	private final FilaEsperaIdentificador identificador;
	private final String comprador;
	private final String lote;
	private final Instant entradaEm;
	private final SituacaoFilaEspera situacao;
	private final Optional<Instant> ofertaVenceEm;

	public FilaEsperaProjecao(FilaEsperaIdentificador identificador, String comprador, String lote, Instant entradaEm,
			SituacaoFilaEspera situacao, Optional<Instant> ofertaVenceEm) {
		this.identificador = Objects.requireNonNull(identificador);
		this.comprador = Objects.requireNonNull(comprador);
		this.lote = Objects.requireNonNull(lote);
		this.entradaEm = Objects.requireNonNull(entradaEm);
		this.situacao = Objects.requireNonNull(situacao);
		this.ofertaVenceEm = Objects.requireNonNull(ofertaVenceEm);
	}

	public FilaEsperaProjecao(String identificador, String comprador, String lote, Instant entradaEm,
			SituacaoFilaEspera situacao, @Nullable Instant ofertaVenceEm) {
		this(new FilaEsperaIdentificador(identificador), comprador, lote, entradaEm, situacao,
				Optional.ofNullable(ofertaVenceEm));
	}

	public FilaEsperaIdentificador getIdentificador() {
		return identificador;
	}

	public String getComprador() {
		return comprador;
	}

	public String getLote() {
		return lote;
	}

	public Instant getEntradaEm() {
		return entradaEm;
	}

	public SituacaoFilaEspera getSituacao() {
		return situacao;
	}

	public Optional<Instant> getOfertaVenceEm() {
		return ofertaVenceEm;
	}
}
