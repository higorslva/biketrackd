const i18n = {
  "pt-BR": {
    meta: {
      title: "BikeTrackd — velocímetro e GPS para bike, código aberto",
      description: "Velocímetro, GPS com mapas offline, gravação de pedaladas e controle de manutenção para Android. Código aberto (MIT), sem anúncios."
    },
    nav: {
      features: "Recursos",
      speedometer: "Painel",
      screens: "Telas",
      opensource: "Código aberto",
      download: "Baixar"
    },
    hero: {
      badge: "Código aberto",
      subtitle: "Velocímetro, mapa offline e gravação de pedaladas<br>em um app só, sem conta e sem anúncios.",
      ctaDownload: "Baixar APK",
      ctaGithub: "GitHub",
      ctaFDroid: "Baixar na F-Droid"
    },
    features: {
      label: "Recursos",
      title: "O que o app faz",
      dashboard: {
        title: "Painel",
        desc: "Velocidade em tempo real com dois layouts: Padrão ou Instrumentos. Mostra bateria, inclinação, altitude, distância, tempo, relógio e clima."
      },
      gps: {
        title: "Mapa e rotas",
        desc: "Mapa MapLibre com trilha em tempo real, modo seguir e rota até um destino via GraphHopper. Dá para baixar uma região de 40 km e usar sem internet."
      },
      sessions: {
        title: "Pedaladas e GPX",
        desc: "Grava distância, velocidade média e máxima, duração, elevação e tempo em movimento. Importa e exporta GPX e abre cada pedalada em tela cheia com o trajeto no mapa."
      },
      stats: {
        title: "Estatísticas",
        desc: "Histórico de pedaladas, recordes pessoais, gráfico mensal e resumo por bicicleta."
      },
      bikes: {
        title: "Bikes e manutenção",
        desc: "Cadastre suas bicicletas e peças (pneu, corrente, pastilha…) e acompanhe o desgaste pelos km rodados, com aviso no painel quando passar de 90%."
      },
      headunit: {
        title: "Headunit e quiosque",
        desc: "Use um celular velho como painel fixo: app de início, modo quiosque travando o aparelho no app, atalhos para outros apps e controles de brilho, volume, localização e Não perturbe."
      }
    },
    panel: {
      label: "Painel",
      title: "Um painel pra ler de relance",
      layouts: {
        title: "Dois layouts",
        desc: "Padrão (velocidade grande, relógio e seis indicadores) ou Instrumentos (velocímetro redondo com bateria e inclinação dos lados)."
      },
      arc: {
        title: "Dígitos grandes",
        desc: "Velocidade em fonte de 7 segmentos e um arco que vai do verde ao vermelho. A escala máxima é ajustável de 20 a 100 km/h."
      },
      alerts: {
        title: "Avisos na própria tela",
        desc: "Cinco indicadores (bateria, sessão, GPS, temperatura e manutenção) que mudam de cor e piscam quando algo precisa de atenção, além do aviso de limite de ciclovia."
      },
      screen: {
        title: "Retrato ou paisagem",
        desc: "O layout se adapta à orientação, com brilho ajustável e modo burn-in para não marcar a tela OLED."
      }
    },
    gps: {
      label: "Mapa",
      title: "Mapa, trilha e rotas A→B",
      maplibre: {
        title: "MapLibre + OpenFreeMap",
        desc: "Mapa vetorial com dados do OpenStreetMap, sem precisar de chave de API."
      },
      offline: {
        title: "Mapas offline",
        desc: "Baixe a região ao redor da sua posição (ou de uma cidade, pela busca) e use sem internet. Raio de 40 km, zoom 10 a 15."
      },
      routing: {
        title: "Rotas A→B",
        desc: "Toque e segure no mapa para marcar o destino. A rota usa GraphHopper (com sua chave gratuita) e é recalculada se você sair do caminho."
      },
      splitscreen: {
        title: "Mapa com o velocímetro",
        desc: "No modo dividido o mapa ocupa 65% da tela e o velocímetro compacto fica no restante, em retrato ou paisagem."
      }
    },
    stats: {
      label: "Estatísticas",
      title: "Acompanhe o que você pedala",
      totalDist: {
        title: "Distância total",
        desc: "Por pedalada e somada por bicicleta"
      },
      records: {
        title: "Recordes pessoais",
        desc: "Maior distância, mais tempo, melhor média e maior velocidade"
      },
      streaks: {
        title: "Sequência",
        desc: "Dias seguidos pedalando"
      },
      charts: {
        title: "Gráficos",
        desc: "Distância por semana e por mês, além da velocidade em cada pedalada"
      },
      export: {
        title: "Exportar",
        desc: "GPX de cada pedalada ou backup completo em JSON"
      },
      maintenance: {
        title: "Manutenção",
        desc: "Os km rodados entram automaticamente no desgaste das peças"
      }
    },
    screens: {
      label: "Telas",
      title: "Algumas telas do app",
      home: "Escolha da bicicleta",
      apps: "Lançador de apps",
      bikes: "Bikes",
      maintenance: "Manutenção",
      settings: "Configurações",
      about: "Sobre"
    },
    opensource: {
      label: "Código aberto",
      title: "Código aberto, licença MIT",
      badgeMIT: "Licença MIT",
      badgeKotlin: "Kotlin + Jetpack Compose",
      badgeMapLibre: "MapLibre GL",
      badgeFDroid: "F-Droid",
      text: "O BikeTrackd é open source (MIT) e não tem anúncios nem coleta de dados. O código fica no GitHub — dá pra ler, apontar problemas e mandar sua contribuição.",
      ctaGithub: "Ver no GitHub",
      ctaReleases: "Última versão",
      ctaFDroid: "Baixar na F-Droid"
    },
    footer: {
      author: "Autor",
      wiki: "Wiki",
      copy: "Licença MIT · feito por Higor Silva"
    }
  },

  "en-US": {
    meta: {
      title: "BikeTrackd — open-source bike speedometer and GPS",
      description: "Speedometer, GPS with offline maps, ride recording, and bike maintenance for Android. Open source (MIT), no ads."
    },
    nav: {
      features: "Features",
      speedometer: "Dashboard",
      screens: "Screens",
      opensource: "Open source",
      download: "Download"
    },
    hero: {
      badge: "Open source",
      subtitle: "Speedometer, offline map, and ride tracking<br>in one app. No account, no ads.",
      ctaDownload: "Download APK",
      ctaGithub: "GitHub",
      ctaFDroid: "Get it on F-Droid"
    },
    features: {
      label: "Features",
      title: "What the app does",
      dashboard: {
        title: "Dashboard",
        desc: "Live speed with two layouts: Standard or Instruments. Shows battery, slope, altitude, distance, time, clock, and weather."
      },
      gps: {
        title: "Map & routing",
        desc: "MapLibre map with a live trail, follow mode, and A→B routing via GraphHopper. You can download a 40 km area and use it offline."
      },
      sessions: {
        title: "Rides & GPX",
        desc: "Records distance, average and max speed, duration, elevation, and moving time. Imports and exports GPX and opens each ride fullscreen with the route on the map."
      },
      stats: {
        title: "Statistics",
        desc: "Ride history, personal records, a monthly chart, and a summary per bike."
      },
      bikes: {
        title: "Bikes & maintenance",
        desc: "Add your bikes and parts (tires, chain, brake pads…) and track wear from the km you ride, with a dashboard warning past 90%."
      },
      headunit: {
        title: "Headunit & kiosk",
        desc: "Turn an old phone into a fixed dashboard: home app, kiosk mode locking the device to the app, shortcuts to other apps, and brightness, volume, location, and Do Not Disturb controls."
      }
    },
    panel: {
      label: "Dashboard",
      title: "A dashboard you can read at a glance",
      layouts: {
        title: "Two layouts",
        desc: "Standard (large speed, clock, and six data fields) or Instruments (round speedometer with battery and slope gauges on the sides)."
      },
      arc: {
        title: "Large digits",
        desc: "Speed in a 7-segment font with an arc that shifts from green to red. Top scale is adjustable from 20 to 100 km/h."
      },
      alerts: {
        title: "Warnings on screen",
        desc: "Five indicators (battery, session, GPS, temperature, and maintenance) that change color and blink when something needs attention, plus the bike lane limit banner."
      },
      screen: {
        title: "Portrait or landscape",
        desc: "The layout adapts to orientation, with adjustable brightness and a burn-in mode for OLED screens."
      }
    },
    gps: {
      label: "Map",
      title: "Map, trail, and A→B routes",
      maplibre: {
        title: "MapLibre + OpenFreeMap",
        desc: "Vector map with OpenStreetMap data, no API key needed."
      },
      offline: {
        title: "Offline maps",
        desc: "Download the area around your position (or a city from search) and use it without internet. 40 km radius, zoom 10–15."
      },
      routing: {
        title: "A→B routes",
        desc: "Long-press the map to set a destination. Routing uses GraphHopper (with your free key) and recalculates if you leave the route."
      },
      splitscreen: {
        title: "Map with the compact speedometer",
        desc: "In split mode the map takes 65% of the screen and the compact speedometer fills the rest, portrait or landscape."
      }
    },
    stats: {
      label: "Statistics",
      title: "Keep track of your rides",
      totalDist: {
        title: "Total distance",
        desc: "Per ride and summed per bike"
      },
      records: {
        title: "Personal records",
        desc: "Longest ride, longest time, best average, top speed"
      },
      streaks: {
        title: "Streak",
        desc: "Consecutive days riding"
      },
      charts: {
        title: "Charts",
        desc: "Distance by week and month, plus speed for each ride"
      },
      export: {
        title: "Export",
        desc: "GPX per ride or a full JSON backup"
      },
      maintenance: {
        title: "Maintenance",
        desc: "Ridden km are added to part wear automatically"
      }
    },
    screens: {
      label: "Screens",
      title: "Some screens from the app",
      home: "Bike selection",
      apps: "Apps launcher",
      bikes: "Bikes",
      maintenance: "Maintenance",
      settings: "Settings",
      about: "About"
    },
    opensource: {
      label: "Open source",
      title: "Open source, MIT license",
      badgeMIT: "MIT License",
      badgeKotlin: "Kotlin + Jetpack Compose",
      badgeMapLibre: "MapLibre GL",
      badgeFDroid: "F-Droid",
      text: "BikeTrackd is open source (MIT) with no ads and no data collection. The code is on GitHub — read it, report issues, or send a pull request.",
      ctaGithub: "View on GitHub",
      ctaReleases: "Latest release",
      ctaFDroid: "Get it on F-Droid"
    },
    footer: {
      author: "Author",
      wiki: "Wiki",
      copy: "MIT license · made by Higor Silva"
    }
  }
};
