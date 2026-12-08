import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * Centraliza la configuración de {@link AnalizadorCSV} integrando cuatro fuentes según la política
 * de precedencia:
 *
 * <ol>
 *   <li>Argumentos de línea de comandos (mayor prioridad)
 *   <li>Variables de ambiente ({@code CSV_SEPARATOR}, {@code ANALIZADOR_OUTPUT})
 *   <li>Archivo de propiedades ({@code config/application.properties})
 *   <li>Valores predeterminados (menor prioridad)
 * </ol>
 */
public class Configuracion {

  private static final String RUTA_CONFIG_DEFECTO = "config/application.properties";
  private static final String ARCHIVO_DEFECTO = "datos/datos.csv";
  private static final String SEPARADOR_DEFECTO = ",";
  private static final String SALIDA_DEFECTO = "salida";
  private static final int MAX_REGISTROS_DEFECTO = 100;

  private String archivo;
  private String separador;
  private String directorioSalida;
  private boolean mostrarDetalles;
  private int maxRegistros;

  /**
   * Construye la configuración resolviendo propiedades, variables de ambiente y argumentos de línea
   * de comandos.
   *
   * @param args argumentos recibidos en {@code main(String[] args)}: {@code [archivo] [separador]
   *     [directorioSalida]}
   */
  public Configuracion(String[] args) {
    String rutaConfig = System.getenv().getOrDefault("ANALIZADOR_CONFIG", RUTA_CONFIG_DEFECTO);
    Properties propiedades = cargarPropiedades(rutaConfig);

    // 1. Valores predeterminados -> 2. Archivo .properties
    archivo = propiedades.getProperty("archivo", ARCHIVO_DEFECTO);
    separador = propiedades.getProperty("separador", SEPARADOR_DEFECTO);
    directorioSalida = propiedades.getProperty("directorioSalida", SALIDA_DEFECTO);
    mostrarDetalles = Boolean.parseBoolean(propiedades.getProperty("mostrarDetalles", "false"));
    maxRegistros =
        parsearEnteroSeguro(
            propiedades.getProperty("maxRegistros", String.valueOf(MAX_REGISTROS_DEFECTO)),
            MAX_REGISTROS_DEFECTO);

    // 3. Variables de ambiente
    String envSeparador = System.getenv("CSV_SEPARATOR");
    if (envSeparador != null && !envSeparador.isEmpty()) {
      separador = envSeparador;
    }
    String envSalida = System.getenv("ANALIZADOR_OUTPUT");
    if (envSalida != null && !envSalida.isBlank()) {
      directorioSalida = envSalida.trim();
    }

    // 4. Argumentos de línea de comandos (máxima prioridad)
    if (args != null) {
      if (args.length >= 1 && !args[0].isBlank()) {
        archivo = args[0].trim();
      }
      if (args.length >= 2 && !args[1].isEmpty()) {
        separador = args[1];
      }
      if (args.length >= 3 && !args[2].isBlank()) {
        directorioSalida = args[2].trim();
      }
    }
  }

  private Properties cargarPropiedades(String rutaArchivo) {
    Properties propiedades = new Properties();
    try (InputStreamReader lector =
        new InputStreamReader(new FileInputStream(rutaArchivo), StandardCharsets.UTF_8)) {
      propiedades.load(lector);
    } catch (IOException e) {
      System.out.println("Archivo de configuración no disponible. Se usará configuración predeterminada.");
    }
    return propiedades;
  }

  private static int parsearEnteroSeguro(String valor, int predeterminado) {
    if (valor == null || valor.isBlank()) {
      return predeterminado;
    }
    try {
      int numero = Integer.parseInt(valor.trim());
      return numero > 0 ? numero : predeterminado;
    } catch (NumberFormatException e) {
      System.err.println(
          "Advertencia: valor no numérico para maxRegistros ('"
              + valor
              + "'). Se usará "
              + predeterminado
              + ".");
      return predeterminado;
    }
  }

  /** @return ruta del archivo CSV a procesar */
  public String getArchivo() {
    return archivo;
  }

  /** @return separador de columnas configurado */
  public String getSeparador() {
    return separador;
  }

  /** @return directorio donde se almacenarán los resultados */
  public String getDirectorioSalida() {
    return directorioSalida;
  }

  /** @return {@code true} si deben imprimirse los valores leídos en detalle */
  public boolean isMostrarDetalles() {
    return mostrarDetalles;
  }

  /** @return cantidad máxima de registros numéricos a procesar */
  public int getMaxRegistros() {
    return maxRegistros;
  }
}
