import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Queue;

/**
 * Representa un grafo dirigido y ponderado mediante una matriz de costos.
 */
public final class Grafo {
    /** Valor centinela que representa la ausencia de una arista. */
    public static final int INFINITO = 1_000_000_000;

    /** Nombres de las ciudades, ordenados por su indice en el grafo. */
    private final String[] ciudades;

    /** Costos de las aristas; las filas y columnas se mantienen encapsuladas. */
    private final int[][] costos;

    /**
     * Crea un grafo sin aristas y con los nombres de las ciudades indicados.
     *
     * @param ciudades nombres de los vertices, en el orden de sus indices
     * @throws IllegalArgumentException si no se proporcionan ciudades
     */
    public Grafo(String... ciudades) {
        if (ciudades == null || ciudades.length == 0) {
            throw new IllegalArgumentException("El grafo debe tener al menos una ciudad.");
        }

        this.ciudades = ciudades.clone();
        this.costos = new int[ciudades.length][ciudades.length];
        for (int i = 0; i < costos.length; i++) {
            Arrays.fill(costos[i], INFINITO);
            costos[i][i] = 0;
        }
    }

    /**
     * Agrega o reemplaza una arista dirigida entre dos ciudades.
     *
     * @param origen indice de la ciudad de salida
     * @param destino indice de la ciudad de llegada
     * @param costo peso no negativo de la arista
     * @throws IndexOutOfBoundsException si alguno de los indices no pertenece al grafo
     * @throws IllegalArgumentException si el costo es negativo
     */
    public void agregarArista(int origen, int destino, int costo) {
        validarIndice(origen);
        validarIndice(destino);
        if (costo < 0) {
            throw new IllegalArgumentException("El costo de una ruta no puede ser negativo.");
        }
        costos[origen][destino] = costo;
    }

    /**
     * Obtiene la cantidad de vertices del grafo.
     *
     * @return cantidad de ciudades
     */
    public int getCantidadCiudades() {
        return ciudades.length;
    }

    /**
     * Obtiene el nombre de una ciudad.
     *
     * @param indice indice de la ciudad
     * @return nombre de la ciudad indicada
     * @throws IndexOutOfBoundsException si el indice no pertenece al grafo
     */
    public String getNombreCiudad(int indice) {
        validarIndice(indice);
        return ciudades[indice];
    }

    /**
     * Obtiene el costo de una arista o {@link #INFINITO} si no existe.
     *
     * @param origen indice de la ciudad de salida
     * @param destino indice de la ciudad de llegada
     * @return costo de la arista o el valor centinela
     * @throws IndexOutOfBoundsException si alguno de los indices no pertenece al grafo
     */
    public int getCosto(int origen, int destino) {
        validarIndice(origen);
        validarIndice(destino);
        return costos[origen][destino];
    }

    /**
     * Indica si existe una arista directa entre dos ciudades distintas.
     *
     * @param origen indice de la ciudad de salida
     * @param destino indice de la ciudad de llegada
     * @return {@code true} si hay una arista dirigida entre las ciudades
     * @throws IndexOutOfBoundsException si alguno de los indices no pertenece al grafo
     */
    public boolean existeArista(int origen, int destino) {
        validarIndice(origen);
        validarIndice(destino);
        return origen != destino && getCosto(origen, destino) != INFINITO;
    }

    /**
     * Busca los usuarios que estan exactamente a una cantidad de grados del origen.
     *
     * @param origen indice del usuario desde el que se buscan contactos
     * @param grado grado de separacion solicitado, comenzando por 1
     * @return indices de los contactos encontrados en orden BFS
     * @throws IndexOutOfBoundsException si el origen no pertenece al grafo
     * @throws IllegalArgumentException si el grado es menor que 1
     */
    public List<Integer> buscarContactosPorGrado(int origen, int grado) {
        validarIndice(origen);
        if (grado < 1) {
            throw new IllegalArgumentException("El grado de separacion debe ser al menos 1.");
        }

        int[] niveles = new int[ciudades.length];
        Arrays.fill(niveles, -1);
        niveles[origen] = 0;
        Queue<Integer> cola = new ArrayDeque<>();
        List<Integer> contactos = new ArrayList<>();
        cola.add(origen);

        while (!cola.isEmpty()) {
            int actual = cola.remove();
            if (niveles[actual] >= grado) {
                continue;
            }
            for (int contacto = 0; contacto < ciudades.length; contacto++) {
                if (existeArista(actual, contacto) && niveles[contacto] == -1) {
                    niveles[contacto] = niveles[actual] + 1;
                    if (niveles[contacto] == grado) {
                        contactos.add(contacto);
                    } else {
                        cola.add(contacto);
                    }
                }
            }
        }
        return Collections.unmodifiableList(contactos);
    }

    /**
     * Explora en profundidad la cadena de contactos alcanzable desde un usuario.
     *
     * @param origen indice del usuario desde el que comienza la exploracion
     * @return indices visitados en orden DFS
     * @throws IndexOutOfBoundsException si el origen no pertenece al grafo
     */
    public List<Integer> explorarCadenaContactos(int origen) {
        validarIndice(origen);
        boolean[] visitados = new boolean[ciudades.length];
        int[] siguienteContacto = new int[ciudades.length];
        int[] pila = new int[ciudades.length];
        int cima = 0;
        List<Integer> orden = new ArrayList<>();
        pila[cima] = origen;
        visitados[origen] = true;
        orden.add(origen);

        while (cima >= 0) {
            int actual = pila[cima];
            int contacto = siguienteContacto[actual];
            while (contacto < ciudades.length
                && (!existeArista(actual, contacto) || visitados[contacto])) {
                contacto++;
            }
            siguienteContacto[actual] = contacto + 1;
            if (contacto == ciudades.length) {
                cima--;
            } else {
                visitados[contacto] = true;
                orden.add(contacto);
                pila[++cima] = contacto;
            }
        }
        return Collections.unmodifiableList(orden);
    }

    /**
     * Detecta componentes conexas, considerando una conexion en cualquiera de los sentidos.
     *
     * @return comunidades como listas inmutables de indices de usuarios
     */
    public List<List<Integer>> detectarComunidades() {
        boolean[] visitados = new boolean[ciudades.length];
        List<List<Integer>> comunidades = new ArrayList<>();

        for (int usuario = 0; usuario < ciudades.length; usuario++) {
            if (visitados[usuario]) {
                continue;
            }
            List<Integer> comunidad = new ArrayList<>();
            Queue<Integer> cola = new ArrayDeque<>();
            cola.add(usuario);
            visitados[usuario] = true;

            while (!cola.isEmpty()) {
                int actual = cola.remove();
                comunidad.add(actual);
                for (int contacto = 0; contacto < ciudades.length; contacto++) {
                    if (!visitados[contacto]
                        && (existeArista(actual, contacto) || existeArista(contacto, actual))) {
                        visitados[contacto] = true;
                        cola.add(contacto);
                    }
                }
            }
            comunidades.add(Collections.unmodifiableList(comunidad));
        }
        return Collections.unmodifiableList(comunidades);
    }

    /**
     * Verifica que un indice corresponda a una ciudad del grafo.
     *
     * @param indice indice que se valida
     * @throws IndexOutOfBoundsException si el indice es invalido
     */
    private void validarIndice(int indice) {
        if (indice < 0 || indice >= ciudades.length) {
            throw new IndexOutOfBoundsException("Indice de ciudad fuera del grafo: " + indice);
        }
    }
}
