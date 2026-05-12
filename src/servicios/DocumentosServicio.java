package servicios;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import modelos.Documento;

public class DocumentosServicio {

    private static List<Documento> documentos = Collections.emptyList();
    private static String[] encabezados = new String[] { "#", "Primer Apellido", "Segundo Apellido", "Nombres",
            "Documento" };

    public static String[] getEncabezados() {
        return encabezados;
    }

    public static void cargar(String nombreArchivo) {
        try {
            var lineas = Files.lines(Paths.get(nombreArchivo));
            documentos = lineas.skip(1)
                    .map(linea -> linea.split(";"))
                    .map(textos -> new Documento(textos[0], textos[1], textos[2], textos[3]))
                    .collect(Collectors.toList());

        } catch (Exception ex) {
            Collections.emptyList();
        }
    }

    public static void mostrar(JTable tbl) {
        AtomicInteger fila = new AtomicInteger(1);
        var datos = documentos.stream()
                .map(documento -> new String[] {
                        String.valueOf(fila.getAndIncrement()),
                        documento.getApellido1(),
                        documento.getApellido2(),
                        documento.getNombre(),
                        documento.getDocumento() })
                .collect(Collectors.toList())
                .toArray(String[][]::new);

        /*
         * String[][] datos = new String[documentos.size()][encabezados.length];
         * IntStream.range(0, datos.length).forEach(fila -> {
         * Documento dato = documentos.get(fila);
         * datos[fila][0] = String.valueOf(fila);
         * datos[fila][1] = dato.getApellido1();
         * datos[fila][2] = dato.getApellido2();
         * datos[fila][3] = dato.getNombre();
         * datos[fila][4] = dato.getDocumento();
         * });
         */

        /*
         * String[][] datos = new String[documentos.size()][encabezados.length];
         * AtomicInteger fila = new AtomicInteger(0);
         * documentos.forEach(dato -> {
         * int i = fila.getAndIncrement();
         * datos[fila][0] = String.valueOf(i);
         * datos[i][1] = dato.getApellido1();
         * datos[i][2] = dato.getApellido2();
         * datos[i][3] = dato.getNombre();
         * datos[i][4] = dato.getDocumento();
         * });
         */
        var dtm = new DefaultTableModel(datos, encabezados);
        tbl.setModel(dtm);
    }

    private static boolean esMayor(Documento d1, Documento d2, int criterio) {
        if (criterio == 0) // primero nombre completo y luego el tipo de documento
        {
            return d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0 ||
                    (d1.getNombreCompleto().equals(d2.getNombreCompleto()) &&
                            d1.getDocumento().compareTo(d2.getDocumento()) > 0);
        } else // primero el tipo de documento y luego el nombre completo
        {
            return d1.getDocumento().compareTo(d2.getDocumento()) > 0 ||
                    (d1.getDocumento().equals(d2.getDocumento()) &&
                            d1.getNombreCompleto().compareTo(d2.getNombreCompleto()) > 0);
        }
    }

    private static void intercambiar(int i, int j) {
        if (0 <= i && i < documentos.size() && 0 <= j && j < documentos.size()) {
            var aux = documentos.get(i);
            documentos.set(i, documentos.get(j));
            documentos.set(j, aux);
        }
    }

    public static void ordenarBurbuja(int criterio) {
        for (int i = 0; i < documentos.size() - 1; i++) {
            for (int j = i + 1; j < documentos.size(); j++) {
                if (esMayor(documentos.get(i), documentos.get(j), criterio)) {
                    intercambiar(i, j);
                }
            }
        }
    }

    private static int ubicarPivote(int inicio, int fin, int criterio) {
        int pivote = inicio;
        var documentoPivote = documentos.get(pivote);
        for (int i = inicio + 1; i <= fin; i++) {
            if (esMayor(documentoPivote, documentos.get(i), criterio)) {
                pivote++;
                if (i != pivote)
                    intercambiar(i, pivote);
            }
        }
        if (inicio != pivote)
            intercambiar(inicio, pivote);
        return pivote;
    }

    private static void ordenarRapido(int inicio, int fin, int criterio) {
        if (inicio >= fin) {
            return;
        } else {
            int pivote = ubicarPivote(inicio, fin, criterio);
            ordenarRapido(inicio, pivote - 1, criterio);
            ordenarRapido(pivote + 1, fin, criterio);
        }
    }

    public static void ordenarRapido(int criterio) {
        ordenarRapido(0, documentos.size() - 1, criterio);
    }

    public static void ordenarSeleccion(int criterio) {

        for (int i = 0; i < documentos.size() - 1; i++) {

            int menor = i;

            for (int j = i + 1; j < documentos.size(); j++) {

                if (esMayor(documentos.get(menor), documentos.get(j), criterio)) {
                    menor = j;
                }
            }

            if (menor != i) {
                intercambiar(i, menor);
            }
        }
    }

    private static void ordenarMezcla(int inicio, int fin, int criterio) {

        if (inicio >= fin) {
            return;
        }

        int mitad = (inicio + fin) / 2;

        ordenarMezcla(inicio, mitad, criterio);
        ordenarMezcla(mitad + 1, fin, criterio);

        combinar(inicio, mitad, fin, criterio);
    }

    public static void ordenarMezcla(int criterio) {
        ordenarMezcla(0, documentos.size() - 1, criterio);
    }

    // Para ordenar mezcla se necesita combinar los elementos de la lista
    private static void combinar(int inicio, int mitad, int fin, int criterio) {

        List<Documento> auxiliar = new java.util.ArrayList<>();

        int i = inicio;
        int j = mitad + 1;

        while (i <= mitad && j <= fin) {

            if (esMayor(documentos.get(i), documentos.get(j), criterio)) {
                auxiliar.add(documentos.get(j));
                j++;
            } else {
                auxiliar.add(documentos.get(i));
                i++;
            }
        }

        while (i <= mitad) {
            auxiliar.add(documentos.get(i));
            i++;
        }

        while (j <= fin) {
            auxiliar.add(documentos.get(j));
            j++;
        }

        for (int k = 0; k < auxiliar.size(); k++) {
            documentos.set(inicio + k, auxiliar.get(k));
        }
    }

    public static int bucarBinariaPorNombre(String texto) {
        return bucarBinariaPorNombre(texto, 0, documentos.size() - 1);
    }

    private static int bucarBinariaPorNombre(String texto, int inicio, int fin) {
        if (inicio > fin)
            return -1;
        // Hallar el medio
        int medio = (inicio + fin) / 2;
        Documento documento = documentos.get(medio);

        // Comparar para la llamada recursiva
        if (documento.getNombreCompleto().startsWith(texto)) {
            return medio;
        }
        if (texto.compareTo(documento.getNombreCompleto()) < 0) {
            return bucarBinariaPorNombre(texto, inicio, medio - 1);
        }
        return bucarBinariaPorNombre(texto, medio + 1, fin);
    }
}
