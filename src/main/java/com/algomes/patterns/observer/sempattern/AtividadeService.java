package com.algomes.patterns.observer.sempattern;

public class AtividadeService {

    // Toda vez que um novo sistema precisar ser notificado → abre aqui e modifica.
    // Toda vez que quiser desligar um sistema em runtime  → abre aqui e modifica.
    // Toda vez que a ordem das notificações mudar        → abre aqui e modifica.
    // Open/Closed Principle violado: nunca está fechada para modificação.

    public void concluirAtividade(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println(">>> Atividade '" + nomeAtividade + "' concluída por " + nomeAluno + " | nota: " + nota);

        atualizarRanking(nomeAluno, nota);
        gerarRelatorio(nomeAluno, nomeAtividade, nota);
        conferirBadge(nomeAluno, nomeAtividade, nota);
        registrarAnalytics(nomeAluno, nomeAtividade, nota);

        // surgiu sistema de recomendação? adicionar linha aqui.
        // integração com app dos pais? adicionar linha aqui.
        // cada demanda nova aumenta esta classe e o risco de regressão.
    }

    private void atualizarRanking(String nomeAluno, double nota) {
        System.out.println("  [Ranking]   Atualizando posição de " + nomeAluno + " com nota " + nota);
    }

    private void gerarRelatorio(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println("  [Relatório] Registrando '" + nomeAtividade + "' de " + nomeAluno + " para o professor");
    }

    private void conferirBadge(String nomeAluno, String nomeAtividade, double nota) {
        if (nota >= 9.0) {
            System.out.println("  [Badge]     " + nomeAluno + " ganhou badge de excelência em '" + nomeAtividade + "'!");
        } else {
            System.out.println("  [Badge]     " + nomeAluno + " ainda não atingiu nota para badge");
        }
    }

    private void registrarAnalytics(String nomeAluno, String nomeAtividade, double nota) {
        System.out.println("  [Analytics] evento: aluno=" + nomeAluno + ", atividade=" + nomeAtividade + ", nota=" + nota);
    }
}

