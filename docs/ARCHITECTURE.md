# Arquitectura y criterios de aceptación

```mermaid
flowchart TD
    A[MainActivity] --> B[GalagaGameScreen - Compose UI]
    B --> C[GameManager]
    C --> D[GameModels]
    B --> E[GameAudio]
    B --> F[ScoreRepository]
    F --> G[Android DataStore]
```

## Responsabilidades
- **UI:** renderiza la partida con Jetpack Compose Canvas, recibe controles táctiles y muestra menú, HUD, pausa, ajustes y récords.
- **GameManager:** controla movimiento, disparos, colisiones, oleadas, enemigos, mejoras, jefes, puntuación y estados.
- **Modelos:** representan jugador, enemigos, proyectiles, mejoras, jefe, partidas y estados.
- **Audio:** genera efectos arcade y una melodía chiptune original.
- **Persistencia:** guarda mejor puntuación, historial y estadísticas locales con DataStore.

## Funcionalidades incluidas
- Nave del jugador con propulsor animado, cabina y escudo.
- Enemigos con siluetas diferenciadas por clase y barras de vida.
- Jefe angular con núcleo vulnerable pulsante y fases.
- Fondo de estrellas, proyectiles, explosiones y mejoras.
- Oleadas progresivas, controles táctiles, pausa y reinicio.
- Récords, historial, audio configurable y progreso local.

## Comprobación en dispositivo
- [ ] Sincronizar Gradle y ejecutar `:app:assembleDebug`.
- [ ] Verificar movimiento táctil y disparo automático/manual.
- [ ] Comprobar colisiones, vidas y mejoras.
- [ ] Comprobar jefes, fases y ataques.
- [ ] Comprobar pausa, reinicio, victoria y derrota.
- [ ] Confirmar persistencia de récords tras cerrar y abrir la app.

La adaptación visual está implementada en Kotlin mediante Canvas de Jetpack Compose. La compilación debe verificarse en Android Studio o mediante CI en el repositorio destino.
