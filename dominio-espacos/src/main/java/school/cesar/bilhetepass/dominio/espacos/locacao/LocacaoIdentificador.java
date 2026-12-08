package school.cesar.bilhetepass.dominio.espacos.locacao;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class LocacaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public LocacaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
