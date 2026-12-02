package service;

import model.DetalheMulta;
import model.Emprestimo;
import model.Livro;
import model.RelatorioMultas;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;

public class FuncoesPurasService {

    public static double calcularMultaPura(long diasAtraso, double valorDiario) {
        if (diasAtraso <= 0){
            return 0.0;
        }
        return diasAtraso * valorDiario;
    }

    public static List<Livro> filtrarLivrosPorCategoriaPura(List<Livro> livros, String categoria) {
        return livros.stream()
                .filter(l -> l.getCategoria().equalsIgnoreCase(categoria))
                .collect(Collectors.toUnmodifiableList());
    }

    public static List<Emprestimo> filtrarEmprestimosAtrasadosPura(List<Emprestimo> emprestimos, LocalDate dataReferencia) {
        Predicate<Emprestimo> estaAtivo = e -> e.getDataEfetivaDevolucao() == null;
        Predicate<Emprestimo> estaAtrasado = e -> e.getDataPrevistaDevolucao().isBefore(dataReferencia);

        return emprestimos.stream()
                .filter(estaAtivo.and(estaAtrasado))
                .collect(Collectors.toUnmodifiableList());
    }

    public static RelatorioMultas gerarRelatorioMultasPura(List<Emprestimo> emprestimos, LocalDate dataReferencia, double valorDiario) {
        List<Emprestimo> atrasados = filtrarEmprestimosAtrasadosPura(emprestimos, dataReferencia);

        Function<Emprestimo, DetalheMulta> calcularDetalhe = e -> {
            long dias = ChronoUnit.DAYS.between(e.getDataPrevistaDevolucao(), dataReferencia);
            double multa = calcularMultaPura(dias, valorDiario);
            return  new DetalheMulta(e, dias, multa);
        };

        List<DetalheMulta> detalhes = atrasados.stream()
                .map(calcularDetalhe)
                .collect(Collectors.toUnmodifiableList());

        double total = detalhes.stream()
                .reduce(0.0, (acc, item) -> acc + item.getValorMulta(), Double::sum);
        return new RelatorioMultas(detalhes, total);
    }

    public static Map<String, Long> calcularQuantidadePorCategoriaFuncional(List<Livro> livros) {
        List<String> categoriasUnicas = livros.stream()
                .map(l -> l.getCategoria().toLowerCase())
                .distinct()
                .collect(Collectors.toList());

        BiFunction<Map<String, Long>, String, Map<String, Long>> adicionarContagem = (acc, cat) -> {
            long qtd = livros.stream()
                    .reduce(0L, (subAcc, l) -> subAcc + (l.getCategoria().equalsIgnoreCase(cat) ? 1L : 0L), Long::sum);
            Map<String, Long> novoMapa = new HashMap<>(acc);
            novoMapa.put(cat, qtd);
            return novoMapa;
        };

        return categoriasUnicas.stream()
                .reduce(new HashMap<>(), adicionarContagem, (m1, m2) -> {
                    m1.putAll(m2);
                    return m1;
                });
    }
}
