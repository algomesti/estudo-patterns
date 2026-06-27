# Decorator Pattern

## O Problema

Você tem um processador de redação que pode aplicar diferentes análises sobre o texto:
- Contagem de palavras
- Detecção de plágio
- Correção ortográfica

A primeira solução natural é usar herança — uma subclasse para cada combinação:

```
ProcessadorRedacao (base)
├── ProcessadorComContagem
├── ProcessadorComPlagio
├── ProcessadorComOrtografia
├── ProcessadorComContagemEPlagio
├── ProcessadorComContagemEOrtografia
├── ProcessadorComPlagioEOrtografia
└── ProcessadorCompleto
```

**3 funcionalidades → 7 classes. O número cresce como 2ⁿ − 1.**

Além disso, a lógica de contagem de palavras está duplicada em quatro classes diferentes.
Corrigir um bug nela exige tocar em quatro lugares ao mesmo tempo.

---

## A Solução

O Decorator envolve um objeto com outro objeto da mesma interface, adicionando comportamento
sem criar subclasses combinatórias. São quatro peças:

```
┌──────────────────────────────────────────────────────────────┐
│                       <<interface>>                          │
│                    ProcessadorRedacao                        │
│              + processar(texto: String): String              │
└──────────────────────────────────────────────────────────────┘
        ▲                           ▲
        │                           │
┌───────────────────┐   ┌───────────────────────────────────┐
│  ProcessadorBase  │   │      ProcessadorDecorator         │
│                   │   │  - delegado: ProcessadorRedacao   │
│  (componente      │   │  + processar(texto): String       │
│   concreto)       │   │    → chama delegado.processar()   │
└───────────────────┘   └───────────────────────────────────┘
                                    ▲
                    ┌───────────────┼───────────────┐
                    │               │               │
       ┌────────────────┐  ┌──────────────┐  ┌──────────────────┐
       │   Contagem     │  │  Deteccao    │  │    Correcao      │
       │   Palavras     │  │   Plagio     │  │  Ortografica     │
       │   Decorator    │  │  Decorator   │  │   Decorator      │
       └────────────────┘  └──────────────┘  └──────────────────┘
```

### Os quatro papéis

- **Component (interface):** `ProcessadorRedacao` — contrato que todos respeitam.
- **Concrete Component:** `ProcessadorBase` — implementação mínima, sem adornos.
- **Base Decorator:** `ProcessadorDecorator` — mantém referência ao componente envolvido e delega por padrão.
- **Concrete Decorators:** cada um chama `delegado.processar()` e adiciona seu próprio comportamento.

---

## O Ponto Central

O decorator **chama o que está dentro** e adiciona algo antes ou depois:

```java
public class ContagemPalavrasDecorator extends ProcessadorDecorator {

    @Override
    public String processar(String texto) {
        String resultado = delegado.processar(texto);       // chama a cadeia
        int palavras = texto.trim().split("\\s+").length;
        return resultado + "\n[Contagem: " + palavras + " palavras]";  // adiciona
    }
}
```

Para combinar funcionalidades, basta empilhar decorators:

```java
// Só contagem
ProcessadorRedacao p = new ContagemPalavrasDecorator(new ProcessadorBase());

// Contagem + plágio + ortografia
ProcessadorRedacao completo =
    new CorrecaoOrtograficaDecorator(
        new DeteccaoPlagioDecorator(
            new ContagemPalavrasDecorator(
                new ProcessadorBase())));
```

**3 funcionalidades ainda são 3 classes. Zero duplicação.**

Adicionar `ResumoAutomaticoDecorator`? Uma nova classe. Nada existente é tocado.

---

## Consequências de Usar

| Situação                              | Sem Decorator                            | Com Decorator                          |
|---------------------------------------|------------------------------------------|----------------------------------------|
| Adicionar nova funcionalidade         | Nova subclasse **para cada combinação**  | Uma classe nova, pronto                |
| Corrigir bug na contagem de palavras  | Corrigir em N subclasses                 | Corrigir em um lugar só                |
| Usar só plágio + ortografia           | Existe uma subclasse específica pra isso | Empilha os dois decorators             |
| Desativar uma funcionalidade em teste | Comentar código ou criar mais subclasse  | Remove um decorator da cadeia          |
| Número de classes com 4 funcionalidades | 15 subclasses                          | 4 decorators                           |

---

## Como Executar

```bash
# Compilar o projeto
cd estudo/estudo-patterns
mvn compile -q

# Ver o problema (explosão de subclasses)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.decoratorold.SemPattern" -q

# Ver a solução (decorators empilhados)
mvn exec:java -Dexec.mainClass="com.algomes.patterns.decoratorold.ComPattern" -q
```

---

## Decorator no Mundo Real

```
┌──────────────────────────────────┬────────────────────────────────────────────────────────┐
│           Abstração              │                   Decorator clássico                   │
├──────────────────────────────────┼────────────────────────────────────────────────────────┤
│ Java I/O                         │ new BufferedReader(new FileReader(arquivo))             │
│                                  │ Cada wrapper adiciona buffer, compressão, encoding...  │
├──────────────────────────────────┼────────────────────────────────────────────────────────┤
│ Spring Security Filter Chain     │ Cada filtro envolve o próximo — autenticação,          │
│                                  │ autorização, CORS, CSRF — empilhados em cadeia         │
├──────────────────────────────────┼────────────────────────────────────────────────────────┤
│ Servlet Filters / Middlewares    │ Logging, autenticação, rate limiting como decorators   │
│ (Jakarta EE, Spring MVC)         │ da requisição HTTP                                     │
├──────────────────────────────────┼────────────────────────────────────────────────────────┤
│ Cache sobre repositório          │ CachedAlunoRepository wraps AlunoRepositoryImpl        │
│                                  │ Adiciona cache sem mudar a implementação original      │
└──────────────────────────────────┴────────────────────────────────────────────────────────┘
```

O `java.io` inteiro é Decorator. `BufferedReader`, `InputStreamReader`, `GZIPInputStream` — todos envolvem um `InputStream` e adicionam comportamento.

---

## Diferença entre Decorator e outros patterns

| Pattern   | Intenção                                           | Como age sobre o objeto |
|-----------|----------------------------------------------------|-------------------------|
| Decorator | Adicionar comportamento sem criar subclasses       | Envolve em runtime      |
| Strategy  | Trocar o algoritmo que o objeto usa                | Substitui em runtime    |
| Proxy     | Controlar acesso ao objeto (lazy, auth, cache)     | Envolve, mas com controle de acesso |
| Composite | Tratar objetos individuais e composições da mesma forma | Árvore de objetos  |

> Decorator e Proxy têm estrutura idêntica — a diferença é a intenção: Decorator **adiciona**, Proxy **controla**.

---

## Relação com SOLID

| Princípio              | Como o Decorator ajuda                                                          |
|------------------------|---------------------------------------------------------------------------------|
| **Open/Closed**        | Nova funcionalidade = novo decorator. Código existente nunca é modificado       |
| **Single Responsibility** | Cada decorator tem uma única responsabilidade                               |
| **Dependency Inversion** | Todos dependem da interface `ProcessadorRedacao`, não de classes concretas   |

---

## Frase de Impacto para a Entrevista

> "Decorator resolve o problema que a herança cria quando você tem funcionalidades que se combinam.
> Em vez de 2ⁿ subclasses, você tem n decorators — e qualquer combinação é possível em runtime,
> sem duplicação de código. O `java.io` inteiro é construído assim."
