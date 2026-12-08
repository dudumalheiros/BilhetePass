package school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.Comunicado;
import school.cesar.bilhetepass.dominio.comunicacao.comunicado.ComunicadoIdentificador;

public interface IComunicadoRepositorio extends IAgregadoRepositorio<ComunicadoIdentificador, Comunicado> {
}
