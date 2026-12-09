package school.cesar.bilhetepass.dominio.eventos.patrocinador;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class PatrocinadorIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public PatrocinadorIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do patrocinador em branco"));
	}
}
