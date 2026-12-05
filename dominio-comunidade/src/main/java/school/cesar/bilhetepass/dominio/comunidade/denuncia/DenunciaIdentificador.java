package school.cesar.bilhetepass.dominio.comunidade.denuncia;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class DenunciaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public DenunciaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
