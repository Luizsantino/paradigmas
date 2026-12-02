package model;

public class DetalheMulta {
    private final Emprestimo emprestimo;
    private final long diasAtraso;
    private final double valorMulta;

    public DetalheMulta(Emprestimo emprestimo, long diasAtraso, double valorMulta) {
        this.emprestimo = emprestimo;
        this.diasAtraso = diasAtraso;
        this.valorMulta = valorMulta;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public long getDiasAtraso() {
        return diasAtraso;
    }

    public double getValorMulta() {
        return valorMulta;
    }
}