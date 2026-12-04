package school.cesar.bilhetepass.aplicacao.eventos.evento.spi;

import java.util.List;

import school.cesar.bilhetepass.aplicacao.eventos.evento.LocalProjecao;

public interface ILocalAplicacaoRepositorio {
	List<LocalProjecao> listar();
}
