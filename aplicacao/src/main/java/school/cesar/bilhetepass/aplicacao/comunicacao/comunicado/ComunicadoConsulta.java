package school.cesar.bilhetepass.aplicacao.comunicacao.comunicado;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.aplicacao.impl.Consulta;

public final class ComunicadoConsulta extends Consulta<ComunicadoOrdenacao> {
	public ComunicadoConsulta(Optional<ComunicadoOrdenacao> ordenacao, Optional<Boolean> descendente,
			Optional<Integer> indicePagina, Optional<Integer> tamanhoPagina) {
		super(ordenacao, descendente, indicePagina, tamanhoPagina);
	}
}
