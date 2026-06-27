# Observer Pattern

## O Problema

Aluno conclui uma atividade em uma plataforma. O sistema precisa:
- Atualizar o ranking de desempenho
- Gerar entrada no relatório do professor
- Verificar e conceder badges de conquista
- Registrar evento no sistema de analytics

A primeira solução é direta: a classe responsável por concluir a atividade chama cada um desses sistemas:

```java
public void concluirAtiv(String nomeAluno, String nomeAtiv, double nota) {

  atualizarRanking(nomeAluno, nota);
  gerarRelatorio(nomeAluno, nomeAtividade, nota);
  conferirBadge(nomeAluno, nomeAtividade, nota);
  registrarAnalytics(nomeAluno, nomeAtividade, nota);

}
```
  
**Parece simples. O problema aparece quando o sistema cresce:**

  - Novo sistema surge (recomendação de conteúdo, notificação para os pais)? Você abre esta classe e mexe.
  - Badge em manutenção e precisa ser desligado temporariamente? Você abre esta classe e mexe.
  - A ordem das notificações precisa mudar? Você abre esta classe e mexe.
  - Quer testar o ranking isolado, sem disparar analytics? Não consegue — estão todos acoplados.

Cada modificação nessa classe é um risco de regressão para as outras quatro funcionalidades.
Isso viola o Open/Closed Principle: a classe nunca está "fechada para modificação".


## A Solução

O Observer separa quem publica o evento de quem reage a ele.

```
  ┌─────────────────────────────────────────────────────────┐
  │ <<interface>>                                           │
  │ ObservadorAtividade                                     │
  │     + onAtividadeConcluida (                            │
  │         nomeAluno: String,                              │
  │         nomeAtividade: String,                          │
  │         nota: double                                    │
  │     ): void                                             │
  └─────────────────────────────────────────────────────────┘
        ▲               ▲             ▲              ▲
        │               │             │              │
  ┌─────────────┐ ┌───────────┐ ┌───────────┐ ┌─────────────┐
  │ Atualizador │ │  Gerador  │ │ Concessor │ │ Registrador │
  │  Ranking    │ │ Relatorio │ │   Badge   │ │  Analytics  │
  └─────────────┘ └───────────┘ └───────────┘ └─────────────┘
  ┌─────────────────────────────────────────────────────────┐
  │ Atividade  (Subject)                                    │
  │     - observadores: List<ObservadorAtividade>           │
  │     + adicionarObservador(o): void                      │
  │     + removerObservador(o): void                        │
  │     + concluir(aluno, atividade, nota): void            │
  │     → notifica todos os observadores                    │
  └─────────────────────────────────────────────────────────┘
```

  ### Três papéis:

  - **Subject (Atividade)**: mantém a lista de observadores e dispara o evento. Não sabe quem vai reagir.
  - **Observer (ObservadorAtividade)**: contrato que todo interessado deve implementar.
  - **Concrete Observers:** cada sistema reage ao evento da forma que precisa.

  
#### O Ponto Central

Atividade não sabe quem vai reagir — apenas notifica todos

```java
    public void concluir(String nomeAluno, String nomeAtividade, double nota) {
        for (ObservadorAtividade o : observadores) {
            o.onAtividadeConcluida(nomeAluno, nomeAtividade, nota);
        }
    }
```
  Adicionar o sistema de recomendação?
  → Criar RecomendadorConteudo implements ObservadorAtividade e registrar. Zero mudança no resto.

  Desligar badge em manutenção?
  → atividade.removerObservador(badge). Zero mudança no resto.


#### Consequências de usar

```
  ┌────────────────────────────────┬─────────────────────────────────────────────┬────────────────────────────────────────┐
  │                                │                Sem Observer                 │              Com Observer              │
  ├────────────────────────────────┼─────────────────────────────────────────────┼────────────────────────────────────────┤
  │ Novo sistema de notificação    │ Modifica AtividadeService                   │ Nova classe, registra e pronto         │
  ├────────────────────────────────┼─────────────────────────────────────────────┼────────────────────────────────────────┤
  │ Desligar um sistema em runtime │ Comentar código ou flag manual              │ removerObservador()                    │
  ├────────────────────────────────┼─────────────────────────────────────────────┼────────────────────────────────────────┤
  │ Testar ranking isolado         │ Impossível sem mockar os outros             │ Registra só o ranking                  │
  ├────────────────────────────────┼─────────────────────────────────────────────┼────────────────────────────────────────┤
  │ Risco de regressão ao mexer    │ Alto — uma classe, quatro responsabilidades │ Baixo — cada observador é independente │
  ├────────────────────────────────┼─────────────────────────────────────────────┼────────────────────────────────────────┤
  │ Ordem das notificações         │ Hard-coded na sequência de chamadas         │ Controlada pela ordem de registro      │
  └────────────────────────────────┴─────────────────────────────────────────────┴────────────────────────────────────────┘
```
  
#### Observer no mundo real

Observer é a fundação de tudo que é event-driven:
```
  ┌────────────────────────────────┬───────────────────────────────────┐
  │           Abstração            │         Observer clássico         │
  ├────────────────────────────────┼───────────────────────────────────┤
  │ Kafka / RabbitMQ               │ Publisher → Consumers             │
  ├────────────────────────────────┼───────────────────────────────────┤
  │ EventListener do Spring        │ @EventListener = Observer         │
  ├────────────────────────────────┼───────────────────────────────────┤
  │ addEventListener do JavaScript │ DOM Event = Subject               │
  ├────────────────────────────────┼───────────────────────────────────┤
  │ Webhooks                       │ HTTP POST para todos os inscritos │
  └────────────────────────────────┴───────────────────────────────────┘
```
    "Observer é a fundação de sistemas orientados a evento. No mundo de microserviços, é o pattern que vira Kafka."

  
#### Relação com SOLID

```
  ┌───────────────────────┬──────────────────────────────────────────────────────────────────────────────────────┐
  │       Princípio       │                                Como o Observer ajuda                                 │
  ├───────────────────────┼──────────────────────────────────────────────────────────────────────────────────────┤
  │ Open/Closed           │ Novo observador = nova classe, AtividadeService nunca é tocada                       │
  ├───────────────────────┼──────────────────────────────────────────────────────────────────────────────────────┤
  │ Single Responsibility │ Cada observador tem uma única razão para mudar                                       │
  ├───────────────────────┼──────────────────────────────────────────────────────────────────────────────────────┤
  │ Dependency Inversion  │ Atividade depende da interface ObservadorAtividade, não das implementações concretas │
  └───────────────────────┴──────────────────────────────────────────────────────────────────────────────────────┘
```

