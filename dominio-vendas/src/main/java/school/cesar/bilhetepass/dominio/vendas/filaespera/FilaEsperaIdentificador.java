package school.cesar.bilhetepass.dominio.vendas.filaespera;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class FilaEsperaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public FilaEsperaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da entrada na fila de espera em branco"));
	}
}
