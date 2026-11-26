import java.util.List;

/**
 * Punto de entrada y presentacion de la demostracion de la red profesional.
 */
public class Main {
    /** Indice del candidato que se utiliza como origen de los recorridos. */
    private static final int CANDIDATO = 0;

    /** Indice de la reclutadora tech a la que se calcula la ruta recomendada. */
    private static final int RECLUTADORA_TECH = 3;

    /**
     * Evita crear instancias de la clase de presentacion.
     */
    private Main() {
    }

    /**
     * Construye la red y ejecuta BFS, DFS, Dijkstra y Floyd-Warshall.
     *
     * @param args argumentos de linea de comandos; no se utilizan
     */
    public static void main(String[] args) {
        Grafo grafo = crearRedProfesional();
        imprimirUsuarios(grafo);
        imprimirConexiones(grafo);
        imprimirSugerenciasBFS(grafo);
        imprimirExploracionDFS(grafo);

        ResultadoDijkstra resultadoDijkstra =
            new Dijkstra().calcular(grafo, CANDIDATO);
        imprimirRecomendacionDijkstra(grafo, resultadoDijkstra);

        ResultadoFloydWarshall resultadoFloyd =
            new FloydWarshall().calcular(grafo);
        imprimirAnalisisFloydWarshall(grafo, resultadoFloyd);
    }

    /**
     * Crea seis perfiles conectados y una comunidad aislada de dos perfiles.
     *
     * @return red profesional de ejemplo
     */
    private static Grafo crearRedProfesional() {
        Grafo grafo = new Grafo(
            "Lucia Perez (Candidata)",
            "Mateo Ruiz (Desarrollador)",
            "Sofia Castro (Product Manager)",
            "Valentina Mora (Reclutadora Tech)",
            "Diego Leon (Reclutador)",
            "Camila Rojas (Mentora)",
            "Andres Gil (Disenador UX)",
            "Elena Cruz (Investigadora UX)"
        );
        agregarConexion(grafo, 0, 1, 1);
        agregarConexion(grafo, 0, 2, 4);
        agregarConexion(grafo, 1, 3, 2);
        agregarConexion(grafo, 1, 5, 3);
        agregarConexion(grafo, 2, 3, 1);
        agregarConexion(grafo, 3, 4, 1);
        agregarConexion(grafo, 4, 5, 2);
        agregarConexion(grafo, 6, 7, 3);
        return grafo;
    }

    /**
     * Agrega la conexion profesional en ambos sentidos con friccion de 1 a 5.
     *
     * @param grafo red que se modifica
     * @param usuarioA primer usuario
     * @param usuarioB segundo usuario
     * @param friccion distancia relacional
     */
    private static void agregarConexion(
        Grafo grafo, int usuarioA, int usuarioB, int friccion
    ) {
        grafo.agregarArista(usuarioA, usuarioB, friccion);
        grafo.agregarArista(usuarioB, usuarioA, friccion);
    }

    /**
     * Imprime la correspondencia entre indices y perfiles profesionales.
     *
     * @param grafo red cuyos usuarios se muestran
     */
    private static void imprimirUsuarios(Grafo grafo) {
        System.out.println("Red social profesional tipo LinkedIn:");
        for (int usuario = 0; usuario < grafo.getCantidadCiudades(); usuario++) {
            System.out.printf("%d = %s%n", usuario, grafo.getNombreCiudad(usuario));
        }
    }

    /**
     * Lista las conexiones directas con su friccion relacional.
     *
     * @param grafo red cuyas conexiones se muestran
     */
    private static void imprimirConexiones(Grafo grafo) {
        System.out.println("\nConexiones profesionales (friccion de 1 a 5):");
        for (int origen = 0; origen < grafo.getCantidadCiudades(); origen++) {
            for (int destino = origen + 1; destino < grafo.getCantidadCiudades(); destino++) {
                if (grafo.existeArista(origen, destino)) {
                    System.out.printf(
                        "%s <-> %s: %d%n",
                        grafo.getNombreCiudad(origen),
                        grafo.getNombreCiudad(destino),
                        grafo.getCosto(origen, destino)
                    );
                }
            }
        }
    }

    /**
     * Muestra los contactos sugeridos exactamente a dos y tres grados.
     *
     * @param grafo red profesional que se analiza
     */
    private static void imprimirSugerenciasBFS(Grafo grafo) {
        System.out.println("\nBFS: sugerencias para "
            + grafo.getNombreCiudad(CANDIDATO));
        imprimirContactosPorGrado(grafo, 2);
        imprimirContactosPorGrado(grafo, 3);
    }

    /**
     * Imprime los contactos encontrados a un grado especifico.
     *
     * @param grafo red que aporta los nombres de usuario
     * @param grado grado de separacion solicitado
     */
    private static void imprimirContactosPorGrado(Grafo grafo, int grado) {
        List<Integer> contactos = grafo.buscarContactosPorGrado(CANDIDATO, grado);
        System.out.printf(
            "%d.o grado: %s%n",
            grado,
            formatearUsuarios(grafo, contactos)
        );
    }

    /**
     * Muestra la cadena DFS y las comunidades de la red.
     *
     * @param grafo red profesional que se analiza
     */
    private static void imprimirExploracionDFS(Grafo grafo) {
        System.out.println("\nDFS: exploracion desde "
            + grafo.getNombreCiudad(CANDIDATO));
        System.out.println("Cadena de contactos: "
            + formatearUsuarios(grafo, grafo.explorarCadenaContactos(CANDIDATO)));
        System.out.println("Comunidades detectadas:");
        int numeroComunidad = 1;
        for (List<Integer> comunidad : grafo.detectarComunidades()) {
            System.out.printf(
                "  Comunidad %d: %s%n",
                numeroComunidad++,
                formatearUsuarios(grafo, comunidad)
            );
        }
    }

    /**
     * Muestra el historial de Dijkstra y la ruta de friccion minima al reclutador.
     *
     * @param grafo red profesional que aporta los nombres
     * @param resultado resultado de Dijkstra
     */
    private static void imprimirRecomendacionDijkstra(
        Grafo grafo, ResultadoDijkstra resultado
    ) {
        System.out.println("\nDijkstra: ruta de menor friccion hasta "
            + grafo.getNombreCiudad(RECLUTADORA_TECH));
        for (ResultadoDijkstra.Estado estado : resultado.getEstados()) {
            System.out.println(
                "Usuario seleccionado: "
                    + grafo.getNombreCiudad(estado.getCiudadSeleccionada())
            );
        }
        imprimirRutaYDistancia(
            "Recomendacion",
            grafo,
            resultado.getRutaHasta(RECLUTADORA_TECH),
            resultado.getDistanciaHasta(RECLUTADORA_TECH)
        );
    }

    /**
     * Imprime mejoras, matriz de distancias y promedio entre pares conectados.
     *
     * @param grafo red profesional que aporta los nombres
     * @param resultado resultado de Floyd-Warshall
     */
    private static void imprimirAnalisisFloydWarshall(
        Grafo grafo, ResultadoFloydWarshall resultado
    ) {
        System.out.println("\nFloyd-Warshall: matriz de fricciones minimas");
        imprimirMatrizFloyd(grafo, resultado);
        imprimirFriccionPromedio(grafo, resultado);
    }

    /**
     * Imprime la matriz final de fricciones minimas entre usuarios.
     *
     * @param grafo red que aporta los nombres
     * @param resultado resultado con las distancias calculadas
     */
    private static void imprimirMatrizFloyd(
        Grafo grafo, ResultadoFloydWarshall resultado
    ) {
        System.out.printf("%-38s", "");
        for (int usuario = 0; usuario < grafo.getCantidadCiudades(); usuario++) {
            System.out.printf("%-8d", usuario);
        }
        System.out.println();
        for (int origen = 0; origen < grafo.getCantidadCiudades(); origen++) {
            System.out.printf("%-38s", grafo.getNombreCiudad(origen));
            for (int destino = 0; destino < grafo.getCantidadCiudades(); destino++) {
                System.out.printf(
                    "%-8s",
                    formatearCosto(resultado.getDistancia(origen, destino))
                );
            }
            System.out.println();
        }
    }

    /**
     * Calcula el promedio sobre pares distintos con ruta entre ellos.
     *
     * @param grafo red profesional analizada
     * @param resultado resultado de Floyd-Warshall
     */
    private static void imprimirFriccionPromedio(
        Grafo grafo, ResultadoFloydWarshall resultado
    ) {
        long suma = 0;
        int paresConectados = 0;
        for (int origen = 0; origen < grafo.getCantidadCiudades(); origen++) {
            for (int destino = origen + 1; destino < grafo.getCantidadCiudades(); destino++) {
                int distancia = resultado.getDistancia(origen, destino);
                if (distancia != Grafo.INFINITO) {
                    suma += distancia;
                    paresConectados++;
                }
            }
        }
        System.out.printf(
            "Friccion promedio entre pares conectados: %.2f (%d pares)%n",
            (double) suma / paresConectados,
            paresConectados
        );
    }

    /**
     * Imprime una ruta y su friccion acumulada, o informa que no existe.
     *
     * @param titulo etiqueta de la ruta
     * @param grafo red que aporta los nombres
     * @param ruta indices de usuarios que forman el recorrido
     * @param distancia friccion total del recorrido
     */
    private static void imprimirRutaYDistancia(
        String titulo, Grafo grafo, List<Integer> ruta, int distancia
    ) {
        if (ruta.isEmpty() || distancia == Grafo.INFINITO) {
            System.out.println(titulo + ": no existe una ruta entre los usuarios.");
            return;
        }
        System.out.println(titulo + ": " + formatearUsuarios(grafo, ruta));
        System.out.println("Friccion acumulada: " + distancia);
    }

    /**
     * Convierte una lista de indices en una cadena legible de perfiles.
     *
     * @param grafo red que aporta los nombres
     * @param usuarios indices que se formatean
     * @return perfiles separados por flechas
     */
    private static String formatearUsuarios(Grafo grafo, List<Integer> usuarios) {
        StringBuilder texto = new StringBuilder();
        for (int i = 0; i < usuarios.size(); i++) {
            if (i > 0) {
                texto.append(" -> ");
            }
            texto.append(grafo.getNombreCiudad(usuarios.get(i)));
        }
        return texto.length() == 0 ? "(ninguno)" : texto.toString();
    }

    /**
     * Convierte el valor infinito del grafo a una etiqueta legible.
     *
     * @param costo friccion que se desea presentar
     * @return "INF" si no existe ruta; de lo contrario, la friccion
     */
    private static String formatearCosto(int costo) {
        return costo == Grafo.INFINITO ? "INF" : Integer.toString(costo);
    }
}
