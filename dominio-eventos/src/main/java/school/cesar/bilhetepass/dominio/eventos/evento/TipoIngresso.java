package school.cesar.bilhetepass.dominio.eventos.evento;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.IObjetoValor;

public record TipoIngresso(String codigo, String nome) implements IObjetoValor {
	public TipoIngresso {
		Validate.notBlank(codigo, "Informe o código do tipo de ingresso");
		Validate.notBlank(nome, "Informe o nome do tipo de ingresso");
	}
}
