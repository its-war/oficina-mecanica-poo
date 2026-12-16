# Oficina Mecânica

Sistema em Java para a oficina do João. No terminal, é possível salvar, listar, editar e excluir clientes, veículos, serviços e pagamentos. O menu principal reaparece até escolher **0 - Sair**.

Projeto acadêmico iniciado por [MayaraMFerreira](https://github.com/MayaraMFerreira).

## Como executar

Use um JDK 17 ou superior e um servidor MySQL em execução. No MySQL Workbench, crie o banco da oficina uma vez.

```sql
CREATE DATABASE IF NOT EXISTS oficina CHARACTER SET utf8mb4;
```

Use um usuário MySQL com acesso ao banco `oficina` e permissão para criar tabelas. O programa cria as quatro tabelas na primeira execução. A URL padrão é `jdbc:mysql://localhost:3306/oficina`. Se o servidor usar outra porta ou outro banco, informe a URL em `OFICINA_DB_URL`.

No IntelliJ IDEA, abra o `pom.xml` como projeto Maven. Configure `OFICINA_DB_USUARIO` e `OFICINA_DB_SENHA` nas variáveis de ambiente da configuração de execução e rode o método `main` de `app.Main`.

Com Maven disponível, também dá para executar pelo PowerShell 7. Na pasta do projeto, rode:

```powershell
$env:OFICINA_DB_USUARIO = Read-Host 'Usuário do MySQL'
$env:OFICINA_DB_SENHA = Read-Host 'Senha do MySQL' -MaskInput
mvn package
java -jar target/oficina-mecanica.jar
```

O JAR inclui o driver MySQL Connector/J 26.10.0. O projeto foi testado com MySQL 8.4.13 e 5.7.44. O suporte oficial desse driver começa na versão 8.4. [Notas do Connector/J](https://dev.mysql.com/doc/relnotes/connector-j/en/news-26-10-0.html)

Configure usuário e senha no ambiente de execução e mantenha esses valores fora dos arquivos publicados no GitHub.

## Roteiro para aprender e demonstrar

1. **Cliente.** Abra Clientes, selecione Salvar e cadastre um nome, CPF e telefone de exemplo. Em Listar, anote o ID gerado.
2. **Veículo.** Salve um veículo e digite o ID do cliente. Na lista de veículos, a linha Proprietário mostra a relação com o cadastro anterior.
3. **Serviço.** Salve uma troca de óleo de `150,00` usando o ID do veículo. Confira o valor e a placa na lista de serviços.
4. **Pagamento.** Salve um pagamento de `50,00` via Pix usando o ID do serviço. Edite o pagamento para `75,00`. Consulte os IDs e os valores nas listas. Ao editar, informe todos os campos e mantenha o ID do registro selecionado.
5. **Tratamento de erros.** Tente salvar um veículo com um ID de cliente inexistente e excluir o cliente que ainda tem veículo. Confira as mensagens e continue usando o menu.
6. **Persistência e exclusão.** Saia, abra o programa de novo conectado ao mesmo banco e confira as listas. Depois exclua primeiro o pagamento, depois o serviço, o veículo e o cliente.

Para seguir um fluxo no código, comece em `Funcionalidades.preencherVeiculo`, passe por `SistemaOficina.salvarVeiculo` e chegue em `OficinaDAO.salvarVeiculo`. Na volta, acompanhe `listarVeiculos` e veja como o DAO reconstrói o objeto `Cliente` junto com o `Veiculo`.

## Onde estão os conceitos da N2

| Conceito | Onde explicar no código |
| --- | --- |
| Relacionamentos | `Veiculo` guarda um `Cliente`, `Servico` guarda um `Veiculo` e `Pagamento` guarda um `Servico`. As chaves estrangeiras em `ConexaoBD` mantêm os mesmos vínculos no banco. |
| Encapsulamento | Os atributos são privados. Os construtores definem o estado do objeto, os getters expõem a leitura e o controller valida os novos dados antes de gravar. |
| Herança | Os quatro cadastros estendem `RegistroOficina` e herdam `getId()`. |
| Interface e polimorfismo | Em `Funcionalidades.listarCadastro`, o laço trabalha com `Exibivel`. A chamada `registro.exibirDados()` executa o método da classe do objeto recebido. |
| Tratamento de erros | A view trata entradas inválidas. O controller rejeita campos inválidos e IDs inexistentes. O DAO traduz restrições conhecidas do banco em mensagens que ajudam a corrigir a operação. |
| Banco de dados e `ArrayList` | O DAO executa SQL parametrizado com JDBC e monta um `ArrayList` para cada listagem. O MySQL guarda os registros entre execuções. |
| Camadas | `view` lê e imprime no terminal. `controller` valida e coordena as operações. `model` representa os cadastros. `dao` acessa o banco. `app.Main` inicia o programa. |

## Regras usadas neste projeto

- O CPF é conferido pelo formato de 11 dígitos e armazenado sem pontuação. CPF e placa são únicos. A placa aceita o padrão antigo e Mercosul.
- Um cliente pode ter vários veículos. Um veículo pode ter vários serviços. Cada serviço pode receber vários pagamentos.
- Valores devem ser positivos e podem ter até duas casas decimais. O Java usa `BigDecimal` e o MySQL usa `DECIMAL(10,2)`.
- Para excluir um cadastro que ainda tem vínculos, remova primeiro os registros dependentes.
