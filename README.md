# Gerenciamento de Bilhetes — Eventos de E-Sports Presencial

Projeto M1/M2 — Disciplina Padrões de Projeto (PP), Turma 5ES.
Grupo 16.

## Domínio

Sistema de emissão e controle de bilhetes para eventos de e-sports
presenciais (torneios de CS2, Valorant, League of Legends, etc.), com
**interface web** (HTML/JS, tema "arena de competição") consumindo uma
**API REST** (Spring Boot). A emissão de bilhetes funciona como um
**carrinho de compras**: o usuário escolhe evento e competidor, adiciona
categorias/quantidades e finaliza a compra de uma vez (cada item chama
o mesmo endpoint de automação de preço dinâmico, então o preço reflete
o lote real no momento de cada emissão). Também há busca por ID para
competidores e bilhetes.

### Entidades
- **Evento** (10 atributos): id, nome, jogo, dataHora, local, endereco,
  capacidadeTotal, capacidadeDisponivel, precoBase, status
- **Cliente**: id, nome, cpf, email, telefone, dataNascimento, endereco
- **Bilhete**: id, codigo, tipo, lote, preco, dataCompra, status, idCliente, idEvento
- **Comprovante**: id, codigoQR, dataEmissao, validadoNaEntrada, idBilhete

### Relacionamentos
- **1:n** — Evento → Bilhetes / Cliente → Bilhetes
- **1:1** — Bilhete ↔ Comprovante

### Funcionalidade que automatiza processo de negócio
Emissão de bilhete com **cálculo de preço dinâmico por lote**: conforme
o percentual de ingressos vendidos do evento, o sistema calcula
automaticamente o lote atual (1, 2 ou 3) e aplica o multiplicador de
preço correspondente, além de gerar o comprovante (QR) e atualizar a
capacidade disponível do evento — tudo em uma única operação
(`EmitirBilheteCommand`, acionada pelo endpoint `POST /api/bilhetes/emitir`).

## Mapeamento dos Design Patterns

| Padrão | Classe(s) | Papel |
|---|---|---|
| **DAO** | `EventoDAO`, `ClienteDAO`, `BilheteDAO`, `ComprovanteDAO` + implementações `*JDBC` | Isola o acesso a dados; camada superior depende só das interfaces |
| **MVC** | `model/*` (Model), `api/*RestController` + `static/index.html` (View), `controller/*` (Controller) | Separação entre dados, orquestração e apresentação — agora com View web em vez de console |
| **Factory Method** | `BilheteFactory` cria `BilhetePista`/`BilheteVIP`/`BilheteCamarote` | Encapsula a criação dos subtipos de bilhete, cada um com seu multiplicador de preço |
| **Builder** | `EventoBuilder` | Constrói `Evento` passo a passo com validação, evitando construtor telescópico |
| **Command** | `Command`, `EmitirBilheteCommand`, `CancelarBilheteCommand`, `CheckInCommand`, `CommandInvoker` | Encapsula cada operação de negócio como objeto executável, com histórico via Invoker |
| **Decorator** (M2, sem framework) | `ItemIngresso`, `IngressoBase`, `AdicionalDecorator`, `JerseyDecorator`, `AutografoDecorator`, `FotoJogadorDecorator` | Adiciona Jersey, Autógrafo e Foto ao ingresso na hora da compra, acumulando descrição e valor |

Os `Controller`s (`EventoController`, `ClienteController`, `BilheteController`)
e todos os patterns acima **não conhecem Spring nem HTTP** — são POJOs puros,
exatamente como na versão console. A única camada nova é `api/*RestController`,
que traduz HTTP↔JSON para chamadas nesses mesmos Controllers. Isso mantém
baixo acoplamento: trocar a View (console → web) não exigiu tocar em DAO,
Factory, Builder ou Command.

## Especificação de Endpoints

Base URL: `http://localhost:8080/api`

| Método | Rota | Descrição |
|---|---|---|
| POST | `/eventos` | Cadastra evento (usa Builder) |
| GET | `/eventos` | Lista todos os eventos |
| GET | `/eventos/{id}` | Consulta evento por id |
| PUT | `/eventos/{id}` | Atualiza evento |
| DELETE | `/eventos/{id}` | Remove evento |
| POST | `/clientes` | Cadastra cliente |
| GET | `/clientes` | Lista todos os clientes |
| GET | `/clientes/{id}` | Consulta cliente por id |
| PUT | `/clientes/{id}` | Atualiza cliente |
| DELETE | `/clientes/{id}` | Remove cliente |
| **POST** | **`/bilhetes/emitir`** | **Automação: emite bilhete com preço dinâmico por lote e adicionais opcionais (Command + Factory + Decorator)** |
| GET | `/adicionais` | Catálogo de adicionais disponíveis, com descrição e preço |
| POST | `/bilhetes/{id}/cancelar` | Cancela bilhete e devolve vaga ao evento |
| POST | `/bilhetes/checkin` | Valida entrada via código QR do comprovante |
| GET | `/bilhetes` | Lista todos os bilhetes |
| GET | `/bilhetes/{id}` | Consulta bilhete por id |
| GET | `/bilhetes/{id}/comprovante` | Consulta o comprovante/QR vinculado a um bilhete (1:1) |
| GET | `/bilhetes/evento/{idEvento}` | Lista bilhetes de um evento (relacionamento 1:n) |
| DELETE | `/bilhetes/{id}` | Remove bilhete (e seu comprovante, em cascata) |

Corpo de exemplo — `POST /api/bilhetes/emitir`:
```json
{ "idEvento": 1, "idCliente": 1, "tipo": "VIP", "adicionais": ["JERSEY", "FOTO_JOGADOR"] }
```

## Padrão Decorator (M2) — adicionais na compra do bilhete

Implementado **em Java puro, sem framework**: nenhuma classe do pacote
`com.eventos.decorator` usa anotação do Spring, Lombok ou AOP. O `new`
de cada decorator é feito à mão (ou pela `AdicionalDecoratorFactory`).

| Adicional | Valor |
|---|---|
| Jersey (à sua escolha) | R$ 119,90 |
| Autógrafo do Jogador | R$ 59,90 |
| Foto com Jogador | R$ 89,90 |

```
        <<interface>>
        ItemIngresso  <───────────────┐ (tem um)
        + getDescricao()              │
        + getValor()                  │
          ▲            ▲              │
          │            │              │
   IngressoBase   AdicionalDecorator ─┘   (abstrato)
                       ▲
        ┌──────────────┼───────────────┐
 JerseyDecorator  AutografoDecorator  FotoJogadorDecorator
```

Como funciona na compra (`EmitirBilheteCommand.decorarComAdicionais`):

```java
ItemIngresso item = new IngressoBase("Ingresso VIP (lote 1)", precoDoLote);
item = new JerseyDecorator(item);       // "... + Jersey (à sua escolha)"
item = new FotoJogadorDecorator(item);  // "... + Jersey (à sua escolha) + Foto com Jogador"
item.getValor();                        // precoDoLote + 119,90 + 89,90
```

- Os adicionais escolhidos são gravados na tabela `bilhete_adicional`
  (relação **1:n** com `bilhete`, `ON DELETE CASCADE`), com o valor da época da compra.
- O mesmo adicional não é cobrado duas vezes no mesmo bilhete.
- O preço do bilhete (`preco`) passa a ser o valor **total pago** (ingresso + adicionais).
- A tela de compra lista os adicionais a partir de `GET /api/adicionais`
  (o preço fica só no back-end) e cada linha do carrinho pode ter adicionais diferentes.

## Testes unitários

Escritos seguindo o material do Prof. Pedro Toledo ("Spring Boot — Testes Unitários").

```bash
mvn test
```

| Conceito do material | Como foi aplicado no projeto |
|---|---|
| **Spring Boot Starter Test** (JUnit, Mockito, AssertJ) | dependência `spring-boot-starter-test` (scope `test`) no `pom.xml`; `@Test` (JUnit 5), `@Mock`/`when`/`verify` (Mockito) e `assertThat` (AssertJ) |
| **Padrão AAA** (Arrange, Act, Assert) | todo teste tem os três blocos marcados com `// Arrange`, `// Act` e `// Assert` |
| **Cenário positivo e negativo** | cada funcionalidade tem 1 teste com dados válidos (positivo) e 1 com dados inválidos (negativo) |
| **Testes que acessam BD: Opção 3 (Mockito)** | `EmitirBilheteCommand` usa DAOs, então no teste eles são `@Mock` (`@ExtendWith(MockitoExtension.class)`): rápido e sem banco. As Opções 1 e 2 (cópia do BD / H2) servem para testar o SQL das DAOs, que não é o foco destas funcionalidades |
| **"Retorna 404 quando o id não existir"** | cenário negativo da emissão: evento inexistente lança `IllegalArgumentException`, que o `ApiExceptionHandler` traduz em HTTP 404 |
| **Falso negativo / teste de casos opostos** | para garantir que um teste não passa com o código quebrado, cada regra foi sabotada de propósito (ex.: trocar o preço da Jersey) e conferido que algum teste falhou |
| **Record** | `OpcaoAdicional` (catálogo de adicionais) é um `record` |

| Funcionalidade | Classe de teste | Cenário positivo | Cenário negativo |
|---|---|---|---|
| Padrão Decorator (adicionais) | `AdicionalDecoratorTest` | soma do valor e descrição encadeada dos adicionais | ingresso nulo lança `NullPointerException` |
| Precificação por lote | `CalculadoraLoteTest` | lote pelo percentual vendido (limites de 50% e 80%) e multiplicador de cada lote | lote inexistente (0 ou 4) lança `IllegalArgumentException` |
| Emitir bilhete | `EmitirBilheteCommandTest` | emissão com adicionais: soma, grava, debita vaga e gera comprovante | evento inexistente lança `IllegalArgumentException` (404) e nada é gravado |

Exemplo de teste (padrão AAA):

```java
@Test
void deveFalharQuandoEventoNaoExiste() {
    // Arrange
    when(eventoDAO.consultarPorId(99)).thenReturn(Optional.empty());
    EmitirBilheteCommand comando = criarComando(99, TipoBilhete.VIP, TipoAdicional.JERSEY);

    // Act
    Throwable erro = catchThrowable(comando::executar);

    // Assert
    assertThat(erro).isInstanceOf(IllegalArgumentException.class)
                    .hasMessage("Evento não encontrado: 99");
    verify(bilheteDAO, never()).inserir(any());
}
```

## SOLID / Object Calisthenics / Coesão x Acoplamento

- **SRP**: cada classe tem uma responsabilidade (ex: `CalculadoraLote` foi
  extraída de `EmitirBilheteCommand` só para a regra de lote; `*RestController`
  só traduz HTTP, não decide regra de negócio)
- **OCP**: novos tipos de bilhete = nova subclasse + `case` na Factory,
  sem alterar `Bilhete`, `BilheteDAO` ou os Controllers. Novo adicional =
  novo valor em `TipoAdicional` + um novo Decorator + um `case` na
  `AdicionalDecoratorFactory`, sem mexer nos decorators existentes
- **LSP**: qualquer `Bilhete` (Pista/VIP/Camarote) pode substituir a
  classe abstrata sem quebrar o código cliente
- **ISP**: `EventoDAO`/`ClienteDAO`/`BilheteDAO`/`ComprovanteDAO` estendem
  `GenericDAO` e só adicionam os métodos específicos que realmente usam
- **DIP**: `Controller`s dependem das interfaces DAO, nunca de `*JDBC`
  diretamente; quem conhece as implementações concretas é o `AppConfig`
  (composition root do Spring)
- **Object Calisthenics**: métodos curtos, um nível de indentação nos
  métodos de regra (`CalculadoraLote`), nomes de domínio sem
  abreviações, sem `else` nos comandos (retornos antecipados/exceções)
- **Baixo acoplamento / alta coesão**: a View (agora web) não conhece DAO,
  DAO não conhece Command, Command não conhece SQL nem HTTP

## Como executar

Requer Maven e JDK 17+ com acesso à internet na primeira execução
(para baixar as dependências do Spring Boot/H2).

```bash
mvn spring-boot:run
```

Depois acesse **http://localhost:8080** no navegador — a interface web
já vem pronta (cadastro de eventos, clientes, emissão de bilhetes e check-in).

Para gerar o `.jar` executável:
```bash
mvn clean package
java -jar target/eventos-esports.jar
```

O H2 é embarcado (arquivo `./data/eventos-esports.mv.db`, criado
automaticamente) — não é necessário instalar SGBD externo. O schema é
criado automaticamente no startup (`DatabaseInitializer` lê
`src/main/resources/schema.sql`).

> **Aviso no console:** ao rodar, o Java pode exibir um `WARNING` sobre
> `System::load` restrito (Tomcat tentando carregar uma lib nativa). Isso
> é apenas um aviso do JDK 21+, não afeta o funcionamento — já configurado
> para não aparecer com `mvn spring-boot:run`. Se rodar via `java -jar`,
> adicione a flag manualmente: `java --enable-native-access=ALL-UNNAMED -jar target/eventos-esports.jar`

> **Atenção:** se você já rodou uma versão anterior deste projeto, apague
> a pasta `data/` antes de rodar de novo — a correção do bug de exclusão
> alterou uma constraint de chave estrangeira (`ON DELETE CASCADE` em
> `comprovante`) que só é aplicada em um banco novo.

> Ainda existe uma versão console em `com.eventos.Main` (não usa Spring),
> útil apenas se quiserem demonstrar o CRUD via terminal também.

## Deploy (GitHub + Render)

O projeto já vem com um `Dockerfile` pronto — não precisa instalar nada
extra na plataforma de deploy, ela só constrói a imagem.

### 1. Subir para o GitHub (hospedagem)

```bash
cd eventos-esports
git init
git add .
git commit -m "Projeto M1 - Gerenciamento de bilhetes e-sports"
```

Crie um repositório vazio em [github.com/new](https://github.com/new)
(sem README/gitignore, para não conflitar) e depois:

```bash
git remote add origin https://github.com/SEU-USUARIO/eventos-esports.git
git branch -M main
git push -u origin main
```

### 2. Deploy no Render (gratuito)

1. Crie uma conta em [render.com](https://render.com) (dá para logar com o GitHub)
2. **New +** → **Web Service**
3. Conecte o repositório `eventos-esports` que você acabou de subir
4. Em **Environment**, escolha **Docker** (o Render detecta o `Dockerfile` sozinho)
5. **Instance Type**: Free
6. Clique em **Create Web Service**

O primeiro build demora uns 3–5 minutos (ele baixa o Maven, compila,
depois monta a imagem final). Quando terminar, o Render te dá uma URL
tipo `https://eventos-esports.onrender.com` — é essa que você acessa
depois e coloca na entrega/apresentação.

> **Sobre os dados no plano gratuito:** o Render free apaga o disco a
> cada novo deploy e "dorme" o serviço após ~15 min sem acesso (o
> próximo acesso demora ~30-60s para acordar — normal, não é erro).
> Isso significa que os dados cadastrados no H2 **não persistem** entre
> reinícios nesse plano. Para a apresentação, é só cadastrar
> evento/cliente/bilhete de novo ao vivo, ou gerar esses dados minutos
> antes. Se quiser persistência de verdade, alternativas com disco
> permanente gratuito: [Fly.io](https://fly.io) (volumes grátis até 3GB)
> ou trocar o H2 por um Postgres gerenciado gratuito (ex: Render
> Postgres free ou Supabase) — me avisem se quiserem esse passo a passo.

### Alternativa: Railway

Mesmos passos 1-4 acima, só que em [railway.app](https://railway.app):
**New Project** → **Deploy from GitHub repo** → ele detecta o
`Dockerfile` automaticamente. Railway também usa a variável `PORT`
(já configurada no `application.properties`), então funciona sem
ajuste nenhum.

## Estrutura

```
src/main/java/com/eventos/
├── model/        Evento, Cliente, Bilhete (+ subtipos), Comprovante, enums
├── dao/          Interfaces DAO + ConnectionFactory + DatabaseInitializer
├── dao/impl/     Implementações JDBC
├── factory/      BilheteFactory (Factory Method)
├── builder/      EventoBuilder (Builder)
├── command/      Command, Commands concretos, CommandInvoker
├── decorator/    Decorator dos adicionais (ItemIngresso, IngressoBase, *Decorator, Factory)
├── controller/   EventoController, ClienteController, BilheteController (POJOs, sem Spring)
├── api/          *RestController (tradução HTTP↔JSON) + dto/ + ApiExceptionHandler
├── config/       AppConfig (wiring dos beans Spring)
├── view/         MenuView (console, opcional)
├── Main.java         Composition root da versão console
└── WebApplication.java  Composition root da versão web (Spring Boot)

src/main/resources/
├── static/index.html   Frontend (single page, sem framework)
├── static/img/         Imagem de fundo
├── schema.sql
└── application.properties

Dockerfile          Build multi-stage para deploy (Render/Railway/qualquer host com Docker)
.dockerignore
.gitignore
```

## Observação sobre validação

O código foi revisado manualmente linha a linha (assinaturas de método,
imports e contratos de interface conferidos entre DAO/impl/Controller/
Command/Rest). Não foi possível rodar `mvn` neste ambiente de geração
por falta de acesso à internet para baixar as dependências do Spring —
recomenda-se rodar `mvn spring-boot:run` localmente antes da apresentação
para confirmar a build.
