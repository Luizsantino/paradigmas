import model.Biblioteca;
import model.DetalheMulta;
import model.Emprestimo;
import model.Livro;
import model.RelatorioMultas;
import model.Usuario;

import java.time.LocalDate;
import java.util.Map;

public class Main {
    public static void main(String[] args) {
        Biblioteca biblioteca = new Biblioteca();

        Livro l1 = new Livro("1", "Engenharia de Software", "Pressman", "Tecnologia");
        Livro l2 = new Livro("2", "Estruturas de Dados", "Cormen", "Tecnologia");
        Livro l3 = new Livro("3", "O Hobbit", "Tolkien", "Fantasia");

        biblioteca.cadastrarLivro(l1);
        biblioteca.cadastrarLivro(l2);
        biblioteca.cadastrarLivro(l3);

        Usuario u1 = new Usuario("101", "Luiz Santino", "2023001");
        Usuario u2 = new Usuario("102", "Ana Silva", "2023002");

        biblioteca.cadastrarUsuario(u1);
        biblioteca.cadastrarUsuario(u2);

        LocalDate hoje = LocalDate.of(2026, 10, 20);

        biblioteca.registrarEmprestimo("E1", "1", "101", hoje.minusDays(10), hoje.minusDays(3));
        biblioteca.registrarEmprestimo("E2", "2", "102", hoje.minusDays(5), hoje.minusDays(1));
        biblioteca.registrarEmprestimo("E3", "3", "101", hoje.minusDays(2), hoje.plusDays(5));

        System.out.println("=== CONSULTA DE LIVROS POR CATEGORIA (Tecnologia) ===");
        for (Livro livro : biblioteca.consultarLivrosPorCategoria("Tecnologia")) {
            System.out.println(livro.getTitulo() + " - " + livro.getAutor());
        }

        System.out.println("\n=== EMPRÉSTIMOS ATRASADOS EM " + hoje + " ===");
        for (Emprestimo e : biblioteca.consultarEmprestimosAtrasados(hoje)) {
            System.out.println(e.getIdentificador() + " | " + e.getUsuario().getNome() +
                    " | " + e.getLivro().getTitulo() + " | previsto: " + e.getDataPrevistaDevolucao());
        }

        System.out.println("\n=== REGRA: LIVRO JÁ EMPRESTADO ===");
        try {
            biblioteca.registrarEmprestimo("E4", "1", "102", hoje, hoje.plusDays(7));
        } catch (IllegalArgumentException ex) {
            System.out.println("Empréstimo recusado: " + ex.getMessage());
        }

        System.out.println("\n=== RELATÓRIO ANTES DA DEVOLUÇÃO ===");
        imprimirRelatorio(biblioteca.gerarRelatorioMultas(hoje));

        System.out.println("\n=== COMPARAÇÃO IMPERATIVO X FUNCIONAL ===");
        double imperativo = biblioteca.calcularMultasImperativo(hoje);
        double funcional = biblioteca.calcularMultasFuncional(hoje);
        System.out.println("Imperativo: R$ " + imperativo);
        System.out.println("Funcional: R$ " + funcional);
        System.out.println("Resultados equivalentes: " + (imperativo == funcional));

        System.out.println("\n=== ESTATÍSTICAS ANTES DA DEVOLUÇÃO ===");
        imprimirEstatisticas(biblioteca.obterEstatisticas(hoje));

        System.out.println("\n=== DEVOLUÇÃO DO EMPRÉSTIMO E1 ===");
        biblioteca.registrarDevolucao("E1", hoje);
        System.out.println("Livro \"" + l1.getTitulo() + "\" devolvido em " + hoje);

        System.out.println("\n=== RELATÓRIO APÓS A DEVOLUÇÃO ===");
        imprimirRelatorio(biblioteca.gerarRelatorioMultas(hoje));

        System.out.println("\n=== ESTATÍSTICAS APÓS A DEVOLUÇÃO ===");
        imprimirEstatisticas(biblioteca.obterEstatisticas(hoje));

        System.out.println("\n=== LIVRO DEVOLVIDO FICA DISPONÍVEL ===");
        Emprestimo novo = biblioteca.registrarEmprestimo("E4", "1", "102", hoje, hoje.plusDays(7));
        System.out.println("Empréstimo " + novo.getIdentificador() + " registrado para " + novo.getUsuario().getNome());
    }

    private static void imprimirRelatorio(RelatorioMultas relatorio) {
        for (DetalheMulta d : relatorio.getDetalhes()) {
            System.out.println("Usuario: " + d.getEmprestimo().getUsuario().getNome() +
                    " | Livro: " + d.getEmprestimo().getLivro().getTitulo() +
                    " | Dias de Atraso: " + d.getDiasAtraso() +
                    " | Multa: R$ " + d.getValorMulta());
        }
        System.out.println("Valor Total das Multas: R$ " + relatorio.getValorTotal());
    }

    private static void imprimirEstatisticas(Map<String, Object> stats) {
        System.out.println("Livros por Categoria: " + stats.get("livros_por_categoria"));
        System.out.println("Empréstimos por Usuário: " + stats.get("emprestimos_por_usuario"));
        System.out.println("Empréstimos Ativos: " + stats.get("quantidade_emprestimos_ativos"));
        System.out.println("Empréstimos Atrasados: " + stats.get("quantidade_emprestimos_atrasados"));
        System.out.println("Total em Multas: R$ " + stats.get("valor_total_multas"));
    }
}