import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Partes III y IV: carga de {@code config/application.properties} y política de precedencia
 * (argumentos > variables de ambiente > archivo de propiedades > valores predeterminados).
 */
public class AnalizadorCSV {

  public static void main(String[] args) {
    Properties propiedades = new Properties();
    try (FileInputStream entrada = new FileInputStream("config/application.properties")) {
      propiedades.load(entrada);
    } catch (IOException e) {
      System.out.println("Se utilizará configuración predeterminada.");
    }

    // 1. Valores predeterminados -> 2. Archivo properties
    String archivo = propiedades.getProperty("archivo", "datos/datos.csv");
    String separador = propiedades.getProperty("separador", ",");
    String directorioSalida = propiedades.getProperty("directorioSalida", "salida");
    boolean mostrarDetalles =
        Boolean.parseBoolean(propiedades.getProperty("mostrarDetalles", "false"));
    int maxRegistros = parsearEnteroSeguro(propiedades.getProperty("maxRegistros", "100"), 100);

    // 3. Variables de ambiente
    separador = System.getenv().getOrDefault("CSV_SEPARATOR", separador);
    directorioSalida = System.getenv().getOrDefault("ANALIZADOR_OUTPUT", directorioSalida);

    // 4. Argumentos de línea de comandos (máxima prioridad)
    if (args.length >= 1) {
      archivo = args[0];
    }
    if (args.length >= 2) {
      separador = args[1];
    }

    System.out.println("Archivo: " + archivo);
    System.out.println("Separador: " + separador);
    System.out.println("Directorio: " + directorioSalida);
    System.out.println("Mostrar detalles: " + mostrarDetalles);
    System.out.println("Máx. registros: " + maxRegistros);
  }

  private static int parsearEnteroSeguro(String valor, int predeterminado) {
    try {
      int n = Integer.parseInt(valor.trim());
      return n > 0 ? n : predeterminado;
    } catch (NumberFormatException e) {
      System.err.println(
          "Advertencia: valor inválido para maxRegistros ('"
              + valor
              + "'). Se usará "
              + predeterminado
              + ".");
      return predeterminado;
    }
  }
}
