package school.cesar.bilhetepass.dominio.atendimento.modeloderesposta;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class ModeloDeRespostaIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public ModeloDeRespostaIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador do modelo de resposta em branco"));
	}
}
