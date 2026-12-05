# Gerenciamento de Hotel

Trabalho final da disciplina de Programação I, desenvolvido em Java com Swing.

**Aluno:** Felipe Ferreira Garrossino
**Disciplina:** Programação I - 2026/02

## Objetivo

Sistema desktop para gerenciar um hotel: cadastro de hóspedes e quartos, reservas, check-in e check-out, aplicando os conceitos de Programação Orientada a Objetos.

## Principais funcionalidades

- **Hóspedes:** cadastrar, listar, buscar por nome, alterar e excluir.
- **Quartos:** cadastrar quartos Simples ou Luxo, alterar o valor da diária e excluir.
- **Reservas:** criar reserva, alterar datas, cancelar e excluir, com bloqueio de reservas em conflito de datas no mesmo quarto.
- **Check-in e check-out:** controle da ocupação do quarto e cálculo do total da hospedagem.
- Mensagens de confirmação, avisos e validação dos dados digitados.

## Conceitos de POO aplicados

| Conceito | Onde está no projeto |
|---|---|
| Classes e objetos | `Hospede`, `Quarto`, `Reserva` e os serviços |
| Encapsulamento | atributos privados com getters/setters e validação nos setters |
| Herança | `Hospede` herda de `Pessoa`; `QuartoSimples` e `QuartoLuxo` herdam de `Quarto` |
| Polimorfismo | `calcularDiaria()` tem comportamento diferente em cada tipo de quarto |
| Classe abstrata / interface | `Pessoa` e `Quarto` (abstratas); `Cadastravel` (interface) |
| Coleções | `ArrayList` dentro da classe genérica `Repositorio<T>` |
| CRUD | `HospedeServico`, `QuartoServico` e `ReservaServico` |
| Interface gráfica | Java Swing (`JFrame`, `JTabbedPane`, `JTable`) |
| Interação com usuário | caixas de diálogo de sucesso, aviso, erro e confirmação |
| Tratamento de exceções | `DadosInvalidosException` e `OperacaoInvalidaException` |

## Estrutura do projeto

```
src/
├── App.java       (ponto de entrada)
├── modelo/        (entidades)
├── servico/       (regras de negócio e CRUD)
├── excecao/       (exceções personalizadas)
└── gui/           (telas Swing)
```

## Como executar

**Requisito:** JDK 21 ou superior instalado.

**Pelo VS Code:**
1. Instale a extensão *Extension Pack for Java*.
2. Abra a pasta do projeto.
3. Abra `src/App.java` e clique em **Run**.

**Pelo terminal (Windows PowerShell), na pasta do projeto:**
```
javac -d bin -encoding UTF-8 (Get-ChildItem -Recurse src -Filter *.java).FullName
java -cp bin App
```

## Observações

Os dados ficam armazenados em memória (listas), então são perdidos ao fechar o programa. O projeto não usa banco de dados.