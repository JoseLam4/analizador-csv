/**
 * Versión inicial (Parte I): lectura y validación de argumentos de línea de comandos.
 */
public class AnalizadorCSV {

  public static void main(String[] args) {
    if (args.length < 1) {
      System.out.println("Uso: java AnalizadorCSV <archivo.csv> [separador]");
      return;
    }

    String archivo = args[0];
    String separador = ",";
    if (args.length >= 2) {
      separador = args[1];
    }

    System.out.println("Archivo: " + archivo);
    System.out.println("Separador: " + separador);
  }
}
