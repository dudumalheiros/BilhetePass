package school.cesar.bilhetepass.dominio.atendimento.chamado;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ChamadoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;

	public ChamadoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do chamado em branco"));

		Validate.isTrue(valor.length() <= TAMANHO, "O identificador do chamado deve ter no máximo " + TAMANHO + " caracteres");
	}
}
