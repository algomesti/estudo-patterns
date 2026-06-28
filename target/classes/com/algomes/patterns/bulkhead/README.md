# Bulkhead Pattern

## O Problema

A plataforma educacional tem dois tipos de operação bem diferentes:
- **Simulados:** críticos, aluno em tempo real, não pode travar
- **Relatórios:** pesados, professor pode esperar alguns segundos

A primeira implementação coloca tudo no mesmo pool de threads:

```java
  ExecutorService pool = Executors.newFixedThreadPool(10);

  pool.submit(() -> processarSimulado(aluno));   // crítico
  pool.submit(() -> gerarRelatorio(professor));  // pesado

  O que acontece quando 10 professores pedem relatório ao mesmo tempo?

  Pool de threads: 10 disponíveis

  Professor 1  → relatório (bloqueia thread por 30s)
  Professor 2  → relatório (bloqueia thread por 30s)
  ...
  Professor 10 → relatório (bloqueia thread por 30s)
                            ↓
                pool esgotado — 10/10 threads ocupadas
                            ↓
  Aluno 1 → simulado → aguardando na fila... timeout
  Aluno 2 → simulado → aguardando na fila... timeout

  Relatório e simulado não têm relação nenhuma — mas afundam juntos.
  Isso é falha em cascata por ausência de isolamento.
```
## A Solução

  Bulkhead vem da engenharia naval: navios têm compartimentos estanques
  (anteparos) para que uma avaria não afunde o todo.

  Aqui: pools de threads separados por criticidade. Cada pool tem seu próprio
  limite de recursos e não interfere no outro.

```
  ┌──────────────────────────────────────────────────────────┐
  │                        Plataforma                        │
  │ ┌──────────────────────────┐ ┌─────────────────────────┐ │
  │ │   Bulkhead SIMULADOS     │ │   Bulkhead RELATORIOS   │ │
  │ │   (6 threads dedicadas)  │ │   (4 threads dedicadas) │ │
  │ │                          │ │                         │ │
  │ │  ▓▓▓▓▓▓ livre            │ │  ▓▓▓▓ LOTADO            │ │
  │ │                          │ │  → rejeita imediato     │ │
  │ │  simulados respondem     │ │  → relatórios degradam  │ │
  │ │  normalmente             │ │  → simulados intactos   │ │
  │ └──────────────────────────┘ └─────────────────────────┘ │
  └──────────────────────────────────────────────────────────┘
```

  Relatórios lotam o pool deles → simulados não são afetados.
  Bulkhead de relatórios rejeita imediatamente quando cheio — sem fila ilimitada.


## O Ponto Central

```java
  // ThreadPoolExecutor com fila limitada e política de rejeição imediata
  public Bulkhead(String nome, int maxThreads) {
      this.nome = nome;
      this.pool = new ThreadPoolExecutor(
          maxThreads,                    // corePoolSize
          maxThreads,                    // maximumPoolSize
          0L, TimeUnit.MILLISECONDS,
          new ArrayBlockingQueue<>(1),   // fila mínima — sem buffer infinito
          new ThreadPoolExecutor.AbortPolicy() // rejeita imediato se lotado
      );
  }

  public Future<String> submeter(Callable<String> tarefa) {
      try {
          return pool.submit(tarefa);
      } catch (RejectedExecutionException e) {
          throw new RuntimeException("[" + nome + "] Bulkhead cheio — requisição rejeitada");
      }
  }
```
  Sem o AbortPolicy e a fila limitada, o pool aceitaria requisições indefinidamente
  na fila — voltando ao mesmo problema do pool compartilhado.

## Consequências de Usar

```
  ┌──────────────────────────────────────┬───────────────────────────────────────┬───────────────────────────────────────────┐
  │               Situação               │             Sem Bulkhead              │               Com Bulkhead                │
  ├──────────────────────────────────────┼───────────────────────────────────────┼───────────────────────────────────────────┤
  │ 10 relatórios simultâneos            │ Ocupam todas as threads do sistema    │ Ocupam só o pool de relatórios            │
  ├──────────────────────────────────────┼───────────────────────────────────────┼───────────────────────────────────────────┤
  │ Aluno tenta simulado com pool lotado │ Aguarda na fila → timeout             │ Pool de simulados livre → responde rápido │
  ├──────────────────────────────────────┼───────────────────────────────────────┼───────────────────────────────────────────┤
  │ Relatório rejeitado                  │ Não acontece — fila cresce sem limite │ Rejeição imediata com mensagem clara      │
  ├──────────────────────────────────────┼───────────────────────────────────────┼───────────────────────────────────────────┤
  │ Falha em cascata                     │ Um tipo de operação derruba o outro   │ Compartimentos estanques — isolamento     │
  └──────────────────────────────────────┴───────────────────────────────────────┴───────────────────────────────────────────┘
```

## Bulkhead no Mundo Real

```
  ┌──────────────────────────────┬────────────────────────────────────────────────────────┐
  │          Abstração           │                      Bulkhead                          │
  ├──────────────────────────────┼────────────────────────────────────────────────────────┤
  │ Resilience4j (Java)          │ @Bulkhead(name = "simulados", type = THREADPOOL)       │
  │                              │ Configura maxThreadPoolSize e maxWaitDuration          │
  ├──────────────────────────────┼────────────────────────────────────────────────────────┤
  │ Istio / Service Mesh         │ connectionPool e outlierDetection por rota             │
  │                              │ Bulkhead na camada de infraestrutura, sem mudar código │
  ├──────────────────────────────┼────────────────────────────────────────────────────────┤
  │ AWS Lambda                   │ Reserved Concurrency por função                        │
  │                              │ Garante que funções críticas sempre têm capacidade     │
  ├──────────────────────────────┼────────────────────────────────────────────────────────┤
  │ Kubernetes                   │ ResourceQuota e LimitRange por namespace               │
  │                              │ CPU/memória isolados por tipo de workload              │
  └──────────────────────────────┴────────────────────────────────────────────────────────┘
```

###   Em Spring Boot com Resilience4j:

```java
@Bulkhead(name = "simulados", type = Bulkhead.Type.THREADPOOL, fallbackMethod = "simuladoFallback")
public CompletableFuture<String> processarSimulado(String alunoId) {
    return CompletableFuture.supplyAsync(() -> simuladoService.processar(alunoId));
}

public CompletableFuture<String> simuladoFallback(String alunoId, Exception e) {
    return CompletableFuture.completedFuture("Sistema temporariamente sobrecarregado.");
}
```

## Diferença entre Bulkhead, Circuit Breaker e Retry

```
  ┌─────────────────┬──────────────────────────────────────────────┬───────────────────────────────────────────┐
  │     Pattern     │                Protege contra                │                 Como age                  │
  ├─────────────────┼──────────────────────────────────────────────┼───────────────────────────────────────────┤
  │ Bulkhead        │ Esgotamento de recursos por um tipo de carga │ Isola pools — um não consome o outro      │
  ├─────────────────┼──────────────────────────────────────────────┼───────────────────────────────────────────┤
  │ Circuit Breaker │ Falhas em cascata de serviço externo         │ Para de chamar o serviço quando está fora │
  ├─────────────────┼──────────────────────────────────────────────┼───────────────────────────────────────────┤
  │ Retry + Backoff │ Falhas transitórias                          │ Tenta novamente com espera crescente      │
  └─────────────────┴──────────────────────────────────────────────┴───────────────────────────────────────────┘
```
Os três são camadas complementares. Numa arquitetura resiliente, você usa os três juntos.
  
## Relação com SOLID   

```
  ┌───────────────────────┬───────────────────────────────────────────────────────────────────┐
  │       Princípio       │                       Como o Bulkhead ajuda                       │
  ├───────────────────────┼───────────────────────────────────────────────────────────────────┤
  │ Single Responsibility │ Cada Bulkhead gerencia um único tipo de recurso                   │
  ├───────────────────────┼───────────────────────────────────────────────────────────────────┤
  │ Open/Closed           │ Novos tipos de operação = novo Bulkhead, sem tocar nos existentes │
  └───────────────────────┴───────────────────────────────────────────────────────────────────┘
```
---

- Bulkhead é sobre particionamento de recursos — como num navio, um compartimento alagado não afunda o todo. 
- 0 Sem ele, um relatório pesado pode derrubar o simulado de um aluno que não tem nada a ver com  aquele relatório.  
- O isolamento é o que garante que a degradação de uma funcionalidade não vire indisponibilidade total.

---  