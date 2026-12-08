import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Aplicación principal que carga su configuración externa mediante {@link Configuracion}, procesa
 * un archivo CSV numérico y guarda un resumen estadístico en el directorio de salida configurado.
 */
public class AnalizadorCSV {

  /**
   * Punto de entrada de la aplicación.
   *
   * @param args argumentos opcionales: {@code [archivo.csv] [separador] [directorioSalida]}
   */
  public static void main(String[] args) {
    Configuracion configuracion = new Configuracion(args);

    System.out.println("=== Configuración de la aplicación ===");
    System.out.println("Archivo          : " + configuracion.getArchivo());
    System.out.println("Separador        : " + configuracion.getSeparador());
    System.out.println("Salida           : " + configuracion.getDirectorioSalida());
    System.out.println("Mostrar detalles : " + configuracion.isMostrarDetalles());
    System.out.println("Máx. registros   : " + configuracion.getMaxRegistros());

    procesarArchivo(configuracion);
  }

  private static void procesarArchivo(Configuracion config) {
    List<Double> valores = new ArrayList<>();
    String regexSeparador = Pattern.quote(config.getSeparador());

    try (BufferedReader lector =
        new BufferedReader(new FileReader(config.getArchivo(), StandardCharsets.UTF_8))) {
      String linea;
      boolean primeraLinea = true;

      while ((linea = lector.readLine()) != null && valores.size() < config.getMaxRegistros()) {
        String limpia = linea.trim();
        if (limpia.isEmpty()) {
          continue;
        }
        String[] columnas = limpia.split(regexSeparador);
        String primeraColumna = columnas[0].trim();

        try {
          double valor = Double.parseDouble(primeraColumna);
          valores.add(valor);
          primeraLinea = false;
        } catch (NumberFormatException e) {
          if (primeraLinea) {
            primeraLinea = false; // Encabezado opcional (p. ej. "valor")
            continue;
          }
          System.err.println("Registro ignorado (no numérico): '" + primeraColumna + "'");
        }
      }
    } catch (IOException e) {
      System.err.println("Error al leer '" + config.getArchivo() + "': " + e.getMessage());
      return;
    }

    if (valores.isEmpty()) {
      System.out.println("No se encontraron valores numéricos para analizar.");
      return;
    }

    double suma = 0.0;
    double minimo = Double.POSITIVE_INFINITY;
    double maximo = Double.NEGATIVE_INFINITY;
    for (double v : valores) {
      suma += v;
      if (v < minimo) {
        minimo = v;
      }
      if (v > maximo) {
        maximo = v;
      }
    }
    double promedio = suma / valores.size();

    StringBuilder reporte = new StringBuilder();
    reporte.append("\n=== Resumen del análisis CSV ===\n");
    if (config.isMostrarDetalles()) {
      reporte.append("Valores leídos   : ").append(valores).append('\n');
    }
    reporte.append(String.format(Locale.US, "Registros (n)    : %d%n", valores.size()));
    reporte.append(String.format(Locale.US, "Suma             : %.2f%n", suma));
    reporte.append(String.format(Locale.US, "Mínimo           : %.2f%n", minimo));
    reporte.append(String.format(Locale.US, "Máximo           : %.2f%n", maximo));
    reporte.append(String.format(Locale.US, "Promedio         : %.2f%n", promedio));

    System.out.print(reporte);
    guardarResumen(config.getDirectorioSalida(), reporte.toString());
  }

  private static void guardarResumen(String directorioSalida, String contenido) {
    try {
      Path dir = Path.of(directorioSalida);
      Files.createDirectories(dir);
      Path salida = dir.resolve("resumen.txt");
      Files.writeString(salida, contenido, StandardCharsets.UTF_8);
      System.out.println("Resumen guardado en: " + salida);
    } catch (IOException e) {
      System.err.println("No fue posible guardar el resumen: " + e.getMessage());
    }
  }
}
