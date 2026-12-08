package school.cesar.bilhetepass.aplicacao.espacos.locacao;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class LocacaoConsulta extends Consulta<LocacaoOrdenacao> {
	public LocacaoConsulta(Optional<LocacaoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
	}
}
