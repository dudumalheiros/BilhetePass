package school.cesar.bilhetepass.dominio.financeiro.repasse.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.financeiro.repasse.Repasse;
import school.cesar.bilhetepass.dominio.financeiro.repasse.RepasseIdentificador;

public interface IRepasseRepositorio extends IAgregadoRepositorio<RepasseIdentificador, Repasse> {
	// Verdadeiro se o evento já tem repasse solicitado ou pago.
	boolean existeAtivo(String evento);
}
