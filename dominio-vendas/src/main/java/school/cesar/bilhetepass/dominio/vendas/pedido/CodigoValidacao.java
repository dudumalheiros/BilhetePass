package school.cesar.bilhetepass.dominio.vendas.pedido;

import java.util.UUID;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class CodigoValidacao extends ObjetoValorStringAbstrato {
	public CodigoValidacao(String valor) {
		super(Validate.notBlank(valor, "Código de validação em branco"));
	}

	public static CodigoValidacao gerar() {
		return new CodigoValidacao(UUID.randomUUID().toString());
	}
}
