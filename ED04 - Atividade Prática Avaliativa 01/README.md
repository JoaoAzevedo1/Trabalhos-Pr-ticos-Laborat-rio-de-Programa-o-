# Biblioteca Conhecimento para Todos

Primeira entrega da atividade. O programa tem login e gerenciamento de livros. A interface é feita em Java Swing e os dados ficam no MySQL.

## Como executar

1. Tenha o JDK 17 ou superior, o Maven 3.9 e o MySQL Server 8.0. Confira se os comandos `java -version` e `mvn -v` funcionam no terminal.
2. No MySQL Workbench, conecte-se ao servidor, abra o arquivo `database/biblioteca_db.sql` e execute o script inteiro. Ele cria o banco, as tabelas e os registros de teste.
3. Abra o PowerShell na pasta que contém o `pom.xml`. Configure o usuário e a senha da sua conexão MySQL e execute:

   ```powershell
   $env:BIBLIOTECA_DB_USUARIO = 'root'
   $env:BIBLIOTECA_DB_SENHA = 'sua_senha_do_mysql'
   mvn clean package
   java -jar target/biblioteca-desktop-1.0.jar
   ```

   O endereço padrão é `jdbc:mysql://localhost:3306/biblioteca_db`. Se o MySQL estiver em outro endereço ou porta, defina `BIBLIOTECA_DB_URL` antes de executar o JAR.

4. Entre com um dos usuários de teste:

   | E-mail | Senha |
   | --- | --- |
   | ana@biblioteca.local | AnaTeste2026! |
   | bruno@biblioteca.local | BrunoTeste2026! |

   Essas senhas servem para a demonstração. O banco guarda o hash PBKDF2-HMAC-SHA256, com 600 mil iterações e um salt diferente para cada senha.

## Como testar o acervo

1. Tente entrar com uma senha incorreta e confira a mensagem. Depois entre com uma conta de teste.
2. Os livros aparecem na tela principal. Use **Pesquisar** com `Clara` para buscar pelo autor ou com `praça` para buscar pelo título.
3. Digite o ID de um livro no campo **ID** e clique em **Consultar ID**. Use **Listar todos** para voltar à lista completa.
4. Clique em **Novo**, preencha os seis campos e clique em **Salvar**. O banco gera o ID.
5. Selecione um livro na tabela, altere os campos e clique em **Salvar**. O ISBN deve ser único, o ano deve ser positivo e a quantidade pode ser zero.
6. Selecione o livro de teste, clique em **Excluir** e confirme. Use **Sair** para voltar ao login.

## Organização do código

- **MVC** — `model` representa os livros e usuários. `view` contém as telas Swing. `controller` recebe cliques, valida os campos, chama os DAOs e atualiza as telas.
- **DAO** — `UsuarioDAO` consulta o usuário pelo e-mail e verifica a senha. `LivroDAO` concentra os comandos SQL de consulta e alteração do acervo. Os parâmetros são passados por `PreparedStatement`.
- **Factory** — `ConnectionFactory` lê as configurações do banco e abre as conexões JDBC.
- **Singleton** — `DatabaseConnection.getInstance()` retorna sempre o mesmo gerenciador. Cada operação abre uma conexão pela factory e o DAO fecha a conexão ao terminar.
