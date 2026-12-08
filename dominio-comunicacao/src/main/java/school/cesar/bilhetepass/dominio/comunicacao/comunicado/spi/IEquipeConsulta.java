package school.cesar.bilhetepass.dominio.comunicacao.comunicado.spi;

public interface IEquipeConsulta {
	boolean integraEquipe(String usuario, String evento);

	boolean integraAlgumaEquipe(String usuario);

	java.util.List<String> organizadores();
}
