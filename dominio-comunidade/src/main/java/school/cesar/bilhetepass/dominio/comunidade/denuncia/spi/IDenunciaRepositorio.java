package school.cesar.bilhetepass.dominio.comunidade.denuncia.spi;

import dev.sauloaraujo.d5.framework.dominio.spi.IAgregadoRepositorio;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.Denuncia;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.Publicacao;

public interface IDenunciaRepositorio extends IAgregadoRepositorio<DenunciaIdentificador, Denuncia> {
	// Persiste a decisão e a publicação na mesma transação, verificando o estado anterior.
	void registrarDecisao(Denuncia anterior, Denuncia decidida, Publicacao publicacao);
}
