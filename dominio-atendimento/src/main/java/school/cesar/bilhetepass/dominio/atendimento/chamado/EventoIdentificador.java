package school.cesar.bilhetepass.dominio.atendimento.chamado;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class EventoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;

	public EventoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do evento em branco"));

		Validate.isTrue(valor.length() <= TAMANHO, "O identificador do evento deve ter no máximo " + TAMANHO + " caracteres");
	}
}
