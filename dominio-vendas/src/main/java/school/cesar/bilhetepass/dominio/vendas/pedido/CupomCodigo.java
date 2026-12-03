package school.cesar.bilhetepass.dominio.vendas.pedido;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CupomCodigo extends ObjetoValorStringAbstrato {
	public CupomCodigo(String valor) {
		super(Validate.notBlank(valor, "Código do cupom em branco"));
	}
}
