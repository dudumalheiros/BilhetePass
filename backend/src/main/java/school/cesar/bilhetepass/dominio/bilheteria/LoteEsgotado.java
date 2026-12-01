package school.cesar.bilhetepass.dominio.bilheteria;

public class LoteEsgotado extends RuntimeException {
    private final int disponivel;

    public LoteEsgotado(int disponivel) {
        super("O lote tem apenas " + disponivel + " unidade(s) disponível(is)");
        this.disponivel = disponivel;
    }

    public int disponivel() { return disponivel; }
}
