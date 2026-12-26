# Agendamento de transferências

Sistema para agendar transferências financeiras, com cálculo da taxa conforme a data e extrato de todos os agendamentos, com busca e filtros.

![Tela com o formulário de nova transferência e o extrato](docs/tela.png)

## Versão no ar

- **Aplicação:** https://agendamento-transferencias.onrender.com
- **Documentação da API (Swagger):** https://agendamento-transferencias-api.onrender.com

A hospedagem é gratuita: depois de 15 minutos sem uso, a API é desligada e leva cerca de 1 minuto para voltar. Quando isso acontece, os agendamentos são apagados.

## Como rodar

Você precisa de **JDK 11** e **Node.js 22**. A API também foi testada com o JDK 21, compilando para o Java 11. O Maven não precisa ser instalado, porque o projeto traz o Maven Wrapper.

**1. API**, em http://localhost:8080, que abre a documentação no Swagger:

```bash
cd backend
./mvnw spring-boot:run
```

**2. Front**, em outro terminal:

```bash
cd frontend
npm install
npm run dev
```

Abra http://localhost:5173.

No Prompt de Comando do Windows, use `mvnw.cmd` no lugar de `./mvnw`. Os agendamentos ficam em memória e são apagados quando a API reinicia.

## Testes

| O que roda | Onde | Comando |
|---|---|---|
| Todos os testes da API | `backend/` | `./mvnw verify` |
| Só os unitários | `backend/` | `./mvnw test` |
| Só os de integração | `backend/` | `./mvnw verify -DskipUnitTests` |
| Testes do front | `frontend/` | `npm test` |

O GitHub Actions roda os testes da API e do front, além do build do front, em cada pull request. A `main` só aceita mudanças com tudo passando.

## Cálculo da taxa

**taxa = valor fixo + (valor da transferência × percentual)**, arredondada para 2 casas.

| Dias até a transferência | Valor fixo | Percentual | Taxa sobre R$ 1.000,00 |
|---|---|---|---|
| 0 | R$ 3,00 | 2,5% | R$ 28,00 |
| 1 a 10 | R$ 12,00 | 0,0% | R$ 12,00 |
| 11 a 20 | R$ 0,00 | 8,2% | R$ 82,00 |
| 21 a 30 | R$ 0,00 | 6,9% | R$ 69,00 |
| 31 a 40 | R$ 0,00 | 4,7% | R$ 47,00 |
| 41 a 50 | R$ 0,00 | 1,7% | R$ 17,00 |

Fora dessas faixas não há taxa aplicável, e a transferência é recusada. O calendário da tela só oferece datas permitidas; para ver o alerta, **digite** uma data para daqui a mais de 50 dias.

## API

| Rota | O que faz |
|---|---|
| `GET /api/transfers/date-range` | Informa a primeira e a última data com taxa aplicável |
| `POST /api/transfers/simulation` | Calcula a taxa sem gravar nada |
| `POST /api/transfers` | Agenda a transferência |
| `GET /api/transfers` | Lista todos os agendamentos, do mais recente para o mais antigo |

Exemplo de agendamento (troque a data por uma entre 11 e 20 dias a partir de hoje):

```json
{
  "sourceAccount": "0012345678",
  "destinationAccount": "9876543210",
  "amount": 1000.00,
  "transferDate": "2027-01-07",
  "expectedFee": 82.00
}
```

`expectedFee` é a taxa que o usuário viu na simulação. O servidor a usa só para comparar com a que ele mesmo calcula.

O cabeçalho opcional `Idempotency-Key` recebe um UUID que identifica a tentativa. Repetir a mesma chave devolve o agendamento já gravado, sem criar outro.

Toda resposta traz o cabeçalho `X-Request-Id`, que identifica a requisição nos logs da API.

| Status | Quando acontece |
|---|---|
| 400 | Campo ausente ou em formato inválido, ou `Idempotency-Key` que não é um UUID |
| 409 | A taxa mudou entre a simulação e a confirmação |
| 422 | Não há taxa aplicável, as contas de origem e destino são iguais, ou a `Idempotency-Key` já foi usada em outra transferência |

## Decisões arquiteturais

**API em camadas.** O controller cuida do HTTP, o service coordena o agendamento, o repository acessa o banco, e o cálculo da taxa fica em um pacote próprio. Para uma única entidade, uma arquitetura mais elaborada traria mais estrutura do que benefício.

**Faixas de taxa no `application.yml`.** Todas usam a mesma fórmula e só mudam os números, então alterar ou criar uma faixa não exige mexer no código. A aplicação não sobe se houver faixas sobrepostas. Um banco faria sentido se as taxas precisassem ser editadas pelo negócio, com histórico.

**Regra de taxa só na API.** O front consulta a simulação em vez de repetir o cálculo, e assim os dois nunca divergem.

**Taxa conferida na confirmação.** A taxa pode mudar entre a simulação e a confirmação, por exemplo na virada do dia. Nesse caso, a API recusa e o usuário confirma de novo, já vendo o novo valor.

**Repetir não duplica.** Se a conexão cair depois de a API gravar e antes de responder, o usuário não sabe se deu certo. O front envia a mesma `Idempotency-Key` ao tentar de novo, e a API devolve o agendamento original. Uma restrição única no banco cobre duas tentativas simultâneas.

**Regra da taxa gravada com o agendamento.** Além do valor, ficam registrados a faixa de dias, o valor fixo e o percentual usados. Se a tabela mudar, o extrato continua explicando corretamente os agendamentos antigos.

**Filtros do extrato no navegador.** A API já devolve o extrato completo, então filtrar na tela é imediato e não gera novas chamadas. Com paginação, o filtro passaria para a API.

**DTOs separados da entidade.** O cliente não consegue definir a taxa nem o momento do agendamento, que são sempre do servidor.

**`BigDecimal` na API e centavos inteiros no front.** Números de ponto flutuante introduzem erro em cálculos com dinheiro.

**Logs com identificador da requisição.** Cada agendamento e cada recusa ficam registrados com o mesmo identificador devolvido em `X-Request-Id`, o que permite ir de um erro no navegador direto ao log. Os números das contas não são registrados.

**OpenTelemetry na API.** Na versão no ar, cada requisição gera um rastro com o tempo total e o das consultas ao banco, ligado aos logs. O padrão aberto permite trocar o serviço que recebe os dados só mudando variáveis de ambiente. O IP de quem acessa é removido antes do envio. Localmente fica desligado; para ligar, defina `OTEL_SDK_DISABLED=false` e `OTEL_EXPORTER_OTLP_ENDPOINT`.

**Medição de uso separada, com Umami.** O OpenTelemetry mostra como a API se comportou, mas não o que a pessoa fez na tela. Na versão no ar, o front registra as etapas do uso, como simular a taxa e confirmar, sem enviar contas nem valores. Localmente fica desligado.

**Datas e fusos.** "Hoje" é definido pelo fuso `America/Sao_Paulo`, e não pelo do servidor, que na nuvem costuma ser UTC. O momento do agendamento é gravado em UTC, e a data da transferência é um dia do calendário, sem hora nem fuso.

**Spring Boot 2.7.** É a última linha compatível com Java 11, exigido no enunciado; a versão 3 pede Java 17. Em contrapartida, o suporte gratuito da 2.7 já terminou, então em um projeto novo eu usaria uma versão mais recente do Java e do Spring Boot.

**Deploy descrito em código.** O `render.yaml` define os dois serviços, que só são publicados depois dos testes. O front é um site estático separado da API, para abrir na hora mesmo quando ela está desligada.

## O que assumi

O enunciado não define estes pontos:

- Cada `X` do padrão da conta (`XXXXXXXXXX`) é um número. O enunciado define as 10 posições, mas não diz se letras são aceitas.
- As contas de origem e destino devem ser diferentes.
- A taxa é somada ao valor da transferência, e não descontada dele.
- Os dias são contados pelo calendário: agendar às 23h para o dia seguinte conta como 1 dia.

## Versões e ferramentas

| Parte | Tecnologias |
|---|---|
| API | Java 11, Spring Boot 2.7.18 (Web, Data JPA, Validation), H2, OpenTelemetry, Maven |
| Front | Vue 3.5, TypeScript 6, Vite 8, Tailwind CSS 4, ícones Lucide |
| Testes | JUnit 5, Mockito, AssertJ e MockMvc na API; Vitest e Vue Test Utils no front |
| Documentação da API | Swagger UI, com springdoc-openapi |
| CI e deploy | GitHub Actions, Docker e Render |
| Apoio | Assistente de IA na escrita do código, dos testes e da documentação, com as decisões avaliadas por mim |
