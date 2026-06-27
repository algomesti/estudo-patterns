# Strategy Pattern
## O Problema
Imagine que você tem um sistema de e-commerce e precisa calcular o frete. Você começa com uma solução simples:

```java
public double calcularFrete(String tipo, double peso) {

    if (tipo.equals("CORREIOS")) {
        return peso * 5.0;
    } else if (tipo.equals("SEDEX")) {
        return peso * 9.0 + 10.0;
    } else if (tipo.equals("MOTOBOY")) {
        return 15.0;
    }
    
    return 0;
}
```

Essa abordagem tem um problema grave: toda vez que uma nova transportadora aparecer, você precisa abrir essa classe e modificá-la. Com o tempo, o método vira um bloco com dezenas de condicionais — e qualquer alteração em uma regra tem risco de quebrar as outras.

Isso viola o Open/Closed Principle: o código deveria estar aberto para extensão, mas fechado para modificação.

A Solução
O Strategy separa o que precisa ser feito (calcular frete) do como fazer (o algoritmo específico de cada transportadora). São três peças:
```
┌──────────────────────────────────────────────────┐
│                    <<interface>>                 │
│                  EstrategiaFrete                 │
│   + calcular(peso: double): double               │
└──────────────────────────────────────────────────┘
       ▲                 ▲                 ▲
       │                 │                 │
┌──────────────┐  ┌──────────────┐  ┌──────────────┐
│ FreteCorreios│  │  FreteSedex  │  │ FreteMotoboy │
│              │  │              │  │              │
└──────────────┘  └──────────────┘  └──────────────┘

┌──────────────────────────────────────────────────┐
│                    Pedido (Context)              │
│   - estrategia: EstrategiaFrete                  │
│   + setEstrategia(e: EstrategiaFrete): void      │
│   + calcularFrete(peso: double): double          │
└──────────────────────────────────────────────────┘
```

- **Interface (Strategy)**: define o contrato — o que toda estratégia precisa saber fazer.

- **Concrete Strategies**: cada uma implementa o algoritmo à sua maneira. São completamente intercambiáveis.

- **Context**: a classe que usa a estratégia. Ela não sabe qual algoritmo está rodando — apenas delega. A estratégia pode ser trocada em tempo de execução.

## O ponto central
- O Context não sabe COMO calcular. Apenas delega.
```java
public double calcularFrete(double peso) {
    return this.estrategia.calcular(peso);
}
```
- Adicionar uma nova transportadora agora significa criar uma nova classe e não tocar em nada que já existe. Zero risco de regressão.

## Relação com SOLID
- Princípio	Como o Strategy ajuda Open/Closed	Novas transportadoras = nova classe, sem modificar as existentes
- Single Responsibility	Cada strategy tem uma única razão para mudar
- Dependency Inversion	O Context depende da interface, não da implementação concreta

## Strategy no mundo real

  Strategy está em todo lugar onde o comportamento precisa variar sem mudar quem chama:

    ┌──────────────────────────────────────────┬─────────────────────────────────────────────────────┐
    │               Abstração                  │                  Strategy clássico                  │
    ├──────────────────────────────────────────┼─────────────────────────────────────────────────────┤
    │ Collections.sort(list, comparator)       │ Comparator é a estratégia de ordenação              │
    ├──────────────────────────────────────────┼─────────────────────────────────────────────────────┤
    │ Spring Security AuthenticationProvider   │ Cada provider é uma estratégia de autenticação      │
    ├──────────────────────────────────────────┼─────────────────────────────────────────────────────┤
    │ Spring PlatformTransactionManager        │ JPA, JDBC, JTA — estratégias de transação           │
    ├──────────────────────────────────────────┼─────────────────────────────────────────────────────┤
    │ Cálculo de impostos (ICMS, ISS, IR)      │ Cada regime fiscal é uma estratégia                 │
    ├──────────────────────────────────────────┼─────────────────────────────────────────────────────┤
    │ Compressão (ZIP, GZIP, LZ4)              │ Algoritmo trocável sem mudar quem comprime          │
    └──────────────────────────────────────────┴─────────────────────────────────────────────────────┘

  No Spring, você usa Strategy toda vez que injeta uma interface e o container decide qual implementação entregar em runtime:

  ```java
  // Você depende da interface — o Spring injeta a estratégia correta
  @Autowired
  private PagamentoGateway gateway; // Stripe? PagSeguro? PIX? → estratégia

  // Trocar de Stripe para PagSeguro = trocar o @Bean registrado. Zero mudança aqui.
  gateway.processar(pedido);
```

Sempre que vejo um switch em cima de tipo para decidir comportamento, é candidato a Strategy.
