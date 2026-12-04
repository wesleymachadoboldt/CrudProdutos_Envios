# CRUD de Produtos - Empresa A
Cadastro de produtos com **Java**, **Swing** e **MySQL**, desenvolvido no curso Técnico em Desenvolvimento de Sistemas do SENAI.

O sistema cadastra, lista, altera e exclui produtos (Código, descrição, preço e estoque), pelo Terminal ( MenuProdutos ) ou por uma janela ( TelaProdutos ).

## Tecnologias j
- Java (JDK 25) e Visual Studio Code
- MySQL 9 e MySQL Workbench
- MySQL Connector/J 20.10.0 (pasta lib)

## Como Executar
1. No MySQL Workbench, execute o script `banco_empresa_a.sql`.
2. Copie o arquivo `db.properties.exemplo`, renomeie a cópia para `db.properties` e coloque a senha do seu MySQL.
3. Abra a pasta do projeto no VS Code.
4. Execute `TesteConexao.java` para conferir a conexão e depois `TelaProduto.java` ou `MenuProdutos.java`.

## Autor

Wesley Machado Boldt - (https://github.com/wesleymachadoboldt) (https://github.com/wesleymachadoboldt/CrudProdutos)