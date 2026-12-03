package school.cesar.bilhetepass.dominio.vendas.pedido;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

public final class Email extends ObjetoValorRegexAbstrato {
private static final String FORMATO = "[^@\\s]+@[^@\\s]+\\.[^@\\s]+";
	private static final String MENSAGEM = "O e-mail do titular é inválido: %s";

	public Email(String valor) {
		super(valor, FORMATO, MENSAGEM);
	}
}
