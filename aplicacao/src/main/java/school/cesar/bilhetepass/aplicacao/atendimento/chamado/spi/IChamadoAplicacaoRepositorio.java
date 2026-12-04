package school.cesar.bilhetepass.aplicacao.atendimento.chamado.spi;

import dev.sauloaraujo.d5.framework.aplicacao.spi.IAgregadoAplicacaoRepositorio;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoConsulta;
import school.cesar.bilhetepass.aplicacao.atendimento.chamado.ChamadoProjecao;

public interface IChamadoAplicacaoRepositorio extends IAgregadoAplicacaoRepositorio<ChamadoProjecao, ChamadoConsulta> {
}
