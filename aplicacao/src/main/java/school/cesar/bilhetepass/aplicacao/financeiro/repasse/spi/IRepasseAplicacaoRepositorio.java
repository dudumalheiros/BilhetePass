package school.cesar.bilhetepass.aplicacao.financeiro.repasse.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseConsulta;
import school.cesar.bilhetepass.aplicacao.financeiro.repasse.RepasseProjecao;

public interface IRepasseAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<RepasseProjecao, RepasseConsulta> {
}
