# Prueba de un torneo por equipos

**Fecha:** 29 de noviembre de 2026  
**Entorno:** emulador Pixel 5 con Android 11  
**Torneo:** Copa Vecinal de Prueba, fútbol, todos contra todos, cupo de cuatro equipos.

## Recorrido verificado

| Paso | Resultado observado | Captura |
| --- | --- | --- |
| Crear equipos | Se crearon Azul de Prueba y Rojo de Prueba con un jugador registrado en cada equipo. | [Equipos registrados](01_equipos.png) |
| Crear el torneo e inscribir equipos | El torneo se guardó en modalidad por equipos y el contador de inscritos quedó en 2 de 4. | [Inscripciones](02_inscripciones.png) |
| Programar y abrir el partido | El encuentro apareció como programado para el 30 de noviembre a las 16:49. Se abrió su detalle desde la lista. | [Partido programado](03_partido_programado.png) |
| Registrar un resultado | El marcador 2–1 quedó guardado y el encuentro pasó a Finalizado. | [Marcador inicial](04_resultado.png) |
| Reabrir y corregir el resultado | El partido quedó 0–3. Se actualizó el mismo registro. | [Marcador corregido](05_resultado_corregido.png) |
| Consultar posiciones tras reiniciar la app | Rojo de Prueba pasó al primer puesto. Ambos equipos tenían un solo partido jugado. | [Tabla de posiciones](06_posiciones.png) |
| Consultar el historial tras reiniciar la app | El integrante de Azul de Prueba tenía un solo partido, una derrota y el marcador corregido 0–3. | [Historial del jugador](07_historial.png) |

## Alcance del historial y los avisos

- **Historial por jugador.** En torneos por equipos, muestra el resultado del equipo al que pertenece el jugador y su balance de partidos ganados, empatados y perdidos. El registro del marcador guarda los tantos de cada equipo. Para atribuir goles o asistencias y confirmar quién jugó en un partido concreto se requiere un registro individual por encuentro.
- **Recordatorios.** Son notificaciones locales del Android donde se guarda el encuentro. La prueba instrumentada en el emulador comprobó que el aviso se actualiza al reprogramar un partido próximo y se retira al finalizarlo. La distribución a otros teléfonos requeriría sincronizar los torneos entre dispositivos.
- **Celular físico.** La prueba queda pendiente. Durante el recorrido, el único dispositivo disponible era el emulador.
