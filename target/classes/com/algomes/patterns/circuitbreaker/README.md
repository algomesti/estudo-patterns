# Circuit Breaker Pattern

## O Problema

A plataforma chama uma API de IA para corrigir redações dos alunos.
Quando o serviço de IA fica instável, o que acontece sem proteção?

```java
// Chamada direta — sem proteção
public String corrigirRedacao(String texto) {
    return servicoIA.corrigir(texto); // se o serviço caiu, fica esperando o timeout
}
```

Cada chamada ao serviço fora do ar bloqueia uma thread até o timeout (30s em produção).

```
Usuário 1 → thread bloqueada por 30s → timeout → erro
Usuário 2 → thread bloqueada por 30s → timeout → erro
Usuário 3 → thread bloqueada por 30s → timeout → erro
...
Usuário 100 → pool de threads esgotado → sistema para de responder
```

**O sistema não sabe que o serviço está fora. Cada falha é descoberta só depois do timeout.**
**Nunca fail fast. Falhas em cascata até derrubar o sistema inteiro.**

---

## A Solução

O Circuit Breaker age como um disjuntor elétrico: quando detecta falhas acima de um
limite, abre o circuito e para de fazer chamadas que já sabe que vão falhar.

```
┌─────────────────────────────────────────────────────────────────┐
│                      Circuit Breaker                            │
│                                                                 │
│   ┌──────────┐   3 falhas    ┌──────────┐                      │
│   │          │ ─────────────▶│          │                      │
│   │  CLOSED  │               │   OPEN   │                      │
│   │          │◀──────────────│          │                      │
│   └──────────┘    sucesso    └──────────┘                      │
│         ▲         no teste        │                            │
│         │                    cooldown                          │
│         │                   (3 segundos)                       │
│         │                         ▼                            │
│         │                  ┌────────────┐                      │
│         └──────────────────│ HALF_OPEN  │                      │
│              sucesso       │            │                      │
│                            └────────────┘                      │
└─────────────────────────────────────────────────────────────────┘
```

### Os três estados

**CLOSED** — circuito fechado, tudo funcionando.
- Chamadas passam normalmente para o serviço
- Falhas são contadas
- Ao atingir o limite → transição para OPEN

**OPEN** — circuito aberto, serviço isolado.
- Chamadas são rejeitadas **imediatamente**, sem chamar o serviço
- Threads não bloqueiam, fail fast em microsegundos
- Após o cooldown → transição para HALF_OPEN

**HALF_OPEN** — testando recuperação.
- Uma única chamada de teste passa para o serviço
- Se sucesso → CLOSED (sistema recuperado)
- Se falha → OPEN novamente (serviço ainda indisponível)

---

## O Ponto Central

```java
public String executar(Supplier<String> chamada) {

    // Se OPEN: verifica se o cooldown passou
    if (estado == EstadoCircuito.OPEN) {
        if (System.currentTimeMillis() - momentoAbertura >= tempoRecuperacaoMs) {
            transicionarPara(EstadoCircuito.HALF_OPEN);
        } else {
            throw new RuntimeException("Circuit OPEN — chamada bloqueada"); // fail fast
        }
    }

    // CLOSED ou HALF_OPEN: tenta a chamada
    try {
        String resultado = chamada.get();
        onSucesso(); // zera falhas, vai para CLOSED
        return resultado;
    } catch (Exception e) {
        onFalha();  // incrementa falhas, abre se atingiu o limite
        throw new RuntimeException(e.getMessage());
    }
}
```

A lógica de `onFalha()` trata HALF_OPEN como caso especial — qualquer falha no estado de
teste reabre o circuito imediatamente, sem esperar acumular o limite de falhas novamente:

```java
private void onFalha() {
    falhasConsecutivas++;
    if (estado == EstadoCircuito.HALF_OPEN || falhasConsecutivas >= limiteFalhas) {
        momentoAbertura = System.currentTimeMillis();
        transicionarPara(EstadoCircuito.OPEN);
    }
}
```

---

## Consequências de Usar

| Situação                          | Sem Circuit Breaker                         | Com Circuit Breaker                         |
|-----------------------------------|---------------------------------------------|---------------------------------------------|
| Serviço externo fora do ar        | Cada chamada bloqueia thread por 30s        | Fail fast em microsegundos após 3 falhas    |
| 100 usuários simultâneos          | 100 threads bloqueadas = pool esgotado      | Respostas imediatas, pool preservado        |
| Detecção de falha                 | Descoberta só após o timeout de cada chamada| Detectada na 3ª falha consecutiva           |
| Recuperação do serviço            | Descobre só quando a chamada funcionar      | Verificada automaticamente após o cooldown  |
| Impacto em outras funcionalidades | Simulados param junto com correção de IA    | Apenas correção de IA degradada             |

---

## Como Executar

```bash
# Compilar o projeto
cd estudo/estudo-patterns
mvn compile -q

# Ver o problema (threads bloqueando — execução demora ~7.5s propositalmente)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.circuitbreaker.SemPattern" -q

# Ver a solução (estados CLOSED → OPEN → HALF_OPEN → CLOSED)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.circuitbreaker.ComPattern" -q
```

**Saída esperada do ComPattern:**
```
--- Fase 1: Sistema normal (CLOSED) ---
  ✓ [redacao_001] [IA] Redação analisada. Nota estimada: 8.5/10
  ✓ [redacao_002] [IA] Redação analisada. Nota estimada: 8.5/10

[INFRA] *** Serviço de IA entrou em outage! ***

--- Fase 2: Falhas acumulando (CLOSED → OPEN) ---
  ✗ [redacao_003] Timeout: serviço de IA não respondeu
  ✗ [redacao_004] Timeout: serviço de IA não respondeu
  [CircuitBreaker] CLOSED → OPEN
  ✗ [redacao_005] Timeout: serviço de IA não respondeu

--- Fase 3: Circuit OPEN — fail fast imediato ---
  ✗ [redacao_006] Circuit OPEN — chamada bloqueada. Nova tentativa em ~2s
  ✗ [redacao_007] Circuit OPEN — chamada bloqueada. Nova tentativa em ~1s

[Demo] Aguardando cooldown de 3s (OPEN → HALF_OPEN)...

[INFRA] *** Serviço de IA se recuperou! ***

--- Fase 4: Testando recuperação (HALF_OPEN) ---
  [CircuitBreaker] OPEN → HALF_OPEN
  [CircuitBreaker] HALF_OPEN → CLOSED
  ✓ [redacao_008] [IA] Redação analisada. Nota estimada: 8.5/10

--- Fase 5: Sistema normalizado (CLOSED) ---
  ✓ [redacao_009] [IA] Redação analisada. Nota estimada: 8.5/10
  ✓ [redacao_010] [IA] Redação analisada. Nota estimada: 8.5/10
```

---

## Circuit Breaker no Mundo Real

```
┌─────────────────────────────┬──────────────────────────────────────────────────────────────┐
│         Abstração           │                    Circuit Breaker                           │
├─────────────────────────────┼──────────────────────────────────────────────────────────────┤
│ Resilience4j (Java)         │ @CircuitBreaker(name = "servicoIA", fallbackMethod = "...")  │
│                             │ Implementação mais usada em Java/Spring Boot                 │
├─────────────────────────────┼──────────────────────────────────────────────────────────────┤
│ Hystrix (Netflix/legado)    │ Pioneiro no conceito, popularizou o pattern                 │
│                             │ Hoje substituído pelo Resilience4j                          │
├─────────────────────────────┼──────────────────────────────────────────────────────────────┤
│ Istio / Service Mesh        │ Circuit breaker na camada de infraestrutura                 │
│                             │ Sem precisar mudar código da aplicação                      │
├─────────────────────────────┼──────────────────────────────────────────────────────────────┤
│ AWS API Gateway             │ Throttling + circuit breaking nativo para APIs externas      │
└─────────────────────────────┴──────────────────────────────────────────────────────────────┘
```

Em Spring Boot com Resilience4j, a anotação faz todo o trabalho:

```java
@CircuitBreaker(name = "servicoIA", fallbackMethod = "corrigirComFallback")
public String corrigirRedacao(String texto) {
    return servicoIA.corrigir(texto);
}

// Executado automaticamente quando o circuit está OPEN
public String corrigirComFallback(String texto, Exception e) {
    return "Correção temporariamente indisponível. Sua redação foi salva e será processada em breve.";
}
```

---

## Diferença entre Circuit Breaker, Retry e Bulkhead

| Pattern         | Quando usar                                              | O que resolve                        |
|-----------------|----------------------------------------------------------|--------------------------------------|
| Circuit Breaker | Serviço externo com falhas consecutivas                  | Evita cascata de falhas              |
| Retry + Backoff | Falhas transitórias e esporádicas                        | Recuperação automática de falha única|
| Bulkhead        | Múltiplos tipos de carga num mesmo sistema               | Isola recursos por criticidade       |

> Os três se complementam: Retry tenta de novo, Circuit Breaker para de tentar, Bulkhead protege o resto do sistema enquanto isso.

---

## Relação com outros conceitos

**Fallback:** O que fazer quando o circuit está OPEN?
- Retornar dado do cache
- Retornar resposta padrão degradada
- Enfileirar para processar depois
- Retornar erro imediato com mensagem clara

**Métricas que o Circuit Breaker monitora na prática:**
- Taxa de erros (ex: abre se > 50% das últimas 10 chamadas falharam)
- Tempo de resposta (ex: abre se p95 > 5s)
- Número de falhas consecutivas (como neste exemplo)

---

## Frase de Impacto para a Entrevista

> "Circuit Breaker é sobre falhar rápido e se recuperar de forma controlada.
> Sem ele, um serviço externo instável bloqueia threads até o timeout — e com volume alto,
> isso esgota o pool e derruba funcionalidades que nem têm relação com a falha.
> O OPEN protege o sistema; o HALF_OPEN é a inteligência que evita que você fique OPEN pra sempre."
