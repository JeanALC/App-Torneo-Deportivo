# App Torneo Deportivo

Aplicación Android para organizar torneos deportivos amateur entre amigos y equipos locales. Admite torneos individuales y por equipos en formato todos contra todos.

**Avance funcional del enunciado: 100%.** El recorrido por equipos, la corrección del marcador y la persistencia se verificaron en el emulador. La validación de recordatorios en un celular físico sigue pendiente.

## Funciones

| Función | Qué permite hacer |
| --- | --- |
| Gestión de jugadores y torneos | Registrar, listar y editar jugadores y torneos. Eliminar registros cuando no tengan vínculos que deban conservarse. |
| Equipos e inscripciones | Formar equipos con jugadores registrados e inscribir jugadores o equipos según la modalidad del torneo. |
| Programación de partidos | Seleccionar dos participantes inscritos y asignar o cambiar la fecha y la hora del encuentro. |
| Resultados | Registrar el marcador, finalizar el partido y corregir el resultado desde el detalle. |
| Tabla de posiciones | Calcular la clasificación con los partidos finalizados. Aplica reglas diferenciadas para fútbol, básquet y vóley. |
| Historial por jugador | Consultar sus encuentros y el balance de victorias, empates y derrotas. En modalidad por equipos, el historial refleja el resultado de su equipo. |
| Recordatorios | Recibir avisos en el dispositivo donde se guarda el encuentro. Al reprogramarlo, se actualiza el aviso. Al finalizarlo, se retira. |

## Instalación y ejecución

1. Clona o descarga el repositorio con una cuenta que tenga acceso.
2. Abre la carpeta del proyecto en Android Studio y sincroniza Gradle. El proyecto usa el SDK de Android API 37 y Gradle con JDK 25.
3. Selecciona un emulador o conecta un dispositivo con Android 11 (API 30) o superior.
4. Selecciona la configuración `app` y pulsa **Run**.

## Cómo usar la app

1. Registra los jugadores. Para un torneo por equipos, entra a **Administrar equipos** y selecciona los integrantes de cada equipo.
2. Crea un torneo en modalidad individual o por equipos. Abre **Inscribir jugadores o equipos** y registra al menos dos participantes.
3. En **Programar partidos**, elige el torneo y los participantes, e indica la fecha y hora. Habilita las notificaciones si Android te pide permiso. El aviso local se programa aproximadamente dos horas antes del encuentro y su horario de entrega depende del sistema.
4. Abre el encuentro desde la lista del torneo. Guarda el marcador o usa **Corregir resultado** para actualizarlo.
5. Consulta **Tabla de posiciones** o **Estadísticas** desde el inicio. La clasificación y el historial reflejan el último resultado guardado.

## Tecnología y evidencias

Java, Android SDK, AndroidX RecyclerView, Gradle y Room sobre SQLite. El código sigue MVC. Las pantallas muestran los datos, los controladores aplican las reglas y Room conserva los registros en el dispositivo.

- [Plan de avance](PLAN_DE_AVANCE.docx)
- [Recorrido de prueba por equipos y capturas](Evidencias/Prueba%20por%20equipos/README.md)
- [Pruebas de competencia y recordatorios](app/src/androidTest/java/androidx/appcompat/widget/torneodeportivo/controller/CompetenciaTest.java)
- [Bitácora de desarrollo](BITACORA.docx)
