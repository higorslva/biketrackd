> [!IMPORTANT]
> Apoie um ecossistema Android aberto: [keepandroidopen.org](https://keepandroidopen.org/) ·
> [Change.org — Stop Google from limiting APK file usage](https://www.change.org/p/stop-google-from-limiting-apk-file-usage)

# BikeTrackd

[English](README.md) | **Português (Brasil)**

[![Made in Brazil](https://selo.feitonobrasil.dev.br/en/custom/1x.svg?feito=%23232324&b=%23009440&r=%23ffcb00&a=%23302681&s=%23ffcb00&i=%23009440&l=%23302681)](https://feitonobrasil.dev.br)

Um ciclocomputador com velocímetro e rastreador GPS para Android. Feito com Jetpack Compose + Material 3, mapas MapLibre GL e banco de dados Room.

[<img alt="Get it on GitHub" src="https://raw.githubusercontent.com/Kunzisoft/Github-badge/main/get-it-on-github.png" width="240">](https://github.com/higorslva/biketrackd/releases/latest/download/app-fdroid-release.apk) [<img alt="Get it on F-Droid" src="https://f-droid.org/badge/get-it-on.png" width="240">](https://f-droid.org/pt_BR/packages/com.biketrackd.app/)

## Recursos

- **Velocímetro** — velocidade em tempo real com mostrador animado e indicador colorido (verde → laranja → vermelho)
- **Painel** — dois layouts (Padrão e Instrumentos) com velocidade, bateria, inclinação, altitude, tempo, distância e relógio
- **Mapa GPS** — mapa MapLibre GL com trilha, modo seguir, rotação (GPS + gestos) e download de mapas offline
- **Navegação** — toque longo em um ponto do mapa para traçar uma rota A→B via GraphHopper, com recálculo automático durante a pedalada
- **Gravação de sessões** — iniciar/parar sessões com distância, velocidade máxima/média, duração, elevação e tempo em movimento; dados persistidos no Room
- **Importação de GPX** — abra um arquivo GPX com o app para ver a prévia, escolher a bike e importar para as estatísticas
- **Detalhe da sessão** — tela cheia com o trajeto no mapa, estatísticas da sessão e exportação GPX
- **Estatísticas** — histórico de sessões, recordes, gráfico mensal e resumo por bike
- **Exportação de GPX** — exporte qualquer sessão gravada pelo menu de compartilhamento
- **Clima** — temperatura atual via API Open-Meteo
- **Mapas offline** — baixe tiles por cidade (busca via Nominatim) ou ao redor da sua posição (zoom 10–15, raio de 40 km) via MapLibre OfflineManager
- **Bikes e manutenção** — acompanhe bikes e peças com percentual de desgaste e avisos de manutenção
- **Lançador de apps** — grade com os apps do aparelho, com tamanho de ícone configurável
- **Bateria** — indicador de nível de bateria nativo
- **Unidades** — alternância métrico/imperial com conversão ao vivo (km/h ↔ mph, m ↔ ft, °C ↔ °F)
- **Orientação** — automática, retrato ou paisagem com layouts otimizados
- **Tema** — sistema, claro ou escuro (Material 3, acento verde)
- **Tamanho da fonte** — escala do texto da interface (0,7×–1,5×)
- **Idioma** — sistema, Português ou English
- **Barra lateral** — sempre visível ou oculta (aberta pelo botão de menu)
- **Proteção contra burn-in** — opções de escurecimento para uso como painel na bike
- **Backup e restauração** — exporte/importe todos os dados em um arquivo JSON
- **Controles do aparelho** — brilho, volume de mídia, localização, não perturbe (também automático ao iniciar sessão), isenção de otimização de bateria, apagar tela, reiniciar, quiosque reforçado e atalhos para Wi‑Fi, dados móveis, Bluetooth e modo avião
- **Modo headunit** — app de início (launcher), modo quiosque e abertura direta no painel

## Tecnologias

| Camada | Biblioteca |
|--------|------------|
| UI | Jetpack Compose + Material 3 |
| Mapa | MapLibre GL (tiles vetoriais do OpenFreeMap) |
| Persistência | Room (SQLite) |
| Clima | API Open-Meteo |
| Roteamento | API GraphHopper (navegação A→B) |
| Geocodificação | OpenStreetMap Nominatim |
| Localização | Android LocationManager (GPS_PROVIDER) |
| Ícones | Material Icons Extended |

## Telas

- **INÍCIO** — seleção da bicicleta da pedalada e acesso às configurações do app
- **GPS** — mapa interativo com trilha, botão seguir/centralizar, rotação, download offline e navegação A→B
- **PAINEL** — velocímetro com status de GPS, clima, bateria e relógio; avisos (BAT, ENG, GPS, TMP, MR) e dados da sessão; layouts Padrão e Instrumentos
- **APPS** — lançador de apps do aparelho com grade ajustável
- **BIKES** — gerencie bikes e peças com acompanhamento de desgaste
- **MANUT.** — lista de peças com alertas de desgaste e sugestões de manutenção
- **ESTAT** — histórico de sessões com detalhe no mapa, exportação GPX, recordes e gráfico mensal
- **OPÇÕES** — menu de ícones com subtelas: pedalada (sessão, velocidade máxima, limite de ciclovia), aparência (tema, unidades, orientação, painel, fonte, burn-in), aparelho (idioma, lançador de apps, barra lateral, headunit/quiosque), controles do aparelho (brilho, volume, localização, não perturbe, bateria, atalhos de conectividade, quiosque reforçado) e mapas e dados (GraphHopper, mapas offline, backup/restauração)
- **SOBRE** — informações do app, licença e créditos

## Prints

| Início | Painel |
|---|---|
| ![Início](docs/images/inicio-paisagem.png) | ![Painel](docs/images/painel-paisagem.png) |
| **Apps** | **Bikes** |
| ![Apps](docs/images/apps-paisagem.png) | ![Bikes](docs/images/bikes-paisagem.png) |
| **Manutenção** | **Estatísticas** |
| ![Manutenção](docs/images/manutencao-paisagem.png) | ![Estatísticas](docs/images/estatisticas-paisagem.png) |
| **Configurações** | **Sobre** |
| ![Configurações](docs/images/configuracoes-paisagem.png) | ![Sobre](docs/images/sobre-paisagem.png) |

## Avisos do painel

| Indicador | Cor | Significado |
|-----------|-----|-------------|
| **BAT** | Verde / Laranja / Vermelho | Bateria >40% / 16–40% / ≤15% (piscando + ícone de aviso) |
| **ENG** | Verde / Laranja | Sessão ativa / Em movimento sem sessão ativa |
| **GPS** | Verde / Amarelo / Vermelho | Posição obtida / Parado (<3 km/h) / Sem sinal (piscando) |
| **TMP** | Verde / Laranja / Vermelho | Normal / Quente / Morno, quente ou crítico (piscando + ícone de aviso) |
| **MR** | Vermelho piscando | Manutenção necessária — alguma peça atingiu ≥90% de desgaste |
| **⚠ CICLOVIA** | Banner vermelho | Velocidade acima do limite de ciclovia configurado |

## Arquitetura

```
com.biketrackd.app
├── data/           Entidades Room, DAOs, banco, import/export GPX, mapas offline, GraphHopper, preferências, backup
├── headunit/       HeadunitManager (device owner, modo quiosque, app de início)
├── location/       LocationService, LocationRepository (estado + trilha), gerenciador térmico
├── ui/
│   ├── components/ Sidebar, StatusBar, MiniSpeedometer, gráficos, diálogos, painéis
│   ├── screens/    Início, Gps, Painel/Velocímetro, Apps, Bikes, Manutenção, Estatísticas, Configurações, Sobre
│   └── theme/      Color, Type, Theme (Material 3, verde #4CAF50)
└── weather/        Cliente Open-Meteo, dados de clima
```

As camadas de dados, localização e clima são totalmente desacopladas da UI — a mesma arquitetura pode ser reutilizada com outra interface.

## Build

```
./gradlew assembleDebug
```

Requer Android SDK 34, Kotlin 1.9.22, Compose BOM 2024.06.00.

## Modo headunit

O BikeTrackd pode funcionar como painel dedicado (headunit):

- **App de início** — o app é um launcher Android válido, então o aparelho pode
  iniciar direto nele (Configurações do Android → Apps padrão → App de início → BikeTrackd)
- **Modo quiosque** — mantém o app em primeiro plano (Opções → Headunit →
  "Modo quiosque"). Sem device owner, usa o pin de tela do Android; para um
  quiosque completo (sem gesto de saída) o app precisa ser o device owner:

  ```
  adb shell dpm set-device-owner com.biketrackd.app/.headunit.HeadunitAdminReceiver
  ```

  Esse comando exige um aparelho sem contas (execute antes de concluir o
  assistente de configuração em um aparelho novo) — use um aparelho dedicado
  para o modo quiosque completo. Remover o device owner depois exige reset de
  fábrica, já que `dpm remove-active-admin` só funciona para apps test-only.

- **Abertura automática** — a última bike selecionada é lembrada e o app abre
  direto no painel, em vez da tela de seleção de bicicleta
- **Lançador de apps** — a tela APPS abre outros apps do aparelho, saindo
  temporariamente do lock task e retomando o quiosque ao voltar

## Atribuição

Este app usa dados do OpenStreetMap, licenciados sob a
[Open Database License (ODbL)](https://www.openstreetmap.org/copyright).

- **Dados do mapa** — © OpenStreetMap contributors
- **Tiles e estilo do mapa** — [OpenFreeMap](https://openfreemap.org/)
- **Roteamento** — [GraphHopper](https://graphhopper.com/)
- **Busca de cidades** — [Nominatim](https://nominatim.org/), um serviço da
  OpenStreetMap Foundation

O crédito do OpenStreetMap é exibido em todos os mapas e pode ser tocado para
abrir as informações de licença.

## Licença

O código-fonte do BikeTrackd é licenciado sob a licença MIT.
