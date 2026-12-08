package school.cesar.bilhetepass.aplicacao.espacos.locacao.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoConsulta;
import school.cesar.bilhetepass.aplicacao.espacos.locacao.LocacaoProjecao;

public interface ILocacaoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<LocacaoProjecao, LocacaoConsulta> {
}
