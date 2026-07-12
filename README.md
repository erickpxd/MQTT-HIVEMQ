# MQTT-HIVEMQ

Projeto acadêmico em Java 21 com Maven para a disciplina de Introdução à IoT.

O sistema simula o controle de acesso de uma porta automática de academia usando MQTT, HiveMQ e JSON. A aplicação roda no terminal e representa o fluxo de sensores de identificação, autorização de usuários, acionamento da porta e cálculo do tempo de permanência de cada pessoa no ambiente.

## Objetivo

Simular uma solução IoT para controle de entrada e saída em uma academia.

Na simulação, um usuário informa seu identificador pelo menu. O sistema simula a leitura por cartão magnético ou QR Code, publica o evento em um tópico MQTT, valida se o usuário pode acessar a academia, aciona a porta automática e registra o tempo de permanência.

## Tecnologias

- Java 21
- Maven
- HiveMQ MQTT Client
- Gson
- dotenv-java
- MQTT 5 com TLS
- JSON
- Execução via terminal
- Armazenamento em memória

## Requisitos Atendidos

Esta simulação contém:

- Um controlador que simula a leitura de dois sensores e publica os dados via protocolo MQTT.
- Um sensor de cartão magnético.
- Um sensor de QR Code.
- Um simulador de atuador que permite abrir e fechar a porta.
- Uso de um broker MQTT, como HiveMQ ou Mosquitto.
- Um subscriber que autoriza, bloqueia ou nega o acesso de usuários não autorizados.
- Um subscriber que calcula o tempo de permanência de cada usuário no ambiente.
- Um menu com ações simples para controlar a simulação.
- Serialização dos dados em JSON antes da publicação.
- Desserialização do JSON nos subscribers que consomem os dados.
- Armazenamento em memória usando estruturas Java como `Map`, `List` e `Set`.
- Nenhum banco de dados real.

## Fluxo da Simulação

```text
Sensor de identificacao
  -> Controlador de acesso
  -> Evento JSON
  -> Broker MQTT
  -> Subscriber de autorizacao
  -> Comando para porta
  -> Atuador da porta automatica
  -> Subscriber de permanencia
  -> Relatorio em memoria
```

## Topicos MQTT

```text
controle-acesso/sensores/eventos
controle-acesso/autorizacao/resposta
controle-acesso/porta/comando
controle-acesso/porta/status
controle-acesso/permanencia/eventos
controle-acesso/relatorio
```

## Menu

A aplicação exibe um menu no terminal:

```text
========================================
     CONTROLE DE ACESSO MQTT
========================================
1 - Simular entrada por cartao
2 - Simular saida por cartao
3 - Simular entrada por QR Code
4 - Simular saida por QR Code
5 - Abrir porta manualmente
6 - Fechar porta manualmente
7 - Mostrar estado da porta
8 - Mostrar usuarios autorizados
9 - Mostrar usuarios dentro do ambiente
10 - Gerar relatorio de permanencia
0 - Encerrar sistema
========================================
```

## Usuarios Simulados

Os usuários são cadastrados diretamente no código:

```text
USR001 - Erick Lima - autorizado
USR002 - Rodolfo Lima - autorizado
USR003 - Maria Silva - autorizado
USR999 - Usuario Desconhecido - nao autorizado
```

Também é possível informar qualquer identificador manualmente no menu para testar acessos autorizados, negados ou usuários inexistentes.

## Exemplo de Evento JSON

```json
{
  "usuarioId": "USR001",
  "nomeUsuario": "Erick Lima",
  "tipoSensor": "CARTAO",
  "tipoEvento": "ENTRADA",
  "dataHora": "2026-07-10T14:30:00"
}
```

## Configuracao do MQTT

As credenciais reais do broker MQTT não devem ser versionadas.

Crie um arquivo `.env` na raiz do projeto usando o `.env.example` como modelo:

```env
HIVEMQ_HOST=SEU_HOST_HIVEMQ
HIVEMQ_PORT=8883
HIVEMQ_USERNAME=SEU_USUARIO_HIVEMQ
HIVEMQ_PASSWORD=SUA_SENHA_HIVEMQ
```

O arquivo `.env` está no `.gitignore`. Apenas o `.env.example` deve ser enviado ao repositório.

## Como Executar no Terminal

Compile o projeto:

```bash
mvn clean compile
```

Execute a aplicação:

```bash
mvn exec:java
```

## Como Executar no IntelliJ IDEA

1. Abra o projeto como projeto Maven.
2. Aguarde o IntelliJ importar as dependências.
3. Crie o arquivo `.env` na raiz do projeto.
4. Configure as variáveis do HiveMQ no `.env`.
5. Execute a classe `org.example.Main`.

## Estrutura Principal

```text
src/main/java/org/example
├── Main.java
├── actuator
│   └── PortaAutomatica.java
├── config
│   ├── MqttConfig.java
│   └── MqttConnectionFactory.java
├── controller
│   └── ControladorAcesso.java
├── menu
│   └── MenuConsole.java
├── model
│   ├── ComandoPorta.java
│   ├── EstadoPorta.java
│   ├── EventoAcesso.java
│   ├── RegistroPermanencia.java
│   ├── RespostaAutorizacao.java
│   └── Usuario.java
├── publisher
│   └── EventoPublisher.java
├── sensor
│   ├── SensorCartao.java
│   ├── SensorIdentificacao.java
│   └── SensorQrCode.java
├── service
│   ├── AutorizacaoService.java
│   ├── PermanenciaService.java
│   └── RelatorioService.java
└── subscriber
    ├── AutorizacaoSubscriber.java
    ├── PermanenciaSubscriber.java
    └── PortaSubscriber.java
```

## Observacoes

- A porta abre por comando MQTT e fecha automaticamente após alguns segundos.
- Usuários não autorizados ou inexistentes têm o acesso negado.
- Entradas duplicadas são bloqueadas.
- Saídas sem entrada registrada são tratadas com mensagem amigável.
- O relatório mostra entrada, saída, tempo total de permanência e situação atual.

## Conclusao

Com o desenvolvimento deste projeto, foi possivel compreender de forma pratica como os conceitos de Internet das Coisas podem ser aplicados em um sistema realista de controle de acesso, como uma porta automatica de academia.

Durante a implementacao, aprendemos que sensores, atuadores e sistemas de processamento podem se comunicar de forma desacoplada usando o protocolo MQTT. O sensor nao precisa conhecer diretamente quem vai autorizar o acesso ou abrir a porta; ele apenas publica uma mensagem em um topico. A partir disso, os subscribers recebem os dados, processam as regras do sistema e executam as acoes necessarias.

Tambem foi possivel entender melhor o papel do broker MQTT, como HiveMQ ou Mosquitto. Ele funciona como intermediario entre quem publica e quem consome mensagens, permitindo que diferentes partes do sistema trabalhem de forma independente. Esse modelo facilita a organizacao de sistemas IoT, pois cada componente possui uma responsabilidade clara.

Outro aprendizado importante foi o uso de JSON para transportar dados entre os componentes. O projeto mostrou como transformar objetos Java em JSON antes da publicacao e como converter o JSON novamente em objetos Java nos subscribers. Isso torna a comunicacao mais padronizada e facilita a integracao com outros sistemas.

O projeto tambem reforcou conceitos de programacao orientada a objetos em Java, como separacao de responsabilidades, encapsulamento e organizacao em pacotes. Cada classe ficou responsavel por uma parte da simulacao: sensores, controlador, publisher, subscribers, atuador, servicos e menu.

Por fim, a atividade mostrou que nem todo sistema precisa de banco de dados para simular um fluxo completo. Para esta proposta academica, estruturas em memoria como `Map`, `List` e `Set` foram suficientes para armazenar usuarios autorizados, controlar quem esta dentro do ambiente e gerar o relatorio de permanencia.

Assim, o projeto permitiu aprender na pratica como construir uma aplicacao IoT simples, organizada e funcional, integrando Java, Maven, MQTT, HiveMQ, JSON e execucao via terminal.
