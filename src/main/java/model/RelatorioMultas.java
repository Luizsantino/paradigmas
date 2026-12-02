package model;

import java.util.List;

public class RelatorioMultas {
    private final List<DetalheMulta> detalhes;
    private final double valorTotal;

    public RelatorioMultas(List<DetalheMulta> detalhes, double valorTotal) {
        this.detalhes = detalhes;
        this.valorTotal = valorTotal;
    }

    public List<DetalheMulta> getDetalhes() {
        return detalhes;
    }

    public double getValorTotal() {
        return valorTotal;
    }
}
