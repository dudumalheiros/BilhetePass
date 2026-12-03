package school.cesar.bilhetepass.dominio.vendas.pedido;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class PedidoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public PedidoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do pedido em branco"));
	}
}
