package school.cesar.bilhetepass.dominio.comunicacao.seguimento;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class SeguimentoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public SeguimentoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
