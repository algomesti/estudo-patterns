# Retry + Backoff Exponencial

## O Problema

A API de pagamento falha esporadicamente por instabilidade de rede ou sobrecarga momentânea.
A primeira solução que vem à mente é simples: se falhou, tenta de novo.

```java
// Retry sem backoff — parece razoável, mas é perigoso
for (int i = 0; i < maxTentativas; i++) {
    try {
        return apiPagamento.processar(pedido);
    } catch (Exception e) {
        // tenta imediatamente, sem esperar
    }
}
```

O problema: quando um serviço está sob pressão, ele precisa de tempo para se recuperar.
Retry imediato é o oposto disso — você ataca o serviço no momento em que ele está mais frágil.

```
100 usuários recebem erro ao mesmo tempo
→ 100 usuários fazem retry imediato ao mesmo tempo
→ serviço recebe 100 requisições simultâneas enquanto tenta se recuperar
→ serviço afunda de vez
→ todos fazem retry novamente...
```

Isso se chama **tempestade de retry** (retry storm). O retry sem backoff pode transformar
uma instabilidade passageira em uma indisponibilidade total.

---

## A Solução

**Backoff exponencial:** o tempo de espera dobra a cada falha consecutiva.
**Jitter:** adiciona um valor aleatório ao tempo de espera.

```
Tentativa 1 → falha → espera  1s + jitter
Tentativa 2 → falha → espera  2s + jitter
Tentativa 3 → falha → espera  4s + jitter
Tentativa 4 → falha → desiste (máximo atingido)

Fórmula: baseMs × 2^(tentativa - 1) + random(0, baseMs)
```

O backoff dá tempo ao serviço para se recuperar.
O jitter evita que múltiplos clientes tentem exatamente no mesmo instante após o backoff.

```
┌─────────────────────────────────────────────────────────────────────┐
│                    Retry com Backoff Exponencial                    │
│                                                                     │
│  Chamada ──▶ [tenta] ──▶ sucesso ──▶ retorna resultado             │
│                  │                                                  │
│                falha                                                │
│                  │                                                  │
│                  ▼                                                  │
│         tentativas < max?                                           │
│           SIM ──▶ espera (baseMs × 2^n + jitter) ──▶ [tenta]      │
│           NÃO ──▶ lança exceção                                     │
└─────────────────────────────────────────────────────────────────────┘
```

---

## O Ponto Central

```java
public String executar(Supplier<String> chamada, int maxTentativas, long baseMs)
        throws InterruptedException {

    for (int tentativa = 1; tentativa <= maxTentativas; tentativa++) {
        try {
            return chamada.get(); // sucesso — sai do loop
        } catch (Exception e) {
            if (tentativa == maxTentativas) {
                throw new RuntimeException("Todas as " + maxTentativas + " tentativas falharam");
            }
            long espera = baseMs * (long) Math.pow(2, tentativa - 1);
            long jitter = (long) (Math.random() * baseMs);
            System.out.println("  Tentativa " + tentativa + " falhou. Aguardando "
                    + (espera + jitter) + "ms antes de tentar novamente...");
            Thread.sleep(espera + jitter);
        }
    }
    throw new RuntimeException("Não deveria chegar aqui");
}
```

**Por que o jitter importa?**
Sem jitter, com backoff exponencial puro, todos os clientes que falharam juntos
vão tentar novamente juntos — nos mesmos instantes (1s, 2s, 4s...). O jitter
quebra essa sincronização. É o detalhe que mostra que você já viu isso em produção.

---

## Consequências de Usar

| Situação                             | Sem Backoff                              | Com Backoff + Jitter                      |
|--------------------------------------|------------------------------------------|-------------------------------------------|
| Serviço com instabilidade passageira | Retry imediato afunda o serviço          | Espera progressiva permite recuperação    |
| 100 clientes em retry simultâneo     | 100 requisições ao mesmo instante        | Distribuídas no tempo pelo jitter         |
| Falha definitiva do serviço          | Tenta N vezes sem espera, retorna rápido | Tenta N vezes com espera, retorna devagar |
| Falha transitória (< 2s)             | Pode resolver na 2ª tentativa            | Resolve na 2ª tentativa após breve espera |

> **Atenção ao tradeoff:** backoff aumenta o tempo de resposta para o usuário quando
> há falha. Para falhas definitivas, você vai esperar `1 + 2 + 4 = 7s` antes de desistir.
> O número máximo de tentativas e o `baseMs` devem ser calibrados para o contexto.

---

## Como Executar

```bash
# Compilar o projeto
cd estudo/estudo-patterns
mvn compile -q

# Ver o problema (retry imediato — sem espera entre tentativas)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.retry.SemPattern" -q

# Ver a solução (backoff exponencial com jitter)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.retry.ComPattern" -q
```

---

## Retry no Mundo Real

```
┌──────────────────────────────┬───────────────────────────────────────────────────────────┐
│          Abstração           │                   Retry + Backoff                         │
├──────────────────────────────┼───────────────────────────────────────────────────────────┤
│ Resilience4j (Java)          │ @Retry(name = "apiPagamento")                             │
│                              │ Configurável: maxAttempts, waitDuration, backoff          │
├──────────────────────────────┼───────────────────────────────────────────────────────────┤
│ AWS SDK                      │ Retry automático com backoff exponencial nativo            │
│                              │ Configurável por cliente HTTP                             │
├──────────────────────────────┼───────────────────────────────────────────────────────────┤
│ Spring Retry                 │ @Retryable(maxAttempts = 3, backoff = @Backoff(...))      │
├──────────────────────────────┼───────────────────────────────────────────────────────────┤
│ Kafka Consumer               │ Retry com backoff nativo para mensagens com falha         │
│                              │ Dead Letter Topic após esgotar tentativas                 │
└──────────────────────────────┴───────────────────────────────────────────────────────────┘
```

Em Spring Boot com Resilience4j:

```java
@Retry(name = "apiPagamento", fallbackMethod = "pagamentoFallback")
public String processar(String pedido) {
    return apiPagamento.processar(pedido);
}

public String pagamentoFallback(String pedido, Exception e) {
    // enfileira para processar depois ou retorna erro amigável
    return "Pagamento temporariamente indisponível. Tente em alguns instantes.";
}
```

Configuração no `application.yml`:

```yaml
resilience4j.retry:
  instances:
    apiPagamento:
      maxAttempts: 4
      waitDuration: 1s
      enableExponentialBackoff: true
      exponentialBackoffMultiplier: 2
      enableRandomizedWait: true  # jitter
```

---

## Diferença entre Retry e Circuit Breaker

| Pattern         | Quando usar                                          | Comportamento                                      |
|-----------------|------------------------------------------------------|----------------------------------------------------|
| Retry + Backoff | Falhas **transitórias** e esporádicas                | Tenta de novo com espera crescente                 |
| Circuit Breaker | Falhas **consecutivas** — serviço provavelmente fora | Para de tentar, protege o sistema                  |

> **Na prática, os dois andam juntos:**
> Retry tenta recuperar falhas pontuais.
> Circuit Breaker abre quando as falhas persistem e o Retry não resolve.
> Um não substitui o outro — são camadas complementares de resiliência.

---

## Relação com SOLID

| Princípio              | Como o Retry ajuda                                                              |
|------------------------|---------------------------------------------------------------------------------|
| **Single Responsibility** | A lógica de retry fica em `RetryComBackoff`, separada da lógica de negócio  |
| **Open/Closed**        | Novas políticas de retry (linear, exponencial, fixo) sem mudar quem usa         |
| **Dependency Inversion** | Trabalha com `Supplier<String>` — não sabe o que está retentando              |

