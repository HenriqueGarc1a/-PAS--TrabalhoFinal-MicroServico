# ACMEPolling - Backend (PAS Trabalho II)

Backend `acmepolling` (porta **8080**, rota raiz **/acmepolling**), em Arquitetura Limpa com Spring Boot 4 + JPA (H2).
Ele consulta o microsserviço de localidade (`acmelocalidade`, porta 8000) via HTTP.

## Como executar

Requer **JDK 21+**.

```powershell
# 1) microsservico de localidade (raiz do repositorio)
.\mvnw spring-boot:run
# 2) backend (em outro terminal)
cd acmepolling; .\mvnw spring-boot:run
# testes automatizados (unitarios + endpoints)
.\mvnw test
```

Testes manuais: `testes-apuracao.http`.

## Endpoints implementados (apuração)

| # | Rota | Parâmetro | Resposta |
|---|------|-----------|----------|
| 5 | `GET /apuracao/consultaeleito` | `?cep=` | `{numero, nome, nome_partido, quantidade_votos}` |
| 6 | `GET /apuracao/consultalocalidade` | `?cep=` | `[{numero, nome, quantidade_votos_validos, quantidade_votos_invalidos}]` |
| 7 | `GET /apuracao/consultapartidomaisvotos` | — | `{codigo, nome_partido, quantidade_votos_validos}` |
| 8 | `GET /apuracao/consultapartidomaiseleitos` | — | `{codigo, nome_partido, eleitos: [{numero, nome, quantidade_votos}]}` |

Erros: `404` (localidade inexistente / sem eleito), `400` (parâmetro ausente), `503` (microsserviço fora do ar).

## Camadas

- **domain**: entidades (`Partido`, `Candidato` ← `Presidente`/`Governador`, `Voto`, `Localidade`) e o serviço de domínio
  `Apuracao`, que contém **todas as regras de negócio** em Java puro, sem framework.
- **application**: portas (`CandidatoGateway`, `VotoGateway`, `LocalidadeGateway`), casos de uso (um por endpoint), DTOs
  e `ApuracaoFactory`.
- **infrastructure**: controller REST, entidades JPA, repositórios Spring Data, gateways (adapters), cliente HTTP do
  microsserviço e `BeanConfiguration` (injeção de dependências).

Padrões usados: Gateway/Adapter (portas e adaptadores), Repository, Factory (`ApuracaoFactory`), DTO, Strategy via `Comparator`
(critérios de desempate) e herança JPA `SINGLE_TABLE` (coluna `tipo` 1=Presidente, 2=Governador, como no CSV).

## Regras de apuração (interpretações adotadas)

Um voto é **inválido** quando:
1. a hora está fora de 8h–17h (os limites 8 e 17 contam como válidos);
2. o número do candidato não existe;
3. o candidato é de outra localidade;
4. a localidade recebeu mais votos que o número de eleitores. Os votos excedentes, em ordem cronológica, são invalidados;
5. o candidato não pode receber votos: só `ELEGIVEL`, `ELEITO` e `NAOELEITO` recebem votos válidos.

- Os votos inválidos **também ficam no banco**, porque o endpoint #6 precisa contá-los. A validade é calculada na apuração.
- **Eleito**: quem tem mais votos válidos. No empate, vence quem teve o **último voto válido mais cedo**.
  Uma localidade sem votos válidos não tem eleito e devolve 404.
- **#7**: o enunciado lista o parâmetro `numero`, mas ele não faz sentido para a consulta, então foi ignorado.
  No empate, vence o partido de menor código.
- **#8**: no empate, vence o partido cujo eleito teve o último voto mais cedo.
- As consultas **não alteram** a situação dos candidatos, porque são GETs: o resultado é calculado a cada chamada.
