package school.cesar.bilhetepass.dominio.vendas.pedido;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class EventoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public EventoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do evento em branco"));
	}
}
