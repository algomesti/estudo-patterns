# Factory Method Pattern

## O Problema

Você tem um sistema que precisa enviar notificações por diferentes canais.
A primeira versão parece simples:

```java
public void notificar(String tipo, String mensagem) {
    if (tipo.equals("EMAIL")) {
        EmailNotificacao n = new EmailNotificacao();
        n.enviar(mensagem);   
    } else if (tipo.equals("SMS")) {
        SMSNotificacao n = new SMSNotificacao();
        n.enviar(mensagem);
    } else if (tipo.equals("PUSH")) {
        PushNotificacao n = new PushNotificacao();
        n.enviar(mensagem);
    }
}
```

O `new` espalhado pelo código cria acoplamento direto com as implementações concretas.
Toda vez que um novo canal surgir, você abre essa classe e mexe nela.
O problema não é o comportamento — é a criação do objeto estar no lugar errado.

---

## A Solução — Estrutura do Pattern

```
┌──────────────────────────────────────────────┐
│              <<interface>>                    │
│              Notificacao                      │
│  + enviar(mensagem: String): void             │
└──────────────────────────────────────────────┘
        ▲               ▲               ▲
        │               │               │
┌──────────────┐ ┌─────────────┐ ┌────────────┐
│    Email     │ │     SMS     │ │    Push    │
│  Notificacao │ │ Notificacao │ │ Notificacao│
└──────────────┘ └─────────────┘ └────────────┘

┌──────────────────────────────────────────────┐
│       <<abstract>> NotificacaoFactory         │
│  + criarNotificacao(): Notificacao  ← abstrato│
│  + notificar(mensagem: String): void          │
│    → chama criarNotificacao() internamente    │
└──────────────────────────────────────────────┘
        ▲               ▲               ▲
        │               │               │
┌──────────────┐ ┌─────────────┐ ┌────────────┐
│ EmailFactory │ │  SMSFactory │ │PushFactory │
└──────────────┘ └─────────────┘ └────────────┘
```

O método `notificar()` na classe abstrata não sabe qual objeto vai usar —
apenas chama `criarNotificacao()` e delega. Cada subclasse decide o que criar:

```java
// Na classe abstrata — não sabe quem vai ser criado
public void notificar(String mensagem) {
    Notificacao n = criarNotificacao();  // ← factory method
    n.enviar(mensagem);
}

// Na subclasse — decide quem criar
public class EmailFactory extends NotificacaoFactory {
    public Notificacao criarNotificacao() {
        return new EmailNotificacao();
    }
}
```

---

## Três abordagens, mesma ideia

| Abordagem | Respeita OCP? | Como adicionar novo canal |
|-----------|:---:|---|
| `SemPattern` | ❌ | Edita o if/else |
| `map/` Map+Supplier | ❌ | Edita o mapa na factory |
| `gof/` Factory Method GoF | ✅ | Nova classe, zero alterações |
| `serviceloader/` ServiceLoader | ✅ | Nova classe + linha no META-INF |

---

## Diferença entre Factory Method e Strategy

| | Strategy | Factory Method |
|---|---|---|
| **Foco** | Trocar o comportamento de um objeto | Encapsular a criação de um objeto |
| **Pergunta** | "Como este objeto deve agir?" | "Quem cria este objeto e como?" |
| **Troca** | Algoritmo em runtime | Implementação concreta na criação |

---

## Relação com SOLID

| Princípio | Como o Factory Method ajuda |
|---|---|
| Open/Closed | Novo canal = nova Factory + novo Product, sem modificar existentes |
| Dependency Inversion | Quem usa depende de `Notificacao` (interface), não de `EmailNotificacao` |
| Single Responsibility | Responsabilidade de criar fica na Factory, não em quem usa |

---

## Como executar

> Compile o projeto antes de rodar qualquer exemplo:
> ```bash
> cd estudo/patterns
> mvn compile -q
> ```

### Sem Pattern — if/else direto

```bash
# Enviar por EMAIL
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.SemPattern" -Dexec.args="EMAIL" -q

# Enviar por SMS
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.SemPattern" -Dexec.args="SMS" -q

# Enviar por PUSH
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.SemPattern" -Dexec.args="PUSH" -q
```

### Com Pattern — GoF (Factory Method clássico)

Demonstra os três canais de uma vez. Nenhum if/else no main.

```bash
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.gof.ComPatternGoF" -q
```

### Com Pattern — Map + Supplier

```bash
# Enviar por EMAIL
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.map.ComPatternMap" -Dexec.args="EMAIL" -q

# Enviar por SMS
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.map.ComPatternMap" -Dexec.args="SMS" -q

# Enviar por PUSH
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.map.ComPatternMap" -Dexec.args="PUSH" -q
```

### Com Pattern — ServiceLoader (OCP via configuração)

```bash
# Enviar por EMAIL
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.serviceloader.ComPatternServiceLoader" -Dexec.args="EMAIL" -q

# Enviar por SMS
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.serviceloader.ComPatternServiceLoader" -Dexec.args="SMS" -q

# Enviar por PUSH
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.serviceloader.ComPatternServiceLoader" -Dexec.args="PUSH" -q

# Enviar por WHATSAPP (canal adicionado sem alterar nenhuma factory!)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.factorymethod.serviceloader.ComPatternServiceLoader" -Dexec.args="WHATSAPP" -q
```

---

## Para a entrevista

> "Factory Method é sobre tirar o `new` do lugar errado. Quem consome uma
> notificação não precisa saber como ela é construída — essa decisão pertence
> à Factory. Isso permite trocar Email por qualquer outro canal sem tocar
> em quem envia."

---

## Desafio

Crie os arquivos em `src/main/java/com/algomes/patterns/factorymethod/`.

**Parte 1 — SemPattern.java**

Implemente um método `notificar(String tipo, String mensagem)` usando if/else que:
- Cria diretamente `EmailNotificacao`, `SMSNotificacao` ou `PushNotificacao`
- Chama `enviar(mensagem)` em cada uma

No main, aceite o tipo como argumento e envie a mensagem `"Sua prova começa em 30 minutos!"`.

Sinta o problema: o que você precisaria mudar para adicionar `WhatsAppNotificacao`?

**Parte 2 — ComPatternGoF.java**

Implemente usando Factory Method GoF. Você vai precisar de:

1. Interface `Notificacao` com método `enviar(String mensagem)` e `getTipo()`
2. Três implementações: `EmailNotificacao`, `SmsNotificacao`, `PushNotificacao`
3. Classe abstrata `NotificacaoFactory` com:
   - Método abstrato `criarNotificacao(): Notificacao` ← o factory method
   - Método concreto `notificar(String mensagem)` que chama `criarNotificacao()` e depois `enviar()`
4. Três factories concretas: `EmailFactory`, `SmsFactory`, `PushFactory`
5. `main` que cria cada factory e chama `notificar()` sem nenhum if/else

Teste final: adicione `WhatsAppFactory`. Perceba que não tocou em nenhuma classe existente.
