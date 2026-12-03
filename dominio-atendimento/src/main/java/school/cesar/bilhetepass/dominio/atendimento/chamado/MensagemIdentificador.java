package school.cesar.bilhetepass.dominio.atendimento.chamado;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class MensagemIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public static final int TAMANHO = 40;

	public MensagemIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador da mensagem em branco"));

		Validate.isTrue(valor.length() <= TAMANHO, "O identificador da mensagem deve ter no máximo " + TAMANHO + " caracteres");
	}
}
