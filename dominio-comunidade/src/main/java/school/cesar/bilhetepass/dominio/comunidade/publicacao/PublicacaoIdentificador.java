package school.cesar.bilhetepass.dominio.comunidade.publicacao;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class PublicacaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public PublicacaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
