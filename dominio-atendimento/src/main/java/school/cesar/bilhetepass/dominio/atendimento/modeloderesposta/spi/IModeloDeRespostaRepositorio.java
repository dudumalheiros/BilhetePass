package school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.spi;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeResposta;
import school.cesar.bilhetepass.dominio.atendimento.modeloderesposta.ModeloDeRespostaIdentificador;

public interface IModeloDeRespostaRepositorio
		extends IAgregadoRepositorio<ModeloDeRespostaIdentificador, ModeloDeResposta> {
	boolean existePorTitulo(String titulo, Optional<ModeloDeRespostaIdentificador> identificadorIgnorado);
}
