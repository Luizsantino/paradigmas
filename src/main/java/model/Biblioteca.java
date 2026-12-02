package model;

import service.FuncoesPurasService;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

public class Biblioteca {
    private static final double MULTA_DIARIA = 2.0;

    private final List<Livro> livros;
    private final List<Usuario> usuarios;
    private final List<Emprestimo> emprestimos;

    public Biblioteca() {
        this.livros = new ArrayList<>();
        this.usuarios = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
    }
    public void cadastrarLivro(Livro livro) {
        this.livros.add(livro);
    }

    public void cadastrarUsuario(Usuario usuario) {
        this.usuarios.add(usuario);
    }

    public  Emprestimo registrarEmprestimo(String identificador, String idLivro, String idUsuario, LocalDate dataEmprestimo, LocalDate dataPrevista) {
        Livro livro = this.livros.stream()
                .filter(l -> l.getIdentificador().equals(idLivro))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Livro não encontrado."));

        Usuario usuario = this.usuarios.stream()
                .filter(u -> u.getIdentificador().equals(idUsuario))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado."));

        boolean emprestado = this.emprestimos.stream()
                .anyMatch(e -> e.getLivro().getIdentificador().equals(idLivro) && e.getDataEfetivaDevolucao() == null);

        if (emprestado) {
            throw new IllegalArgumentException("O livro já está emprestado para outro usuário.");
        }
        Emprestimo emp = new Emprestimo(identificador, livro, usuario, dataEmprestimo, dataPrevista);
        this.emprestimos.add(emp);
        return emp;
    }

    public void registrarDevolucao(String idEmprestimo, LocalDate dataDevolucao) {
        Emprestimo emp = this.emprestimos.stream()
                .filter(e -> e.getIdentificador().equals(idEmprestimo))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Empréstimo não encontrado."));
        emp.setDataEfetivaDevolucao(dataDevolucao);
    }

    public List<Livro> consultarLivrosPorCategoria(String categoria) {
        return FuncoesPurasService.filtrarLivrosPorCategoriaPura(this.livros, categoria);
    }

    public List<Emprestimo> consultarEmprestimosAtrasados(LocalDate dataReferencia) {
        return FuncoesPurasService.filtrarEmprestimosAtrasadosPura(this.emprestimos, dataReferencia);
    }

    public RelatorioMultas gerarRelatorioMultas(LocalDate dataReferencia) {
        return FuncoesPurasService.gerarRelatorioMultasPura(this.emprestimos, dataReferencia, MULTA_DIARIA);
    }

    public Map<String, Object> obterEstatisticas(LocalDate dataReferencia) {
        Map<String, Long> livrosPorCat = FuncoesPurasService.calcularQuantidadePorCategoriaFuncional(this.livros);

        BiFunction<Map<String, Long>, Usuario, Map<String, Long>> contarPorUsuario = (acc, u) -> {
            long qtd = this.emprestimos.stream()
                    .reduce(0L, (subAcc, e) -> subAcc + (e.getUsuario().getIdentificador().equals(u.getIdentificador()) ? 1L : 0L), Long::sum);
            Map<String, Long> novoMapa = new HashMap<>(acc);
            novoMapa.put(u.getMatricula(), qtd);
            return novoMapa;
        };

        Map<String, Long> emprestimosPorUsuario = this.usuarios.stream()
                .reduce(new HashMap<>(), contarPorUsuario, (m1, m2) -> {
                    m1.putAll(m2);
                    return m1;
                });
        long qtdAtivos = this.emprestimos.stream()
                .filter(e -> e.getDataEfetivaDevolucao() == null)
                .count();

        long qtdAtrasados = FuncoesPurasService.filtrarEmprestimosAtrasadosPura(this.emprestimos, dataReferencia).size();

        RelatorioMultas relatorio = gerarRelatorioMultas(dataReferencia);

        Map<String, Object> estatisticas = new HashMap<>();
        estatisticas.put("livros_por_categoria", livrosPorCat);
        estatisticas.put("emprestimos_por_usuario", emprestimosPorUsuario);
        estatisticas.put("quantidade_emprestimos_ativos", qtdAtivos);
        estatisticas.put("quantidade_emprestimos_atrasados", qtdAtrasados);
        estatisticas.put("valor_total_multas", relatorio.getValorTotal());

        return estatisticas;
    }

    public double calcularMultasImperativo(LocalDate dataReferencia) {
        double total = 0.0;
        for (Emprestimo e : this.emprestimos) {
            if (e.getDataEfetivaDevolucao() == null && e.getDataPrevistaDevolucao().isBefore(dataReferencia)) {
                long dias = ChronoUnit.DAYS.between(e.getDataPrevistaDevolucao(), dataReferencia);
                total += FuncoesPurasService.calcularMultaPura(dias, MULTA_DIARIA);
            }
        }
        return total;
    }

    public double calcularMultasFuncional(LocalDate dataReferencia) {
        return this.emprestimos.stream()
                .filter(e -> e.getDataEfetivaDevolucao() == null)
                .filter(e -> e.getDataPrevistaDevolucao().isBefore(dataReferencia))
                .map(e -> FuncoesPurasService.calcularMultaPura(
                        ChronoUnit.DAYS.between(e.getDataPrevistaDevolucao(), dataReferencia), MULTA_DIARIA))
                .reduce(0.0, Double::sum);
    }
}