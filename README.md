# SofIA Stand — motor de escenas

Extracto público del proyecto Android SofIA Stand: organiza un escritorio de sobremesa en escenas con reloj, música y paneles configurables. Esta copia contiene código Kotlin real del motor y una vista de demostración, no la aplicación Android completa.

- **Escenas:** orden y visibilidad independientes, selección inicial y protección contra ocultar la última escena.
- **Escritorio:** uno a cuatro paneles, proporciones acotadas y posiciones persistentes en el modelo.
- **Rotador:** posiciones independientes con máximo de seis widgets y límites de intervalo.
- **Reloj y Pomodoro:** catálogo de 12 familias × 9 paletas y operaciones de pausa/reanudación para el temporizador. El renderer Android y su almacenamiento no están en esta edición.

## Ver la demo

Abre el archivo [demo/index.html](demo/index.html) con un navegador. El HTML ya generado funciona sin conexión. Puedes expandir las escenas; los datos de batería y hora son ilustrativos. No hay cuenta, integración musical, permisos del dispositivo ni conexión a servidores. No es una APK ni una versión estable del producto Android.

## Ejecutar y probar

Con JDK 17 y Gradle compatible con Kotlin 2.2, desde este directorio:

```sh
gradle test
gradle run
```

La primera compilación puede descargar las dependencias de desarrollo declaradas. `gradle run` vuelve a generar `demo/index.html` ejecutando los modelos Kotlin. También es posible usar el compilador Kotlin/JVM 2.2.10 con JDK 17:

```sh
kotlinc src/main/kotlin/solutions/sofia/stand/*.kt -include-runtime -d /tmp/stand-demo.jar
java -jar /tmp/stand-demo.jar
```

Los archivos de escenas y catálogo proceden de la aplicación de laboratorio. Se extrajeron las operaciones puras de escritorio, temporizador y rotador sin el almacenamiento Android. En la escena incluida, el panel de cuotas se sustituyó por el Pomodoro. La vista web es específica de esta copia.

No se empaquetan SDKs externos, integraciones de cuenta o instalación, ni recursos de referencia de terceros. La publicación de esta copia de exhibición no implica una licencia de código abierto.

