package school.cesar.bilhetepass.dominio.atendimento.chamado;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class PedidoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;

	public PedidoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do pedido em branco"));

		Validate.isTrue(valor.length() <= TAMANHO, "O identificador do pedido deve ter no máximo " + TAMANHO + " caracteres");
	}
}
