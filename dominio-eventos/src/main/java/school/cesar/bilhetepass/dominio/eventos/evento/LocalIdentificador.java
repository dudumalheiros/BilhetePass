package school.cesar.bilhetepass.dominio.eventos.evento;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class LocalIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;

	public LocalIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do local em branco"));

		Validate.isTrue(valor.length() <= TAMANHO, "O identificador do local deve ter no máximo " + TAMANHO + " caracteres");
	}
}
