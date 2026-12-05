package school.cesar.bilhetepass.dominio.atendimento.autorizacaodecategoriaespecial;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IIdentificador;
import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorStringAbstrato;

public final class AutorizacaoIdentificador extends ObjetoValorStringAbstrato implements IIdentificador {
	public AutorizacaoIdentificador(String valor) {
		super(Validate.notBlank(valor, "Identificador em branco"));
	}
}
