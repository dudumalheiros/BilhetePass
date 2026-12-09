package school.cesar.bilhetepass.dominio.eventos.patrocinador.spi;

import java.util.Optional;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Cnpj;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.Patrocinador;
import school.cesar.bilhetepass.dominio.eventos.patrocinador.PatrocinadorIdentificador;

public interface IPatrocinadorRepositorio extends IAgregadoRepositorio<PatrocinadorIdentificador, Patrocinador> {
	boolean existePorCnpj(Cnpj cnpj, Optional<PatrocinadorIdentificador> identificadorIgnorado);
}
