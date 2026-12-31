package com.obddash

/** Brazilian Portuguese for the texts passed to [tr], keyed by the English in the code. */
internal val PORTUGUESE: Map<String, String> = buildMap {
    // --- Navigation, top bar and start screen
    put("Live", "Painel")
    put("Sensors", "Sensores")
    put("Codes", "Códigos")
    put("Trips", "Viagens")
    put("Adapter", "Adaptador")
    put("Disconnect", "Desconectar")
    put("Demo", "Demo")
    put("Connected", "Conectado")
    put("Connecting", "Conectando")
    put("Connecting…", "Conectando…")
    put("Error", "Erro")
    put("Offline", "Desconectado")
    put("This trip has no logged data yet.", "Esta viagem ainda não tem dados gravados.")
    put("OBD Dash trip log", "Registro de viagem do OBD Dash")
    put("Export trip log", "Exportar registro da viagem")
    put("Keep trips recording", "Continuar gravando as viagens")
    put(
        "Android may stop OBD Dash while you use other apps, which cuts trips short. " +
            "Allow it to run in the background. On OPPO, Realme and OnePlus phones, also turn on " +
            "“Allow background activity” in the app's battery settings.",
        "O Android pode fechar o OBD Dash enquanto você usa outros apps, e a viagem é cortada. " +
            "Permita que ele rode em segundo plano. Em celulares OPPO, Realme e OnePlus, ative também " +
            "“Permitir atividade em segundo plano” nas configurações de bateria do app.",
    )
    put("Allow", "Permitir")
    put("App settings", "Config. do app")
    put("Add driver & car info", "Adicione seus dados e os do carro")
    put("Name your car, set fuel type, tank size and redline.", "Nome do carro, combustível, tamanho do tanque e corte de giro.")
    put("Set up", "Preencher")
    put("Cancel", "Cancelar")
    put("Couldn't connect", "Não foi possível conectar")
    put("Try again", "Tentar de novo")
    put("This device doesn't have Bluetooth.", "Este aparelho não tem Bluetooth.")
    put("Allow Bluetooth", "Permitir Bluetooth")
    put(
        "OBD Dash needs the Nearby devices permission to talk to your OBD-II adapter.",
        "O OBD Dash precisa da permissão Dispositivos por perto para falar com o adaptador OBD-II.",
    )
    put("Grant permission", "Dar permissão")
    put("Bluetooth is off", "O Bluetooth está desligado")
    put("Turn it on to find your adapter.", "Ligue para encontrar o adaptador.")
    put("Turn on Bluetooth", "Ligar o Bluetooth")
    put("Try demo mode", "Testar o modo demo")
    put("Tip", "Dica")
    put(
        "Plug the adapter into the OBD-II port (usually under the steering wheel), turn the ignition on, " +
            "then pair it in Android Bluetooth settings. The PIN is usually 1234 or 0000.",
        "Encaixe o adaptador na tomada OBD-II (geralmente embaixo do volante), ligue a ignição " +
            "e faça o pareamento nas configurações de Bluetooth do Android. O PIN costuma ser 1234 ou 0000.",
    )
    put("Hi, %s", "Olá, %s")
    put("Connect your car", "Conecte seu carro")
    put("Pick your adapter below to connect to your %s.", "Escolha o adaptador abaixo para conectar ao seu %s.")
    put(
        "Pick your OBD-II adapter below for live gauges, sensor data, trouble codes and trip logs.",
        "Escolha o adaptador OBD-II abaixo para ver o painel, os sensores, os códigos de falha e as viagens.",
    )
    put("Paired adapters", "Adaptadores pareados")
    put("Pair new", "Parear novo")
    put("No paired devices yet", "Nenhum aparelho pareado")
    put(
        "Pair your OBD-II adapter in Bluetooth settings, then come back here.",
        "Faça o pareamento do adaptador OBD-II nas configurações de Bluetooth e volte aqui.",
    )
    put("Open Bluetooth settings", "Abrir config. de Bluetooth")
    put("Last used", "Último usado")

    // --- Connection messages
    put("Connection lost. Reconnecting (%d/%d)…", "Conexão perdida. Reconectando (%d/%d)…")
    put("Connecting to %s…", "Conectando a %s…")
    put("Connecting to %s (%d/%d)…", "Conectando a %s (%d/%d)…")
    put("Talking to the car…", "Falando com o carro…")
    put("Simulated data", "Dados simulados")
    put("Demo adapter", "Adaptador demo")
    put("Bluetooth permission was denied.", "A permissão de Bluetooth foi negada.")
    put(
        "Couldn't reach the adapter. Make sure it's plugged in, the ignition is on, and no other OBD app is connected to it.",
        "Não foi possível falar com o adaptador. Veja se ele está encaixado, se a ignição está ligada e se nenhum outro app de OBD está conectado a ele.",
    )
    put(
        "Lost connection to the adapter. Make sure it's plugged in, the ignition is on, and no other app is connected to it.",
        "A conexão com o adaptador caiu. Veja se ele está encaixado, se a ignição está ligada e se nenhum outro app está conectado a ele.",
    )
    put(
        "The adapter is connected, but the car didn't answer. Turn the ignition ON (or start the engine) and try again.",
        "O adaptador está conectado, mas o carro não respondeu. LIGUE a ignição (ou o motor) e tente de novo.",
    )
    put("Adapter closed the connection", "O adaptador fechou a conexão")
    put("Lost connection to the adapter", "A conexão com o adaptador caiu")
    put("The adapter stopped responding", "O adaptador parou de responder")
    put("connected, but the adapter didn't reply", "conectou, mas o adaptador não respondeu")
    put("Channel 1 isn't available on this phone", "O canal 1 não está disponível neste celular")
    put("Unknown adapter", "Adaptador desconhecido")
    put("no voltage", "sem tensão")
    put("Unknown protocol", "Protocolo desconhecido")
    put("Auto", "Auto")
    put("Protocol %s", "Protocolo %s")
    put("no reply", "sem resposta")
    put(
        "Only %s was tried. Choose Automatic on the Adapter tab to try them all.",
        "Só %s foi testado. Escolha Automático na aba Adaptador para testar todos.",
    )

    // --- Dashboard
    put("Engine", "Motor")
    put("Speed", "Velocidade")
    put("LAST 60 S", "ÚLTIMOS 60 S")
    put("%.1f readings/s", "%.1f leituras/s")
    put("● Trip %s", "● Viagem %s")
    put("Battery", "Bateria")
    put("Instant economy", "Consumo agora")
    put("Trip fuel avg", "Média da viagem")

    // --- Adapter tab
    put("Protocol to use", "Protocolo a usar")
    put("A change applies the next time you connect", "A mudança vale na próxima conexão")
    put("Choose protocol", "Escolher protocolo")
    put("Automatic", "Automático")
    put("CAN 11-bit 500k", "CAN 11 bits 500k")
    put("CAN 29-bit 500k", "CAN 29 bits 500k")
    put("CAN 11-bit 250k", "CAN 11 bits 250k")
    put("CAN 29-bit 250k", "CAN 29 bits 250k")
    put("KWP2000 fast", "KWP2000 rápido")
    put("KWP2000 5-baud", "KWP2000 5 bauds")
    put("Demo mode", "Modo demo")
    put("Car (ECU)", "Carro (ECU)")
    put("Simulated", "Simulado")
    put("Not connected", "Não conectado")
    put("Reached, now closed", "Conectou e fechou")
    put("Failed", "Falhou")
    put("Searching…", "Procurando…")
    put("Answering", "Respondendo")
    put("No answer", "Sem resposta")
    put("On", "Ligado")
    put("Off", "Desligado")
    put("OBD protocol", "Protocolo OBD")
    put("Read speed", "Velocidade de leitura")
    put("%.1f/s · avg %.1f · max %.1f", "%.1f/s · méd. %.1f · máx. %.1f")
    put("Response time", "Tempo de resposta")
    put("Adapter version", "Versão do adaptador")
    put("Battery voltage", "Tensão da bateria")
    put("Commands sent", "Comandos enviados")
    put("Faults", "Problemas")
    put("%d errors · %d silent", "%d erros · %d sem resposta")
    put("Connect", "Conectar")
    put("Resume", "Continuar")
    put("Pause", "Pausar")
    put("Copy", "Copiar")
    put("Commands and replies appear here once you connect to an adapter.", "Os comandos e as respostas aparecem aqui quando você conectar a um adaptador.")
    put("Insecure", "Não seguro")
    put("Secure", "Seguro")
    put("Channel 1", "Canal 1")
    put("Reconnecting to %s", "Reconectando a %s")
    put("Connecting to %s", "Conectando a %s")
    put("Bluetooth open (%s)", "Bluetooth aberto (%s)")
    put("Bluetooth %s failed: %s", "Bluetooth %s falhou: %s")
    put("Trying: %s", "Testando: %s")
    put("(VIN hidden)", "(chassi oculto)")
    put("no reply in %d ms", "sem resposta em %d ms")
    put("(empty)", "(vazio)")
    put("Car answered: %s", "O carro respondeu: %s")
    put("The car didn't answer on any protocol", "O carro não respondeu em nenhum protocolo")
    put("Link failed: %s", "A conexão falhou: %s")
    put("Disconnected", "Desconectado")

    // --- Trouble codes
    put("Trouble codes", "Códigos de falha")
    put(
        "Connect to your adapter on the Live tab (or start demo mode) to read and clear trouble codes.",
        "Conecte ao adaptador na aba Painel (ou use o modo demo) para ler e apagar os códigos de falha.",
    )
    put("Reading from the car…", "Lendo do carro…")
    put("No trouble codes", "Nenhum código de falha")
    put("The car isn't reporting any stored or pending faults.", "O carro não informou nenhum código guardado nem pendente.")
    put("Stored", "Códigos guardados")
    put("Confirmed faults. These turn on the check-engine light.", "Falhas confirmadas. São elas que acendem a luz da injeção.")
    put("Pending", "Códigos pendentes")
    put("Faults seen once that haven't been confirmed yet.", "Falhas que apareceram uma vez e ainda não foram confirmadas.")
    put(
        "Descriptions are the generic SAE meanings. Manufacturer-specific codes (for example P1xxx) " +
            "mean different things on different makes, so look those up for your car.",
        "As descrições seguem o padrão genérico da SAE. Códigos próprios da montadora (como os P1xxx) " +
            "mudam de uma marca para outra, então procure o significado para o seu carro.",
    )
    put("Clear trouble codes?", "Apagar os códigos de falha?")
    put(
        "This turns off the check-engine light and resets the emissions readiness monitors. " +
            "It doesn't fix the underlying problem, and the car may need several drives before it " +
            "can pass an emissions inspection. It's best done with the engine off and the ignition on.",
        "Isso apaga a luz da injeção e zera os autotestes. " +
            "O defeito em si não é consertado, e o carro pode precisar rodar algumas vezes até " +
            "poder passar em uma inspeção de emissões. O melhor é fazer com o motor desligado e a ignição ligada.",
    )
    put("Clear codes", "Apagar códigos")
    put("CHECK ENGINE LIGHT", "LUZ DA INJEÇÃO")
    put("ON", "ACESA")
    put("OFF", "APAGADA")
    put("unknown", "desconhecida")
    put("STORED CODES", "CÓDIGOS GUARDADOS")
    put("Read again", "Ler de novo")
    put("Read codes", "Ler códigos")
    put("EMISSIONS READINESS", "AUTOTESTES")
    put("complete", "concluídos")
    put("All complete", "Todos concluídos")
    put("%d not ready", "%d sem concluir")
    put(
        "These are the car's own emissions self-tests%s. Clearing codes or disconnecting the battery resets them, " +
            "and they finish again after a few days of normal driving. Inspection rules differ by region, and some allow " +
            "one or two incomplete monitors.",
        "São testes de emissões que o próprio carro faz%s. Apagar os códigos ou desligar a bateria zera esses testes, " +
            "e eles terminam de novo depois de alguns dias de uso normal. As regras de inspeção mudam de um lugar para outro, " +
            "e algumas aceitam um ou dois testes não concluídos.",
    )
    put(" (diesel set)", " (conjunto para diesel)")
    put("Runs continuously", "Roda o tempo todo")
    put("Complete", "Concluído")
    put("Not ready", "Não concluído")
    put("Manufacturer-specific", "Próprio da montadora")
    put("Couldn't read codes: %s", "Não foi possível ler os códigos: %s")
    put("Couldn't clear codes: %s", "Não foi possível apagar os códigos: %s")
    put("Codes cleared.", "Códigos apagados.")
    put("Codes cleared. If a fault is still present, the code will come back.", "Códigos apagados. Se o defeito continuar, o código volta.")
    put(
        "The car refused to clear the codes. Try with the engine off and the ignition on.",
        "O carro não aceitou apagar os códigos. Tente com o motor desligado e a ignição ligada.",
    )

    // --- Emissions self-tests
    put("Misfire", "Falha de ignição")
    put("Fuel system", "Sistema de combustível")
    put("Components", "Componentes")
    put("Catalyst", "Catalisador")
    put("Heated catalyst", "Catalisador aquecido")
    put("Evaporative system", "Vapores de combustível (EVAP)")
    put("Secondary air system", "Ar secundário")
    put("A/C refrigerant", "Gás do ar-condicionado")
    put("Oxygen sensor", "Sonda lambda")
    put("Oxygen sensor heater", "Aquecedor da sonda lambda")
    put("EGR system", "Sistema EGR")
    put("NMHC catalyst", "Catalisador NMHC")
    put("NOx / SCR aftertreatment", "Pós-tratamento de NOx / SCR")
    put("Boost pressure", "Pressão do turbo")
    put("Exhaust gas sensor", "Sensor de gases do escape")
    put("Particulate filter", "Filtro de partículas")
    put("EGR / VVT system", "Sistema EGR / VVT")

    // --- Sensors tab
    put("All sensors", "Todos os sensores")
    put(
        "Connect to your adapter on the Live tab (or start demo mode) to see every reading the car reports.",
        "Conecte ao adaptador na aba Painel (ou use o modo demo) para ver tudo o que o carro informa.",
    )
    put("Filter sensors", "Filtrar sensores")
    put("Clear filter", "Limpar filtro")
    put("No sensors match \"%s\".", "Nenhum sensor com \"%s\".")
    put(
        "RPM and speed refresh most often, then the throttle and the readings behind the fuel estimate. " +
            "Everything else takes turns in the background, so those readings can be up to a minute old.",
        "RPM e velocidade são os que mais atualizam, depois o acelerador e as leituras usadas no cálculo de consumo. " +
            "O resto se reveza em segundo plano, então pode estar com até um minuto de atraso.",
    )
    put("Protocol", "Protocolo")
    put("Vehicle identification number", "Número do chassi (VIN)")
    put("reading…", "lendo…")
    put("Battery voltage (at adapter)", "Tensão da bateria (no adaptador)")
    put("Readings per second", "Leituras por segundo")
    put("Other data (raw bytes)", "Outros dados (bytes brutos)")

    // --- Sensor names (Pid.label)
    put("RPM", "RPM")
    put("Throttle", "Acelerador")
    put("Engine load", "Carga do motor")
    put("Coolant", "Temp. do motor")
    put("Intake air", "Ar da admissão")
    put("Manifold pressure", "Pressão do coletor")
    put("Air flow", "Fluxo de ar")
    put("Timing advance", "Avanço da ignição")
    put("Fuel level", "Nível do tanque")
    put("Short-term fuel trim (bank 1)", "Ajuste de combustível, curto prazo (banco 1)")
    put("Long-term fuel trim (bank 1)", "Ajuste de combustível, longo prazo (banco 1)")
    put("Short-term fuel trim (bank 2)", "Ajuste de combustível, curto prazo (banco 2)")
    put("Long-term fuel trim (bank 2)", "Ajuste de combustível, longo prazo (banco 2)")
    put("Fuel pressure", "Pressão do combustível")
    put("Fuel rail pressure (vs. manifold)", "Pressão na flauta (em relação ao coletor)")
    put("Fuel rail pressure (gauge)", "Pressão na flauta (manométrica)")
    put("Fuel rail pressure (absolute)", "Pressão na flauta (absoluta)")
    put("Ethanol fuel", "Etanol no combustível")
    put("Fuel injection timing", "Ponto da injeção")
    put("Engine fuel rate", "Vazão de combustível")
    put("Commanded air-fuel ratio", "Mistura ar-combustível desejada")
    for (n in 1..8) put("O2 sensor $n voltage", "Tensão da sonda lambda $n")
    put("Barometric pressure", "Pressão atmosférica")
    put("Ambient air temperature", "Temperatura externa")
    put("Absolute load", "Carga absoluta")
    put("Relative throttle position", "Posição relativa da borboleta")
    put("Absolute throttle position B", "Posição absoluta da borboleta B")
    put("Absolute throttle position C", "Posição absoluta da borboleta C")
    put("Accelerator pedal position D", "Posição do pedal do acelerador D")
    put("Accelerator pedal position E", "Posição do pedal do acelerador E")
    put("Accelerator pedal position F", "Posição do pedal do acelerador F")
    put("Commanded throttle actuator", "Abertura da borboleta desejada")
    put("Relative accelerator pedal", "Pedal do acelerador (relativo)")
    put("Commanded EGR", "EGR desejada")
    put("EGR error", "Erro da EGR")
    put("Commanded evaporative purge", "Purga do cânister desejada")
    for (bank in 1..2) for (sensor in 1..2) {
        put("Catalyst temperature (bank $bank, sensor $sensor)", "Temperatura do catalisador (banco $bank, sensor $sensor)")
    }
    put("Engine oil temperature", "Temperatura do óleo do motor")
    put("Control module voltage", "Tensão do módulo da injeção")
    put("Hybrid battery remaining", "Carga da bateria híbrida")
    put("Driver's demand torque", "Torque pedido pelo motorista")
    put("Actual engine torque", "Torque real do motor")
    put("Engine reference torque", "Torque de referência do motor")
    put("Run time since engine start", "Tempo desde a partida")
    put("Distance with check-engine light on", "Distância com a luz da injeção acesa")
    put("Warm-ups since codes cleared", "Aquecimentos desde que os códigos foram apagados")
    put("Distance since codes cleared", "Distância desde que os códigos foram apagados")
    put("Time run with check-engine light on", "Tempo rodado com a luz da injeção acesa")
    put("Time since codes cleared", "Tempo desde que os códigos foram apagados")
    put("Monitor status since codes cleared", "Autotestes desde que os códigos foram apagados")
    put("Freeze frame trouble code", "Código que gerou os dados da falha")
    put("Fuel system status", "Estado do sistema de combustível")
    put("Commanded secondary air status", "Estado do ar secundário")
    put("O2 sensors present", "Sondas lambda presentes")
    put("OBD standard", "Padrão OBD")
    put("O2 sensors present (4 banks)", "Sondas lambda presentes (4 bancos)")
    put("Auxiliary input status", "Estado da entrada auxiliar")
    put("Monitor status this drive cycle", "Autotestes neste ciclo de uso")
    put("Maximum values (ratio, voltage, current, MAP)", "Valores máximos (mistura, tensão, corrente, MAP)")
    put("Maximum air flow rate", "Fluxo de ar máximo")
    put("Fuel type", "Tipo de combustível")
    put("Emission requirements", "Norma de emissões")

    // --- Trips
    put("Back to trips", "Voltar para as viagens")
    put("All trips", "Todas as viagens")
    put("%d trips, newest first", "%d viagens, da mais nova para a mais antiga")
    put(
        "Trips are recorded automatically while you're connected. Each one keeps a " +
            "once-a-second data log you can export as a CSV file.",
        "As viagens são gravadas sozinhas enquanto você está conectado. Cada uma guarda " +
            "os dados segundo a segundo, e você pode exportar em um arquivo CSV.",
    )
    put("Recording a trip · %s so far", "Gravando uma viagem · %s até agora")
    put("No trips yet. Connect to your car and drive, and trips will show up here.", "Nenhuma viagem ainda. Conecte ao carro e dirija, e elas aparecem aqui.")
    put("Recent trips · last %d", "Viagens recentes · últimas %d")
    put("Recent trips", "Viagens recentes")
    put("See all", "Ver todas")
    put("Show all %d trips", "Ver todas as %d viagens")
    put("Delete this trip?", "Apagar esta viagem?")
    put("The trip summary and its data log will be removed.", "O resumo da viagem e os dados gravados serão apagados.")
    put("Delete", "Apagar")
    put("Score %d", "Nota %d")
    put("Recording", "Gravando")
    put("Distance", "Distância")
    put("Avg speed", "Vel. média")
    put("Max speed", "Vel. máxima")
    put("Fuel used*", "Gasto*")
    put("Economy*", "Consumo*")
    put("Cost*", "Custo*")
    put("Fuel cost*", "Custo*")
    put("Max RPM", "RPM máximo")
    put("Avg RPM", "RPM médio")
    put("*estimated, assuming %s", "*estimado com %s")
    put("Details", "Detalhes")
    put("Export CSV", "Exportar CSV")
    put("This trip's data log is missing or empty, so there's nothing to graph.", "Os dados desta viagem não existem ou estão vazios, então não há gráficos.")
    put("now", "agora")
    put("Moving", "Andando")
    put("Idle", "Parado")
    put("Max coolant", "Temp. máx.")
    put(", at the fuel price set when it was recorded", ", pelo preço do combustível na época")
    put(", at your current fuel price", ", pelo preço atual do combustível")
    put(". Set a fuel price in Profile to see the cost", ". Coloque o preço do combustível no Perfil para ver o custo")
    put("Stopped", "Parado")
    put("Under %d", "Até %d")
    put("TIME BY SPEED", "TEMPO POR VELOCIDADE")
    put("Graphs", "Gráficos")
    put("at %s", "em %s")
    put("Clear marker", "Limpar marcador")
    put("Drag a graph to inspect", "Arraste um gráfico para ver os valores")
    put("avg %s · max %s %s", "méd. %s · máx. %s %s")
    put("Engine RPM", "RPM do motor")
    put("Fuel rate*", "Vazão de combustível*")
    put("Coolant temp", "Temp. do motor")
    put("Intake air temp", "Temp. do ar da admissão")
    put("ROUTE", "TRAJETO")
    put("Start", "Início")
    put("End", "Fim")
    put(
        "Coloured by speed, as in Time by speed below. Map © OpenStreetMap contributors",
        "Colorido por velocidade, como em Tempo por velocidade, abaixo. Mapa © colaboradores do OpenStreetMap",
    )
    put(
        "No route was recorded for this trip. Allow location access for OBD Dash and new trips will be drawn on a map.",
        "O trajeto desta viagem não foi gravado. Permita a localização para o OBD Dash, e as próximas viagens aparecem no mapa.",
    )
    put("DRIVING SCORE", "NOTA DE DIREÇÃO")
    put("Hard braking", "Freadas bruscas")
    put("Hard acceleration", "Acelerações bruscas")
    put("High revs", "Giro alto")
    put("Above %,.0f rpm", "Acima de %,.0f rpm")
    put("Idling", "Marcha lenta")
    put("Smooth", "Ótima")
    put("Good", "Boa")
    put("Fair", "Regular")
    put("Rough", "Ruim")
    put(
        "Starts at 100. Hard braking and acceleration cost the most (marked on the speed graph); " +
            "time at high revs and idling over 20% of the trip cost a little.",
        "Começa em 100. Freadas e acelerações bruscas são o que mais tira pontos (ficam marcadas no gráfico de velocidade). " +
            "Giro alto e marcha lenta por mais de 20% da viagem tiram um pouco.",
    )

    // --- Trip history. The entries with letters like "MMMM yyyy" are date patterns.
    put("Week", "Semana")
    put("Month", "Mês")
    put("Year", "Ano")
    put("All", "Tudo")
    put("MMMM yyyy", "MMMM 'de' yyyy")
    put("OVERVIEW", "RESUMO")
    put("%d trip", "%d viagem")
    put("%d trips", "%d viagens")
    put("%s driving", "%s dirigindo")
    put("Distance per day · tap a bar for details", "Distância por dia · toque em uma barra para ver")
    put("Distance per month · tap a bar for details", "Distância por mês · toque em uma barra para ver")
    put("Distance per year · tap a bar for details", "Distância por ano · toque em uma barra para ver")
    put("Tap the bar again to clear", "Toque de novo na barra para voltar")
    put("Avg score", "Nota média")
    put("Longest", "Mais longa")
    put("*estimated", "*estimado")
    put("set a fuel price in Profile to see costs", "coloque o preço do combustível no Perfil para ver os custos")
    put("demo trips aren't counted", "viagens demo não contam")
    put("max %s", "máx. %s")
    put("Previous", "Anterior")
    put("Next", "Próximo")
    put("This week", "Esta semana")
    put("Last week", "Semana passada")
    put("All time", "Desde o início")

    // --- Profile
    put("Back", "Voltar")
    put("Profile", "Perfil")
    put("Driver", "Motorista")
    put("Your name", "Seu nome")
    put("Car", "Carro")
    put("Nickname", "Apelido")
    put("e.g. Daily, The Beast", "ex.: Guerreiro, Possante")
    put("Make", "Marca")
    put("Model", "Modelo")
    put("Plate", "Placa")
    put("Fuel", "Combustível")
    put("Petrol", "Gasolina")
    put("Diesel", "Diesel")
    put("Hybrid", "Híbrido")
    put("LPG", "GLP")
    put("Flex", "Flex")
    put("Ethanol in tank (%)", "Etanol no tanque (%)")
    put("Correction", "Correção")
    put(
        "Used for fuel-used and economy estimates on trips. Cars without an air flow sensor also need the engine size below.",
        "Usado para calcular o gasto e o consumo das viagens. Carros sem sensor de fluxo de ar também precisam da cilindrada, mais abaixo.",
    )
    put(
        " Flex assumes Brazilian fuels: 0% is pump petrol, 100% is pump ethanol.",
        " No Flex, 0% é só gasolina do posto e 100% é só etanol do posto.",
    )
    put("Your car reports %.0f%% ethanol in total, so that is used instead.", "Seu carro informa %.0f%% de etanol no total, então esse valor é usado no lugar.")
    put("Full tank", "Tanque cheio")
    put(
        "Fill to the top each time. The app compares the pump with its own estimate and corrects it.",
        "Encha sempre até o automático da bomba. O app compara os litros com a estimativa dele e corrige.",
    )
    put("Petrol (%s)", "Gasolina (%s)")
    put("Fuel (%s)", "Combustível (%s)")
    put("Ethanol (%s)", "Etanol (%s)")
    put("Miles since the last full tank", "Milhas desde o último tanque cheio")
    put("Km since the last full tank", "Km desde o último tanque cheio")
    put("Save full tank", "Salvar tanque cheio")
    put("Enter the litres you put in.", "Informe quantos litros você colocou.")
    put("Saved.", "Salvo.")
    put(" The tank now has %s%% ethanol.", " O tanque está com %s%% de etanol.")
    put(" The next full tank will correct the estimate.", " O próximo tanque cheio vai corrigir a estimativa.")
    put(" Without the distance, the correction stays the same.", " Sem a distância, a correção continua a mesma.")
    put(" Too little driving was recorded to correct the estimate.", " Poucos km foram gravados para corrigir a estimativa.")
    put(
        " The litres and distance don't fit the recorded trips, so the correction stays the same.",
        " Os litros e a distância não batem com as viagens gravadas, então a correção continua a mesma.",
    )
    put(" Correction is now %s.", " A correção agora é %s.")
    put("Fuel price", "Preço do combustível")
    put("Price per gallon (%s)", "Preço por galão (%s)")
    put("Price per litre (%s)", "Preço por litro (%s)")
    put("Currency", "Moeda")
    put(
        "Used to work out what each trip cost. Each trip keeps the price set when it was recorded; " +
            "trips from before a price was set use the current one.",
        "Usado para calcular o custo de cada viagem. Cada viagem guarda o preço de quando foi gravada; " +
            "as que foram gravadas sem preço usam o atual.",
    )
    put("Engine & tank", "Motor e tanque")
    put("Engine (L)", "Cilindrada (L)")
    put("Tank (L)", "Tanque (L)")
    put("Redline (rpm)", "Corte de giro (rpm)")
    put("%.0f (default)", "%.0f (padrão)")
    put(
        "Engine size is used to estimate fuel on cars without an air flow sensor. Tank size adds litres " +
            "remaining to the fuel tile and works out the mix after a fill-up. Redline sets where the " +
            "tachometer's red zone starts.",
        "A cilindrada é usada para estimar o consumo em carros sem sensor de fluxo de ar. O tamanho do tanque mostra os litros " +
            "restantes no cartão do combustível e serve para calcular a mistura depois de abastecer. O corte de giro define onde começa " +
            "o vermelho do conta-giros.",
    )
    put("Language", "Idioma")
    put("System follows your phone's language.", "Sistema segue o idioma do celular.")
    put("Units", "Unidades")
    put("Metric · km/h °C", "Métrico · km/h °C")
    put("Imperial · mph °F", "Imperial · mph °F")
    put("App theme", "Tema do app")
    put("System", "Sistema")
    put("Light", "Claro")
    put("Dark", "Escuro")
    put(
        "Colours for the phone app. System follows your phone's dark mode setting. The car screen has its own theme below.",
        "Cores do app no celular. Sistema segue o modo escuro do celular. A tela do carro tem o próprio tema, logo abaixo.",
    )
    put("Android Auto theme", "Tema do Android Auto")
    put("Day", "Dia")
    put("Night", "Noite")
    put(
        "Auto switches the car dashboard to day or night colours when your headlights come on, " +
            "following the car's own day/night setting. You can also change it from the car screen.",
        "Auto troca as cores da tela do carro entre dia e noite quando os faróis acendem, " +
            "seguindo o ajuste do próprio carro. Também dá para trocar pela tela do carro.",
    )
    put("Android Auto tiles", "Cartões do Android Auto")
    put("Reset", "Restaurar")
    put(
        "Pick up to %d tiles for the car screen, shown beside the RPM and speed gauges in this order. " +
            "Tap a tile to add or remove it; use the arrow to move it up. Smaller car screens show only the first few. " +
            "With no tiles, the gauges fill the screen.",
        "Escolha até %d cartões para a tela do carro. Eles aparecem ao lado do RPM e da velocidade, nesta ordem. " +
            "Toque para adicionar ou tirar, e use a seta para subir. Telas menores mostram só os primeiros. " +
            "Sem nenhum cartão, os mostradores ocupam a tela toda.",
    )
    put("Done", "Pronto")
    put("Changes are saved automatically.", "As mudanças são salvas sozinhas.")
    put("Not reported by this car", "Este carro não informa")
    put("Enter the engine size above to estimate this", "Preencha a cilindrada acima para calcular")
    put("This car doesn't report enough to estimate this", "Este carro não informa o suficiente para calcular")
    put("Move up", "Mover para cima")
    put("Trip fuel average", "Consumo médio da viagem")
    put("Instant fuel economy", "Consumo instantâneo")
    put("Add your car below", "Adicione seu carro abaixo")
    put("VIN", "CHASSI")
    put("Read from car", "Ler do carro")
    put("Car reports", "O carro informa")
    put("Use", "Usar")
    put("Tap “Read from car” or type it in.", "Toque em “Ler do carro” ou digite.")
    put("Connect to the car to read it automatically, or type it in.", "Conecte ao carro para ler automaticamente ou digite.")
    put("%d more characters", "Faltam %d caracteres")
    put("That doesn't look like a valid VIN.", "Isso não parece um chassi válido.")
    put("Fill make & year from VIN", "Preencher marca e ano pelo chassi")
    put("North America", "América do Norte")
    put("Japan", "Japão")
    put("South Korea", "Coreia do Sul")
    put("China", "China")
    put("India / South-East Asia", "Índia / Sudeste Asiático")
    put("United Kingdom", "Reino Unido")
    put("Switzerland / Czechia", "Suíça / Tchéquia")
    put("France / Spain", "França / Espanha")
    put("Germany", "Alemanha")
    put("Sweden / Finland", "Suécia / Finlândia")
    put("Italy", "Itália")

    // --- Notification
    put("your car", "seu carro")
    put("Connected to %s", "Conectado a %s")
    put("Recording trip · %s", "Gravando viagem · %s")
    put("Tap to open the dashboard", "Toque para abrir o painel")
    put("Car connection", "Conexão com o carro")
    put("Shown while OBD Dash is connected to your car and recording a trip", "Aparece enquanto o OBD Dash está conectado ao carro e gravando uma viagem")

    // --- Android Auto
    put("Open OBD Dash on your phone once to allow Bluetooth access.", "Abra o OBD Dash no celular uma vez para permitir o Bluetooth.")
    put("Couldn't connect to the adapter.", "Não foi possível conectar ao adaptador.")
    put(
        "Open OBD Dash on your phone and connect to your adapter once. After that it connects automatically here. Or tap Demo.",
        "Abra o OBD Dash no celular e conecte ao adaptador uma vez. Depois disso, ele conecta sozinho aqui. Ou toque em Demo.",
    )
    put("Not connected. Tap Connect, or Demo to try it out.", "Não conectado. Toque em Conectar, ou em Demo para testar.")
    put("Codes (%d)", "Códigos (%d)")
    put("Open OBD Dash on your phone to allow Bluetooth", "Abra o OBD Dash no celular para permitir o Bluetooth")
    put("Connect to your adapter once from the phone app first", "Conecte ao adaptador uma vez pelo celular primeiro")
    put("Not connected to the car", "Não conectado ao carro")
    put("Check engine light: %s", "Luz da injeção: %s")
    put("%d stored · %d pending", "%d guardados · %d pendentes")
    put("Emissions readiness: %d of %d complete", "Autotestes: %d de %d concluídos")
    put("All monitors complete", "Todos os testes concluídos")
    put("Not ready: %s", "Não concluídos: %s")
    put("No stored or pending faults", "Nenhum código guardado nem pendente")
    put("%s · stored", "%s · guardado")
    put("%s · pending", "%s · pendente")

    troubleCodes()
}

private fun MutableMap<String, String>.troubleCodes() {
    put("Unknown code", "Código desconhecido")
    put("Fuel and air metering", "Medição de ar e combustível")
    put("Ignition system or misfire", "Sistema ou falha de ignição")
    put("Auxiliary emission controls", "Controles auxiliares de emissões")
    put("Vehicle speed, idle control or auxiliary inputs", "Velocidade do veículo, marcha lenta ou entradas auxiliares")
    put("Computer or output circuit", "Módulo eletrônico ou circuito de saída")
    put("Transmission", "Câmbio")
    put("Hybrid propulsion", "Propulsão híbrida")
    put("Powertrain", "Motor e câmbio")
    put("Manufacturer-specific powertrain code", "Código de motor e câmbio próprio da montadora")
    put("Chassis (ABS, steering, suspension)", "Chassi (ABS, direção, suspensão)")
    put("Body (airbags, climate, lighting, etc.)", "Carroceria (airbags, climatização, iluminação etc.)")
    put("Network / module communication", "Rede / comunicação entre módulos")

    put("Intake camshaft position actuator circuit (bank 1)", "Circuito do variador do comando de admissão (banco 1)")
    put("Intake camshaft timing over-advanced (bank 1)", "Comando de admissão adiantado demais (banco 1)")
    put("Crankshaft / camshaft position correlation (bank 1)", "Virabrequim e comando fora de sincronismo (banco 1)")
    put("O2 sensor heater control circuit (bank 1, sensor 1)", "Circuito de controle do aquecedor da sonda lambda (banco 1, sensor 1)")

    // Sensor circuits come in the same four forms.
    fun circuit(english: String, portuguese: String) {
        put("$english circuit", "Circuito do $portuguese")
        put("$english range/performance", "Leitura fora da faixa do $portuguese")
        put("$english circuit low", "Sinal baixo no circuito do $portuguese")
        put("$english circuit high", "Sinal alto no circuito do $portuguese")
    }
    circuit("Mass air flow sensor", "sensor de fluxo de ar (MAF)")
    circuit("Manifold pressure sensor", "sensor de pressão do coletor (MAP)")
    circuit("Intake air temperature sensor", "sensor de temperatura do ar da admissão")
    circuit("Engine coolant temperature sensor", "sensor de temperatura do motor")
    circuit("Throttle position sensor", "sensor de posição da borboleta (TPS)")

    put("Insufficient coolant temperature for closed-loop fuel control", "Motor frio demais para o controle da mistura em malha fechada")
    put("Thermostat: coolant below regulating temperature", "Válvula termostática: motor abaixo da temperatura de trabalho")
    for (sensor in 1..2) {
        put("O2 sensor circuit (bank 1, sensor $sensor)", "Circuito da sonda lambda (banco 1, sensor $sensor)")
        put("O2 sensor circuit low voltage (bank 1, sensor $sensor)", "Tensão baixa na sonda lambda (banco 1, sensor $sensor)")
        put("O2 sensor circuit high voltage (bank 1, sensor $sensor)", "Tensão alta na sonda lambda (banco 1, sensor $sensor)")
        put("O2 sensor heater circuit (bank 1, sensor $sensor)", "Circuito do aquecedor da sonda lambda (banco 1, sensor $sensor)")
    }
    put("O2 sensor slow response (bank 1, sensor 1)", "Sonda lambda com resposta lenta (banco 1, sensor 1)")
    put("O2 sensor no activity (bank 1, sensor 1)", "Sonda lambda sem atividade (banco 1, sensor 1)")
    put("O2 sensor heater circuit (bank 2, sensor 1)", "Circuito do aquecedor da sonda lambda (banco 2, sensor 1)")
    for (bank in 1..2) {
        put("System too lean (bank $bank)", "Mistura pobre demais (banco $bank)")
        put("System too rich (bank $bank)", "Mistura rica demais (banco $bank)")
        put("Catalyst efficiency below threshold (bank $bank)", "Eficiência do catalisador abaixo do limite (banco $bank)")
    }
    put("Injector circuit", "Circuito dos bicos injetores")
    for (c in 1..8) {
        put("Injector circuit, cylinder $c", "Circuito do bico injetor, cilindro $c")
        put("Cylinder $c misfire detected", "Falha de ignição no cilindro $c")
    }
    put("Engine overheat condition", "Motor superaquecido")
    put("Fuel pump primary circuit", "Circuito primário da bomba de combustível")
    put("Turbo/supercharger overboost", "Pressão alta demais no turbo/compressor")
    put("Turbo/supercharger underboost", "Pressão baixa demais no turbo/compressor")
    put("Random/multiple cylinder misfire detected", "Falha de ignição em vários cilindros ou aleatória")
    put("Knock sensor 1 circuit (bank 1)", "Circuito do sensor de detonação 1 (banco 1)")
    put("Knock sensor 1 circuit low (bank 1)", "Sinal baixo no sensor de detonação 1 (banco 1)")
    put("Crankshaft position sensor A circuit", "Circuito do sensor de rotação A (virabrequim)")
    put("Camshaft position sensor A circuit (bank 1)", "Circuito do sensor de fase A (comando de válvulas, banco 1)")
    for (coil in 'A'..'H') put("Ignition coil $coil primary/secondary circuit", "Circuito primário/secundário da bobina de ignição $coil")
    put("EGR flow malfunction", "Defeito no fluxo da EGR")
    put("EGR flow insufficient", "Fluxo insuficiente da EGR")
    put("EGR flow excessive", "Fluxo excessivo da EGR")
    put("Secondary air injection: incorrect flow", "Injeção de ar secundário: fluxo incorreto")
    put("Evaporative emission system malfunction", "Defeito no sistema de vapores de combustível (EVAP)")
    put("EVAP system: incorrect purge flow", "EVAP: fluxo de purga incorreto")
    put("EVAP system: small leak detected", "EVAP: vazamento pequeno")
    put("EVAP purge control valve circuit", "Circuito da válvula de purga do cânister (EVAP)")
    put("EVAP vent control circuit", "Circuito de controle da ventilação do EVAP")
    put("EVAP vent valve/solenoid circuit", "Circuito da válvula/solenoide de ventilação do EVAP")
    put("EVAP system: large leak detected (check fuel cap)", "EVAP: vazamento grande (confira a tampa do tanque)")
    put("EVAP system: very small leak detected", "EVAP: vazamento muito pequeno")
    put("Vehicle speed sensor A", "Sensor de velocidade do veículo A")
    put("Idle air control system", "Sistema de controle da marcha lenta")
    put("Idle RPM lower than expected", "Marcha lenta mais baixa que o esperado")
    put("Idle RPM higher than expected", "Marcha lenta mais alta que o esperado")
    put("System voltage low", "Tensão do sistema baixa")
    put("System voltage high", "Tensão do sistema alta")
    put("Serial communication link", "Comunicação serial")
    put("Control module memory checksum error", "Erro de verificação da memória do módulo")
    put("Control module processor fault", "Defeito no processador do módulo")
    put("Transmission control system (check transmission module codes)", "Sistema de controle do câmbio (veja os códigos do módulo do câmbio)")
    put("Transmission range sensor circuit", "Circuito do sensor de posição da alavanca do câmbio")
    put("Transmission input/turbine speed sensor circuit", "Circuito do sensor de rotação de entrada do câmbio (turbina)")
    put("Transmission output speed sensor circuit", "Circuito do sensor de rotação de saída do câmbio")
    put("Incorrect gear ratio", "Relação de marcha incorreta")
    put("Torque converter clutch circuit", "Circuito da embreagem do conversor de torque (lock-up)")
    put("Shift solenoid A", "Solenoide de troca de marcha A")
    put("Lost communication with engine control module", "Sem comunicação com o módulo do motor")
    put("Lost communication with transmission control module", "Sem comunicação com o módulo do câmbio")
    put("Lost communication with ABS module", "Sem comunicação com o módulo do ABS")
    put("Lost communication with body control module", "Sem comunicação com o módulo da carroceria")
}
