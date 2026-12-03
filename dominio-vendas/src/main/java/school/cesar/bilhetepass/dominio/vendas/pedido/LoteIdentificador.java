package school.cesar.bilhetepass.dominio.vendas.pedido;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class LoteIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public LoteIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do lote em branco"));
	}
}
