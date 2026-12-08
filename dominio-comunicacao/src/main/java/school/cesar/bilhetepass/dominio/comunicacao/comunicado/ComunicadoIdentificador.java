package school.cesar.bilhetepass.dominio.comunicacao.comunicado;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ComunicadoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ComunicadoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
