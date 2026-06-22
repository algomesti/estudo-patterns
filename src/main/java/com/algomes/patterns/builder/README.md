# Builder Pattern
  
  ## O Problema

  Você precisa criar um objeto `RelatorioAluno` com muitos campos — alguns obrigatórios,
  vários opcionais. A primeira tentativa é um construtor com tudo:

  ```java
  new RelatorioAluno("João", "9A", 8.5, 200, 10, "Bom aluno", true, false);
```
  Quem lê esse código não faz ideia do que cada parâmetro significa.
  E se alguns campos forem opcionais, você começa a criar variações — o
  Telescoping Constructor Problem:

```java
  new RelatorioAluno("João", "9A");
  new RelatorioAluno("João", "9A", 8.5);
  new RelatorioAluno("João", "9A", 8.5, 200);
  new RelatorioAluno("João", "9A", 8.5, 200, 10);
  // ...
 ``` 
  A alternativa com setters também tem problema — o objeto existe antes de estar completo:

```java
  RelatorioAluno r = new RelatorioAluno();
  r.setNome("João");
  // objeto existe aqui, mas está incompleto — estado inválido
  // campos obrigatórios podem ser esquecidos e o compilador não avisa
```
  ---
    "Mas e se eu usar construtor com obrigatórios e setters para o resto?"

  Essa é uma solução válida para casos simples. Mas ela tem uma limitação fundamental:
  você nunca pode tornar os campos imutáveis.

  Com setters, qualquer parte do código pode alterar o objeto depois da criação:

```java
  RelatorioAluno r = new RelatorioAluno("João", "9A");
  r.setMediaGeral(8.5);
  r.setMediaGeral(9.0);  // alguém alterou depois — você não controla
```
  
  Com Builder, todos os campos podem ser final — o objeto é construído uma vez
  e nunca mais muda:

```java
  public class RelatorioAluno {
      private final String nome;        // imutável
      private final double mediaGeral;  // imutável

      private RelatorioAluno(Builder b) {
          this.nome = b.nome;
          this.mediaGeral = b.mediaGeral;
      }
  }
```
```
  ┌──────────────────────────────┬───────────────────────────────────┬─────────────────────┐
  │           Situação           │            Com Setters            │     Com Builder     │
  ├──────────────────────────────┼───────────────────────────────────┼─────────────────────┤
  │ Thread safety                │ Precisa de sincronização          │ Seguro por padrão   │
  ├──────────────────────────────┼───────────────────────────────────┼─────────────────────┤
  │ Objeto passado entre classes │ Qualquer classe pode alterar      │ Ninguém altera      │
  ├──────────────────────────────┼───────────────────────────────────┼─────────────────────┤
  │ Debugging                    │ Estado pode mudar a qualquer hora │ Estado é previsível │
  └──────────────────────────────┴───────────────────────────────────┴─────────────────────┘
```
  ---
  
  ## A Solução — Estrutura do Pattern

```
  ┌──────────────────────────────────────────────────────┐
  │                  RelatorioAluno                      │
  │  - nome: String          (obrigatório)               │
  │  - turma: String         (obrigatório)               │
  │  - mediaGeral: double    (opcional)                  │
  │  - totalAulas: int       (opcional)                  │
  │  - totalFaltas: int      (opcional)                  │
  │  - observacoes: String   (opcional)                  │
  │  - incluirGrafico: bool  (opcional)                  │
  │                                                      │
  │  + construtor PRIVADO (só o Builder constrói)        │
  │                                                      │
  │  ┌───────────────────────────────────────────────┐   │
  │  │              Builder (inner class)            │   │
  │  │  + Builder(nome, turma)  ← obrigatórios aqui  │   │
  │  │  + mediaGeral(v): Builder                     │   │
  │  │  + totalAulas(v): Builder                     │   │
  │  │  + totalFaltas(v): Builder                    │   │
  │  │  + observacoes(v): Builder                    │   │
  │  │  + incluirGrafico(v): Builder                 │   │
  │  │  + build(): RelatorioAluno                    │   │
  │  └───────────────────────────────────────────────┘   │
  └──────────────────────────────────────────────────────┘
```
  O resultado no main é código fluente, legível e imutável:

```java
RelatorioAluno relatorio = new RelatorioAluno
    .Builder("João", "9A")
          .mediaGeral(8.5)
          .totalAulas(200)
          .totalFaltas(10)
          .observacoes("Bom aluno")
          .incluirGrafico(true)
    .build();
```
  ---
  ## O Ponto Central

  Cada método do Builder retorna o próprio Builder (return this) — isso permite
  encadear as chamadas. O objeto RelatorioAluno só é criado no .build(), garantindo
  que os campos obrigatórios sempre estejam presentes e que o objeto nunca exista
  em estado incompleto ou mutável.

  ---
  ### Quando usar cada abordagem

```
  ┌─────────────────────────────────────────────────────────────────┬──────────────────────┐
  │                            Situação                             │      Abordagem       │
  ├─────────────────────────────────────────────────────────────────┼──────────────────────┤
  │ Poucos campos, objeto mutável por design                        │ Construtor + setters │
  ├─────────────────────────────────────────────────────────────────┼──────────────────────┤
  │ Muitos campos opcionais, objeto que não deve mudar após criação │ Builder              │
  ├─────────────────────────────────────────────────────────────────┼──────────────────────┤
  │ Sistema concorrente, objeto compartilhado entre threads         │ Builder obrigatório  │
  └─────────────────────────────────────────────────────────────────┴──────────────────────┘
```
  ---
  ### Relação com SOLID
```
  ┌───────────────────────┬───────────────────────────────────────────────────────────────┐
  │       Princípio       │                     Como o Builder ajuda                      │
  ├───────────────────────┼───────────────────────────────────────────────────────────────┤
  │ Single Responsibility │ A lógica de construção fica no Builder, não na classe         │
  ├───────────────────────┼───────────────────────────────────────────────────────────────┤
  │ Open/Closed           │ Adicionar campos opcionais não quebra construtores existentes │
  └───────────────────────┴───────────────────────────────────────────────────────────────┘
```