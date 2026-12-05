package school.cesar.bilhetepass.infraestrutura.comunidade.publicacao;

import java.time.Instant;
import jakarta.persistence.*;
import school.cesar.bilhetepass.dominio.comunidade.publicacao.DecisaoModeracao;
import school.cesar.bilhetepass.dominio.comunidade.denuncia.DenunciaIdentificador;

@Embeddable
public class RegistroModeracaoJpa {
	@Column(name="DEN_ID",nullable=false) private long denuncia;
	@Column(name="MOD_ACAO",nullable=false) @Enumerated(EnumType.STRING) private DecisaoModeracao.Acao acao;
	@Column(name="MOD_RESPONSAVEL",nullable=false) private String responsavel;
	@Column(name="MOD_MOTIVO",nullable=false,columnDefinition="text") private String motivo;
	@Column(name="MOD_DECIDIDA_EM",nullable=false) private Instant instante;
	protected RegistroModeracaoJpa() {}
	RegistroModeracaoJpa(DecisaoModeracao d) {
		denuncia = Long.parseLong(d.denuncia().toString());
		acao = d.acao();
		responsavel = d.responsavel();
		motivo = d.motivo();
		instante = d.instante();
	}
	DecisaoModeracao dominio() {
		return new DecisaoModeracao(new DenunciaIdentificador(Long.toString(denuncia)), acao, responsavel, motivo, instante);
	}
}
