<p align="center">
  <img src="screenshots/banner.png" alt="OBD Dash: dados do motor ao vivo com qualquer adaptador ELM327, no celular e na tela do carro. Mostra o painel no Android Auto com o tema de dia, o painel no celular com o tema escuro e uma viagem com o trajeto no mapa com o tema claro.">
</p>

# OBD Dash

Português · **[English](README.en.md)**

Um painel de carro para Android que usa adaptadores OBD-II ELM327 por Bluetooth, feito com Kotlin e Jetpack Compose.

> [!NOTE]
> **Este projeto é um fork.** O app original é o [OBD Dash, de Bilal Hussain](https://github.com/bilalhq/OBD-Dash), e o crédito pela criação é dele. Esta versão é mantida à parte, sem ligação com o autor original.

### O que este fork acrescenta
- **Conexão com mais adaptadores e carros**, incluindo clones baratos e carros com protocolos antigos (ISO 9141-2 e KWP2000)
- **Aba Adaptador**, com o estado da conexão, um terminal ao vivo e a escolha do protocolo
- **RPM e velocidade mais rápidos** em carros que respondem devagar
- **Fim automático da viagem** 30 segundos depois que o carro para de responder
- **Consumo sem sensor MAF**, calculado pela pressão do coletor e pela cilindrada
- **Carros flex**: gasolina brasileira, etanol ou mistura
- **Correção pela bomba**: o app compara os litros abastecidos com a própria estimativa
- **Português do Brasil**, com escolha de idioma no Perfil, e valores em reais

<details>
<summary><b>Imagens</b> (celular e Android Auto)</summary>

*As imagens são do projeto original, em inglês, e não mostram as novidades deste fork.*

### Celular
<p>
  <img src="screenshots/mockups/phone_dashboard_demo.png" width="260" alt="Painel ao vivo com mostradores de RPM e velocidade e cartões dos sensores">
  <img src="screenshots/mockups/phone_home.png" width="260" alt="Tela inicial com o cartão de conexão e os adaptadores pareados">
  <img src="screenshots/mockups/phone_profile_theme_setting.png" width="260" alt="Perfil com as unidades e o tema do Android Auto">
  <img src="screenshots/mockups/phone_profile_car_tiles.png" width="260" alt="Escolha dos cartões do Android Auto com seis cartões numerados, incluindo o consumo médio da viagem">
</p>

### Viagens
<p>
  <img src="screenshots/mockups/phone_trip_history.png" width="260" alt="Aba de viagens com o histórico do mês: gráfico de distância por dia e totais de distância, combustível, custo, consumo e nota média">
  <img src="screenshots/mockups/phone_trip_map_score.png" width="260" alt="Página da viagem com o trajeto no mapa escuro, colorido por velocidade, e nota de direção 76 com o número de freadas e acelerações bruscas">
  <img src="screenshots/mockups/phone_trip_graphs.png" width="260" alt="Gráficos de velocidade e RPM da viagem com um marcador em 10:47 e pontos nas freadas e acelerações bruscas">
</p>

### Tema claro
Escolha **Perfil → Tema do app → Claro** (ou Sistema, para seguir o celular).
<p>
  <img src="screenshots/mockups/phone_dashboard_demo_light.png" width="260" alt="Painel ao vivo no tema claro">
  <img src="screenshots/mockups/phone_home_light.png" width="260" alt="Tela inicial no tema claro">
  <img src="screenshots/mockups/phone_profile_theme_setting_light.png" width="260" alt="Perfil no tema claro, com o tema do app em Claro">
  <img src="screenshots/mockups/phone_profile_car_tiles_light.png" width="260" alt="Escolha dos cartões do Android Auto no tema claro">
</p>
<p>
  <img src="screenshots/mockups/phone_trip_history_light.png" width="260" alt="Resumo das viagens de novembro de 2026 no tema claro">
  <img src="screenshots/mockups/phone_trip_map_score_light.png" width="260" alt="Página da viagem no tema claro, com o trajeto no mapa e nota de direção 76">
  <img src="screenshots/mockups/phone_trip_graphs_light.png" width="260" alt="Gráficos de velocidade, RPM e acelerador no tema claro">
</p>

### Android Auto
Os cartões das imagens foram escolhidos em **Perfil → Cartões do Android Auto**, com o consumo médio da viagem no lugar do ar da admissão.

**Noite**

![Painel no Android Auto, tema de noite](screenshots/mockups/android_auto_night.png)

**Dia**

![Painel no Android Auto, tema de dia](screenshots/mockups/android_auto_day.png)

*Imagens do emulador no modo demo; as de viagem usam viagens de exemplo. As do Android Auto mostram só o painel desenhado pelo app, sem a moldura e os botões do Android Auto.*

</details>

## Recursos
- Conecta a adaptadores ELM327 **já pareados** por Bluetooth clássico (SPP), incluindo clones baratos: tenta uma conexão não segura, uma segura e o canal RFCOMM 1, e guarda a que funcionou
- Descobre o protocolo do carro sozinho e guarda qual foi. Se a busca automática falhar, reinicia o adaptador e testa um protocolo de cada vez, incluindo os mais lentos, de linha K (ISO 9141-2 e KWP2000), usados em muitos carros mais antigos
- Aba **Adaptador**: mostra o estado do Bluetooth, do adaptador e do carro, o protocolo, a velocidade de leitura e o tempo de resposta, com um terminal ao vivo dos comandos e respostas e a escolha do protocolo (veja [Se não conectar](#se-não-conectar))
- Mostradores grandes e animados de **RPM** (vermelho a partir de 6500) e **velocidade**
- Cartões com tensão da bateria, acelerador, carga do motor, temperatura do motor, ar da admissão, pressão do coletor, fluxo de ar (MAF), avanço da ignição e nível do tanque, cada um com uma barra e cores de alerta. Mostra também o **consumo instantâneo** e o **consumo médio da viagem** (km/L ou mpg, veja [Cálculo do consumo](#cálculo-do-consumo)); a média aparece depois dos primeiros 0,5 km
- Pergunta ao carro quais PIDs ele informa e esconde os cartões que ele não tem
- Alterna entre km/h e °C ou mph e °F, e guarda a escolha
- Reconecta sozinho ao último adaptador usado
- Aba **Códigos**: mostra se a luz da injeção está acesa, lista os códigos guardados (modo 03) e pendentes (modo 07) com a descrição, e apaga os códigos (modo 04) depois de pedir confirmação
- **Autotestes** na aba Códigos: mostra quais testes do próprio carro (catalisador, EVAP, sondas lambda, EGR etc., ou o conjunto para diesel) terminaram desde que os códigos foram apagados, para saber se o carro está pronto para uma inspeção. Também aparece na lista de falhas da tela do carro
- Aba **Viagens**: grava uma viagem sozinho a cada conexão. Ela termina quando você desconecta ou quando o carro fica mais de 30 segundos sem responder (ignição desligada); se o carro voltar a responder, começa outra. Cada viagem tem distância, duração, velocidade média e máxima, RPM máximo e estimativa de gasto e consumo. Toque em uma viagem para ver mais: tempo parado, RPM médio, temperatura máxima do motor, nível do tanque, tempo por velocidade e gráficos de velocidade, RPM, acelerador, carga, vazão de combustível, temperaturas, nível do tanque e bateria, que você arrasta para ler todos os valores de um momento. Os dados ficam em um CSV segundo a segundo (com a posição do GPS), que dá para exportar. A viagem atual é salva a cada 30 s, para não se perder se o app fechar
- **Mapa da viagem:** com a localização permitida, o trajeto é gravado pelo GPS do celular e desenhado em um mapa do OpenStreetMap, colorido por velocidade e ligado ao marcador dos gráficos. É opcional: sem localização, a viagem é gravada do mesmo jeito
- **Nota de direção:** cada viagem recebe uma nota de 0 a 100. Freadas e acelerações bruscas são o que mais tira pontos e ficam marcadas no gráfico de velocidade; andar acima de 75% do corte de giro e marcha lenta por mais de 20% da viagem tiram um pouco. Viagens antigas recebem a nota pelos dados gravados
- **Histórico:** totais da semana, do mês, do ano ou de todo o período (viagens, distância, tempo dirigindo, combustível, custo, consumo, nota média e viagem mais longa), com um gráfico de distância e setas para ver períodos anteriores. Viagens demo não contam
- **Custo do combustível:** coloque o preço (por litro ou galão) em **Perfil → Preço do combustível**, e cada viagem e o histórico mostram quanto custou. A moeda padrão é o real, e dá para trocar. Cada viagem guarda o preço de quando foi gravada
- Modo demo com uma viagem simulada e códigos de falha de exemplo, para testar sem o carro
- Funciona com o celular em pé ou deitado, tem tema claro e escuro (ou segue o celular, em **Perfil → Tema do app**) e mantém a tela ligada enquanto está aberto

## Instalação
Este fork ainda não tem um APK pronto para baixar: é preciso gerar o seu (veja [Compilar e rodar](#compilar-e-rodar)). Android 8.0 ou mais novo.

As [versões do projeto original](https://github.com/bilalhq/OBD-Dash/releases/latest) têm APK, mas não trazem as mudanças deste fork.

> [!IMPORTANT]
> O **Android Auto só mostra o OBD Dash** se o Android achar que o app veio da Play Store. O projeto original recomenda instalar com o **[KingInstaller](https://github.com/fcaronte/KingInstaller)**, em vez de abrir o APK pelo gerenciador de arquivos ou navegador. No celular, o app funciona dos dois jeitos.

## Compilar e rodar
1. Instale o **Android Studio** (qualquer versão recente).
2. Vá em **File → Open** e escolha esta pasta. Espere o Gradle sincronizar; na primeira vez ele baixa o Gradle 8.11.1, o AGP 8.7.3 e a plataforma do SDK 35.
3. Ligue a depuração USB no celular, conecte o cabo e aperte **Run ▶**.
   Ou use **Build → Build App Bundle(s)/APK(s) → Build APK(s)** para gerar um APK e instalar manualmente.
   Instalar pelo Android Studio basta para usar no celular. Para o Android Auto, veja [Instalação](#instalação).

Versão mínima do Android: 8.0 (API 26).

### Testes e verificações
```
./gradlew testDebugUnitTest lintRelease
```
Os testes cobrem a conexão e a busca de protocolo (com um adaptador simulado), a leitura das respostas OBD, dos códigos de falha, dos autotestes e do chassi, o cálculo do consumo, a nota de direção, as viagens salvas e a tradução.

### Versão de lançamento
As versões de lançamento são reduzidas com o R8, não podem ser depuradas e são assinadas com a chave indicada em `keystore.properties`, na raiz do projeto. Esse arquivo e a chave ficam fora do git:
```
storeFile=C:/caminho/para/obd-dash-release.jks
storePassword=…
keyAlias=obddash
keyPassword=…
```
Depois rode `./gradlew assembleRelease`; o APK fica em `app/build/outputs/apk/release/app-release.apk`. Sem o `keystore.properties`, ele sai sem assinatura. Todas as versões precisam da mesma chave, senão o Android não deixa instalar por cima da anterior. Pelo mesmo motivo, um APK deste fork não instala por cima do original.

## Como usar
1. Encaixe o adaptador na tomada OBD-II do carro e ligue a ignição.
2. Faça o pareamento em **Configurações → Bluetooth** do Android. O PIN costuma ser `1234` ou `0000`.
3. Abra o OBD Dash, permita Dispositivos por perto e toque no seu adaptador. Permitir também a localização (opcional) grava o trajeto de cada viagem.

A primeira conexão com um carro pode levar alguns minutos, porque talvez seja preciso testar todos os protocolos. As próximas começam pelo que funcionou da última vez.

### Se não conectar
Abra a aba **Adaptador** e veja o que falhou:
- **Adaptador: Falhou** quer dizer que o celular não conseguiu abrir o Bluetooth. Veja se o adaptador está encaixado e pareado, e se nenhum outro app de OBD está conectado a ele; a maioria aceita uma conexão por vez.
- **Carro (ECU): Sem resposta** quer dizer que o adaptador funciona, mas o carro não respondeu. Ligue a ignição, ou o motor, e conecte de novo.

Se você sabe o protocolo do seu carro, escolha em **Protocolo a usar**. Só ele será testado, a partir da próxima conexão; **Automático** volta a testar todos.

Para relatar um problema, toque em **Copiar** no terminal ou copie `Android/data/com.obddash/files/connection-log.txt` do celular pelo cabo USB. O arquivo fica só no celular e tem a data, o modelo do celular, os erros de Bluetooth e as respostas do adaptador em cada tentativa. Ele não inclui o chassi nem os dados dos sensores.

## Android Auto
A tela do carro mostra RPM, velocidade e seis cartões de sensores com gráficos. Os botões são Códigos (só leitura), Conectar, Demo, unidades e tema.

**Cartões:** em **Perfil → Cartões do Android Auto**, no celular, escolha até seis cartões (tensão da bateria, temperatura do motor, acelerador, carga, ar da admissão, pressão do coletor, fluxo de ar, avanço da ignição, nível do tanque, consumo instantâneo e consumo médio) e a ordem deles. Os que o carro não informa são pulados. Com menos cartões, cada um fica maior; sem nenhum, os mostradores ocupam a tela toda. **Restaurar** volta aos seis iniciais.

**Tema de dia e de noite:** em **Auto** (o padrão), a tela troca entre cores claras e escuras quando os faróis acendem, seguindo o sinal do próprio carro. Dá para fixar em **Dia** ou **Noite** pelo botão de tema na tela do carro ou em **Perfil → Tema do Android Auto**, no celular.

O app é registrado como app de *navegação*, porque só esse tipo pode desenhar a própria tela no Android Auto. Isso tem duas consequências:
- Abrir o OBD Dash na tela do carro fecha o Google Maps, já que só um app de navegação funciona por vez.
- Ele não pode ser publicado na Play Store; a instalação é só manual.

Para ativar:
1. Confira se o OBD Dash foi instalado como explicado em [Instalação](#instalação). Se não foi, desinstale e instale de novo. Desinstalar apaga as viagens e o perfil, então exporte antes o que quiser guardar.
2. No celular, abra as **configurações do Android Auto**, desça até o fim e toque 10 vezes em **Versão** para liberar as configurações do desenvolvedor.
3. Abra o **menu ⋮ → Configurações do desenvolvedor** e ligue **Fontes desconhecidas**.
4. Conecte ao carro. O OBD Dash aparece na lista de apps.

Antes de usar no carro pela primeira vez, abra o app no celular e conecte ao adaptador uma vez. Depois disso, a tela do carro conecta sozinha.

O celular e a tela do carro usam a mesma conexão (`ObdController`, que pertence ao `ObdApp`).

## Cálculo do consumo
Se o carro informa a vazão de combustível (PID 5E), o app usa esse valor. A maioria não informa, então o app calcula pelo ar que entra no motor:
- **Com sensor MAF**, o fluxo de ar é medido.
- **Sem ele**, é calculado pela pressão do coletor, temperatura do ar da admissão, RPM e cilindrada, que você precisa preencher em **Perfil → Motor e tanque**. Se o carro avisa que cortou a injeção ao desacelerar engrenado, o consumo conta como zero.

O combustível sai do fluxo de ar e do tipo de combustível. **Flex** serve para gasolina brasileira (30% de etanol), etanol ou mistura; a parte de etanol no tanque vem do carro (PID 52) ou, se ele não informa, de **Perfil → Combustível**. Se o carro informa a mistura que está buscando (PID 44), ela também entra na conta.

Para corrigir a estimativa, encha o tanque até o automático da bomba e informe os litros em **Perfil → Tanque cheio**. A partir do segundo tanque cheio, com a distância rodada desde o último, o app compara a bomba com os próprios números e ajusta a correção. Em carros flex, ele também calcula a nova mistura (preencha o tamanho do tanque).

## Estrutura do projeto
```
app/src/main/java/com/obddash/
  MainActivity.kt        entrada do app (mantém a tela ligada)
  ObdApp.kt              Application; guarda o ObdController compartilhado
  Tr.kt, Portuguese.kt   textos do app no idioma do celular
  FuelEstimate.kt        consumo pelo ar do motor e correção pelo tanque cheio
  ObdController.kt       conexão, leitura dos sensores, modo demo, códigos e viagens
  car/                   Android Auto: serviço, tela dos mostradores (Canvas) e lista de falhas
  obd/Elm327.kt          comandos do ELM327, inicialização e busca de protocolo
  obd/BtSockets.kt       formas de abrir o Bluetooth, com tempo limite
  obd/ObdProtocol.kt     protocolos que podem ser escolhidos na aba Adaptador
  obd/LinkMonitor.kt     estado da conexão e linhas do terminal da aba Adaptador
  obd/ConnectionTrace.kt texto de cada tentativa para o connection-log.txt
  obd/ObdParser.kt       leitura das respostas (PIDs, PIDs disponíveis, ATRV)
  obd/PollPlan.kt        qual sensor ler em seguida
  obd/CarSilence.kt      percebe quando o carro para de responder, para encerrar a viagem
  obd/Pid.kt             PIDs e como decodificar cada um (novos PIDs entram aqui)
  obd/Dtc.kt             leitura dos códigos de falha (CAN e não CAN) e descrições
  trips/Trips.kt         viagem, arquivo JSON, gravação e leitura do CSV
  trips/DrivingScore.kt  nota de direção e detecção de freadas e acelerações bruscas
  trips/LocationTracker.kt  GPS para o trajeto
  ui/App.kt              permissões, navegação, barra do topo e tela de conexão
  ui/AdapterScreen.kt    aba Adaptador: estado, escolha do protocolo e terminal
  ui/CodesScreen.kt      aba Códigos
  ui/TripsScreen.kt      aba Viagens
  ui/TripDetail.kt       página da viagem, com números, nota e gráficos
  ui/TripMap.kt          trajeto em um mapa do OpenStreetMap (osmdroid)
  ui/TripHistory.kt      totais por semana, mês e ano
  ui/Common.kt           cartões e formatação de unidades
  ui/Dashboard.kt        painel e cartões
  ui/Gauge.kt            mostrador em arco desenhado em um Canvas

app/src/test/java/com/obddash/
  ProfileTest.kt         perfil do carro (corte de giro, preço, gravação) e leitura do chassi
  TrTest.kt              todo texto tem tradução
  FuelEstimateTest.kt    consumo, misturas e correção pelo tanque cheio
  obd/                   conexão e busca de protocolo, estado da conexão, respostas OBD, códigos e autotestes
  trips/                 nota de direção e viagens salvas

.github/workflows/ci.yml   testes, lint e versão de lançamento no GitHub Actions
```

Para adicionar uma leitura, crie uma entrada em `Pid` com o código do modo 01, a faixa e a fórmula. Ela aparece na aba Sensores.

### Idiomas
O app segue o idioma do celular: português se ele estiver em português, inglês nos outros casos. Para fixar um dos dois, use **Perfil → Idioma**. O texto em inglês continua no código, dentro de `tr("…")`, e as traduções ficam em `Portuguese.kt`. Um teste acusa os textos sem tradução.

## Limitações
- O consumo é uma estimativa (veja [Cálculo do consumo](#cálculo-do-consumo)). Em carros a diesel, o valor sai errado se o carro não informar a vazão de combustível, e fica em branco sem ela e sem sensor MAF. Com o pé embaixo, a estimativa fica abaixo do real nos carros que não informam a mistura, porque o motor injeta combustível extra.
- O cálculo sem MAF e os PIDs 44, 52 e 5E ainda não foram conferidos com um abastecimento real.
- As descrições cobrem os códigos genéricos mais comuns. Códigos próprios da montadora mostram só a categoria.
- Adaptadores que só têm BLE (alguns Vgate iCar Pro BLE e OBDLink CX) precisam de outro tipo de conexão e não funcionam. Os de Bluetooth clássico e os que têm os dois funcionam.
- A velocidade de leitura depende do adaptador. Clones baratos fazem de 5 a 10 leituras por segundo, e carros com protocolos mais antigos, de linha K (ISO 9141-2 e KWP), respondem ainda mais devagar, cerca de 4 por segundo. Por isso, RPM e velocidade ficam com duas de cada três leituras, e os outros sensores se revezam.
- O projeto original ainda não tem uma licença definida.
