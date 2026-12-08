# Práctica: Ambiente de Ejecución en Java — `AnalizadorCSV`

**Estudiante:** Tirado Lam José Carlos  
**Matrícula:** 225213509  
**Docente:** René Francisco Navarro Hernandez  
**Curso:** Desarrollo de Sistemas III — Universidad de Sonora

Aplicación Java (`AnalizadorCSV`) configurada externamente mediante **argumentos de línea de comandos**, **variables de ambiente** y **archivos `.properties`**, aplicando una política clara de precedencia encapsulada en la clase `Configuracion`.

---

## 1. Estructura del proyecto

```text
analizador-csv/
├── config/
│   └── application.properties
├── datos/
│   └── datos.csv
├── evidencias/
│   ├── evidencia1_ejecucion_properties.png
│   ├── evidencia2_precedencia_casos_1_y_2.png
│   └── evidencia3_precedencia_casos_3_y_4.png
├── src/
│   ├── AnalizadorCSV.java
│   └── Configuracion.java
└── README.md
```

---

## 2. Política de precedencia implementada

De mayor a menor prioridad:

1. **Argumentos de línea de comandos (`String[] args`):** `args[0]` = archivo, `args[1]` = separador, `args[2]` = directorio de salida.
2. **Variables de ambiente (`System.getenv()`):** `CSV_SEPARATOR` y `ANALIZADOR_OUTPUT` *(y opcionalmente `ANALIZADOR_CONFIG` para indicar otro archivo `.properties`)*.
3. **Archivo de propiedades (`config/application.properties`):** claves `archivo`, `separador`, `directorioSalida`, `mostrarDetalles` y `maxRegistros`.
4. **Valores predeterminados:** `archivo="datos/datos.csv"`, `separador=","`, `directorioSalida="salida"`, `mostrarDetalles=false`, `maxRegistros=100`.

---

## 3. Compilación y ejecución

```powershell
# Compilar
javac -encoding UTF-8 src/Configuracion.java src/AnalizadorCSV.java

# Ejecutar usando config/application.properties
java -cp src AnalizadorCSV

# Sobrescribir con variables de ambiente (PowerShell)
$env:CSV_SEPARATOR="|"
$env:ANALIZADOR_OUTPUT="resultados_env"
java -cp src AnalizadorCSV

# Sobrescribir con argumentos de línea de comandos (máxima prioridad)
java -cp src AnalizadorCSV datos/datos.csv ":" resultados_cli
```

---

## 4. Evidencias de ejecución y pruebas de precedencia

### Ejecución estándar con `config/application.properties` y análisis de `datos/datos.csv`
![Evidencia 1: Compilación y ejecución con properties](evidencias/evidencia1_ejecucion_properties.png)

### Casos 1 y 2 de precedencia (Predeterminado `,` vs. `application.properties` `;`)
![Evidencia 2: Precedencia casos 1 y 2](evidencias/evidencia2_precedencia_casos_1_y_2.png)

### Casos 3 y 4 de precedencia (Variables de ambiente `|` vs. Argumentos de línea de comandos `:`)
![Evidencia 3: Precedencia casos 3 y 4](evidencias/evidencia3_precedencia_casos_3_y_4.png)

---

## 5. Respuestas a las preguntas y discusiones de la práctica

### Sección 5 — Argumentos de línea de comandos
1. **¿Qué valor tiene `args.length` en cada ejecución?**
   - `java -cp src AnalizadorCSV datos/datos.csv` → `args.length = 1` (`args[0] = "datos/datos.csv"`).
   - `java -cp src AnalizadorCSV datos/datos.csv ","` → `args.length = 2` (`args[1] = ","`).
   - `java -cp src AnalizadorCSV datos/datos.csv "," resultados` → `args.length = 3` (`args[2] = "resultados"`).
2. **¿Qué ocurre si no se proporciona ningún argumento?**  
   Java entrega un arreglo vacío (no `null`), por lo que `args.length` es `0`. Si el programa intenta acceder a `args[0]` sin verificar el tamaño lanzará `ArrayIndexOutOfBoundsException`; por ello se valida la longitud antes de leer cualquier posición.
3. **¿Todos los argumentos se reciben como texto?**  
   Sí, la firma `main(String[] args)` entrega todos los argumentos como objetos `String`. Si se necesita un número o un booleano, debe convertirse explícitamente (`Integer.parseInt`, `Double.parseDouble`, `Boolean.parseBoolean`) manejando posibles errores de formato.

### Sección 12 — Discusión: ¿Significa esto que las variables de ambiente son completamente seguras?
**No.** Usar variables de ambiente es mucho mejor que escribir contraseñas o claves directamente en el código fuente (porque evita filtrar secretos en Git/GitHub), pero **no garantiza seguridad absoluta**:
- Cualquier proceso hijo hereda por defecto las variables de ambiente del proceso padre.
- Usuarios con privilegios en el mismo equipo o herramientas de diagnóstico/logs/volcados de memoria pueden inspeccionarlas.
- En entornos de producción reales, los secretos críticos deben protegerse además con gestores de secretos especializados (por ejemplo, HashiCorp Vault, AWS Secrets Manager, Azure Key Vault) o archivos con permisos restringidos de sistema operativo y rotación periódica.

### Sección 17 — Pregunta: ¿Qué ocurriría si el archivo contiene `maxRegistros=cien`?
Si se convierte directamente con `Integer.parseInt("cien")` sin manejo de excepciones, la aplicación lanzaría una excepción no verificada `NumberFormatException` y terminaría abruptamente. En `Configuracion.java` este caso se maneja con `parsearEnteroSeguro(...)` dentro de un bloque `try-catch (NumberFormatException)`, mostrando una advertencia clara y recurriendo al valor predeterminado (`100`) sin interrumpir la ejecución.
