package school.cesar.bilhetepass.aplicacao.vendas.filaespera.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaConsulta;
import school.cesar.bilhetepass.aplicacao.vendas.filaespera.FilaEsperaProjecao;

public interface IFilaEsperaAplicacaoRepositorio
		extends IAgregadoAplicacaoRepositorio<FilaEsperaProjecao, FilaEsperaConsulta> {
}
