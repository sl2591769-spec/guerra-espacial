# Guerra Espacial

Juego arcade espacial nativo para Android, desarrollado en **Kotlin** con **Jetpack Compose**.

## Características
- Nave del jugador con movimiento táctil, disparo automático y disparo manual.
- Enemigos con siluetas, resistencias y patrones de movimiento diferenciados.
- Jefes cada cinco niveles, con fases, ataques y punto débil.
- Mejoras: disparo rápido, triple disparo, escudo y vida extra.
- Puntuación, récord local e historial de partidas mediante DataStore.
- Música chiptune original y efectos sintetizados.
- Interfaz arcade neón, fondo de estrellas, proyectiles y explosiones.

## Estructura
- `model/`: estados y modelos.
- `controller/`: reglas, movimiento, colisiones, oleadas y jefes.
- `ui/`: interfaz Compose y renderizado Canvas.
- `audio/`: música y efectos.
- `data/`: persistencia local de puntuaciones.

## Requisitos
- Android Studio compatible con Android Gradle Plugin 8.7.2.
- JDK 17.
- Android SDK 35.

## Compilar
Desde la raíz del proyecto:

```bash
gradle :app:assembleDebug
```

O abre la carpeta raíz en Android Studio y ejecuta la configuración `app`.

## Controles
- Arrastra la nave para moverte.
- El disparo automático funciona durante la partida.
- Usa **FIRE** para disparar manualmente.
- Usa **PAUSE** para pausar.

## Validación
El proyecto conserva la lógica Kotlin del juego Android. La adaptación del renderizado se implementó con Jetpack Compose Canvas. Ejecuta una compilación local o CI para verificar el entorno destino.
