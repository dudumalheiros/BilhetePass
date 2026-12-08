package school.cesar.bilhetepass.dominio.eventos.patrocinador;

import org.apache.commons.lang3.Validate;

import dev.sauloaraujo.d5.framework.dominio.impl.ObjetoValorRegexAbstrato;

public final class Cnpj extends ObjetoValorRegexAbstrato {
	public static final int TAMANHO = 14;
	public static final String FORMATO_INVALIDO = "O CNPJ deve conter " + TAMANHO + " dígitos";
	public static final String DIGITOS_INVALIDOS = "O CNPJ informado não é válido";

	private static final String FORMATO = "\\d{" + TAMANHO + "}";
	private static final int[] PESOS_PRIMEIRO = { 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };
	private static final int[] PESOS_SEGUNDO = { 6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2 };

	public Cnpj(String valor) {
		super(valor, FORMATO, FORMATO_INVALIDO);

		Validate.isTrue(digitosConferem(valor), DIGITOS_INVALIDOS);
	}

	private static boolean digitosConferem(String valor) {
		if (valor.chars().distinct().count() == 1) {
			return false;
		}
		return digito(valor, PESOS_PRIMEIRO) == valor.charAt(12) - '0'
				&& digito(valor, PESOS_SEGUNDO) == valor.charAt(13) - '0';
	}

	private static int digito(String valor, int[] pesos) {
		var soma = 0;
		for (var i = 0; i < pesos.length; i++) {
			soma += (valor.charAt(i) - '0') * pesos[i];
		}
		var resto = soma % 11;
		return resto < 2 ? 0 : 11 - resto;
	}
}
