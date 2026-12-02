# API REST – Baozi Store

Atividade Prática da disciplina **Desenvolvimento Web Back-End** (UNINTER).

- **Aluno:** Paulo Davi Pinto Ramos — RU: 4578287
- **Tecnologias:** Java 21, Spring Boot 3.3.5, Spring Data JPA, H2 (banco relacional em arquivo), Maven, Postman

## Arquitetura (MVC)

Pacote base: `br.com.uninter.baozistore`

- `model`: `Cliente`, `Produto`, `Pedido`, `PedidoRequest`
- `repository`: `ClienteRepository`, `ProdutoRepository`, `PedidoRepository`
- `controller`: `ClienteController`, `ProdutoController`, `PedidoController`

## Como executar

Com Java 21 instalado:

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

A API será iniciada em `http://localhost:8080`.
O console web do banco H2 fica disponível em `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/baozidb`, usuário `sa`, senha vazia).

## Endpoints

| Método | Endpoint | Descrição |
|---|---|---|
| `POST` | `/clientes` | Cadastra um cliente |
| `GET` | `/clientes` | Lista todos os clientes |
| `GET` | `/clientes/{id}` | Consulta cliente por ID |
| `PUT` | `/clientes/{id}` | Atualiza cliente |
| `DELETE` | `/clientes/{id}` | Apaga cliente |
| `POST` | `/produtos` | Cadastra um produto |
| `GET` | `/produtos` | Lista todos os produtos |
| `GET` | `/produtos/{id}` | Consulta produto por ID |
| `PUT` | `/produtos/{id}` | Atualiza produto |
| `DELETE` | `/produtos/{id}` | Apaga produto |
| `POST` | `/pedidos` | Registra um pedido |
| `GET` | `/pedidos` | Lista todos os pedidos |
| `GET` | `/pedidos/{id}` | Consulta pedido por ID |
| `PUT` | `/pedidos/{id}` | Atualiza pedido |
| `DELETE` | `/pedidos/{id}` | Apaga pedido |

## Testes no Postman

Importe o arquivo `postman/BaoziStore.postman_collection.json` no Postman e execute as requisições em ordem (1 a 11).

## Testes automatizados

O projeto inclui testes de integração (`@SpringBootTest` + `MockMvc`) cobrindo todo o fluxo CRUD e validações de erro (`400`, `404` e `409`):

```bash
# Windows
mvnw.cmd test

# Linux / macOS
./mvnw test
```
