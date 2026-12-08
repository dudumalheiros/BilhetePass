package school.cesar.bilhetepass.dominio.financeiro.repasse;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class RepasseIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public RepasseIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
