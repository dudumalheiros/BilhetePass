package school.cesar.bilhetepass.aplicacao.financeiro.repasse;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class RepasseConsulta extends Consulta<RepasseOrdenacao> {
	public RepasseConsulta(Optional<RepasseOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
	}
}
