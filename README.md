# App Torneo Deportivo

Aplicación Android para organizar torneos deportivos amateur. La versión actual permite registrar jugadores, crear torneos individuales, inscribir participantes y programar encuentros.

## Tecnologías

Java, Android SDK, AndroidX RecyclerView y Room. El proyecto se compila con Gradle y se organiza en modelo, vista y controlador.

## Instalación y ejecución

1. Clona o descarga el repositorio con una cuenta que tenga acceso.
2. Abre la carpeta del proyecto en Android Studio y espera a que termine la sincronización de Gradle. Instala la plataforma Android API 37 si Android Studio la solicita.
3. Selecciona un emulador o conecta un dispositivo con Android 11 (API 30) o superior.
4. Selecciona la configuración `app` y pulsa **Run**.
5. Para probar el flujo, registra un jugador, abre la lista de jugadores y crea un torneo individual. Abre la lista de torneos para ver el torneo guardado.

## Módulos terminados y comprobados para el Hito 2

| Módulo | Peso | Evidencia |
| --- | --- | --- |
| Registro de jugadores | 10% | [Formulario de registro](Evidencias/Capturas/09_registro_jugador_hito2.png) |
| Lista de jugadores | 10% | [Jugador registrado en la lista](Evidencias/Capturas/10_lista_jugadores_hito2.png) |
| Registro de torneos | 10% | [Torneo registrado](Evidencias/Capturas/11_registro_torneo_hito2.png) |

**Avance comprobado del Hito 2: 30%.** Se verificó en el emulador que el jugador y el torneo siguieran disponibles después de reiniciar la aplicación.

- [Plan de avance](PLAN_DE_AVANCE.docx)
- [Bitácora de desarrollo](BITACORA.docx)
