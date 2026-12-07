import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Metro {

	protected class InfoLineaMetro {
		protected String name;
		protected String color;
		protected List<String> stops;
	}

	private HashMap<String, InfoLineaMetro> lineasMetro; //información de cada linea
	private EDTreeGraph<String, String> grafoMetro;


	public Metro(String filename) {
		lineasMetro = new HashMap<>();
		grafoMetro = new EDTreeGraph<>(false, true); //grafo no dirigido
		leerGrafo(filename);
	}

	//Lee el fichero con la información de las lineas de metro.
	//Se lee siempre en UTF-8 (en Windows con Java < 18 la codificación por defecto no lo es
	//y las tildes se leerían mal). Si el fichero no existe se lanza una excepción en lugar
	//de terminar el programa con System.exit, para que los tests puedan informar del error.
	private void leerGrafo(String nomfich) {
		Scanner inf;
		try {
			inf = new Scanner(new File(nomfich), StandardCharsets.UTF_8);
		} catch (FileNotFoundException e) {
			throw new UncheckedIOException("Error al abrir el fichero " + nomfich
					+ " (debe estar en el directorio raíz del proyecto)", e);
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		int NLineasMetro = inf.nextInt(); //numero de lineas de metro

		for (int i = 0; i < NLineasMetro; i++) {  //Para cada linea
			String lineaId = inf.next();  //linea, etiqueta arcos
			InfoLineaMetro linea = new InfoLineaMetro();
			linea.color = inf.next();
			linea.name = inf.next();
			int nparadas = inf.nextInt(); //numero de paradas de esa linea
			inf.nextLine();
			linea.stops = new ArrayList<>();
			String origen = inf.nextLine().trim().toLowerCase();
			linea.stops.add(origen);  //se añade a la información de la línea
			if (!grafoMetro.containsNode(origen))  //Se añade al grafo si no está
				grafoMetro.insertNode(origen);

			String dest;
			for (int j = 1; j < nparadas; j++) {
				dest = inf.nextLine().trim().toLowerCase();
				linea.stops.add(dest);  //se añade a las paradas de la línea
				if (!grafoMetro.containsNode(dest))
					grafoMetro.insertNode(dest);  //Se añade al grafo si no está

				grafoMetro.insertEdge(origen, dest, lineaId); //Se añade el arco al grafo
				origen = dest;
			}
			this.lineasMetro.put(lineaId, linea);
		}
		inf.close();
	}

	public void printMetro() {
		for (String linea : this.lineasMetro.keySet()) {
			InfoLineaMetro infolinea = this.lineasMetro.get(linea);
			System.out.println(linea + " " + infolinea.color + " " + infolinea.name + " estaciones: ");
			System.out.println(infolinea.stops.toString());
		}
		System.out.println("Grafo del metro: ");
		this.grafoMetro.printGraphStructure();
		System.out.println("Numero de estaciones: " + this.grafoMetro.getKeys().size());
	}


	public int getNumeroEstaciones() {
		return grafoMetro.size();
	}


	public Set<String> getEstaciones() {
		return Collections.unmodifiableSet(grafoMetro.getKeys());
	}

	public void printListaEstaciones() {
		Set<String> estaciones = getEstaciones();
		for (String estacion : estaciones)
			System.out.print(estacion + ", ");
		System.out.println();
	}

	//Devuelve la linea que conecta directamente 2 estaciones y null si no están conectadas directamente
	public String estacionesConectadas(String origen, String destino) {
		return this.grafoMetro.getEdgeWeight(origen, destino);
	}

	public Set<String> getLineasEstacion(String estacion) {
		// TO DO EJERCICIO 3
		if (estacion == null) {
			return null;
		}
		String nombre = estacion.toLowerCase();
		if (!grafoMetro.containsNode(nombre)) {
			return null;
		}
		Set<String> lineas = new TreeSet<>();
		for (Edge<String, String> arco : grafoMetro.getAdjacentArcs(nombre)) {
			lineas.add(arco.getWeight());
		}
		return lineas;
	}

	public List<String> getRecorridoLinea(String idlinea, char dir) {
		// TO DO EJERCICIO 4
		if (idlinea == null || !lineasMetro.containsKey(idlinea)) {
			return null;
		}

		List<String> paradas = new ArrayList<>(lineasMetro.get(idlinea).stops);
		if (dir == 'f') {
			return paradas;
		}

		List<String> recorrido = new ArrayList<>();
		for (int i = paradas.size() - 1; i >= 0; i--) {
			recorrido.add(paradas.get(i));
		}
		return recorrido;
	}

	public String mismaLinea(String origen, String destino) {
		// TO DO EJERCICIO 5
		Set<String> lineasOrigen = getLineasEstacion(origen);
		Set<String> lineasDestino = getLineasEstacion(destino);
		if (lineasOrigen == null || lineasDestino == null) {
			return null;
		}

		for (String linea : lineasOrigen) {
			if (lineasDestino.contains(linea)) {
				return linea;
			}
		}
		return null;
	}


	public List<Edge<String, String>> ruta(String origen, String destino) {
		// TO DO EJERCICIO 6
		if (origen == null || destino == null) {
			return null;
		}
		String orig = origen.toLowerCase();
		String dest = destino.toLowerCase();
		if (!grafoMetro.containsNode(orig) || !grafoMetro.containsNode(dest)) {
			return null;
		}

		String lineaComun = mismaLinea(orig, dest);
		if (lineaComun != null) {
			List<Edge<String, String>> res = new ArrayList<>();
			List<String> stops = lineasMetro.get(lineaComun).stops;
			int posOrigen = stops.indexOf(orig);
			int posDest = stops.indexOf(dest);
			int paso;

			if (posOrigen<= posDest){
				paso=1;
			} else {
				paso=-1;
			}
			
			for (int i = posOrigen; i != posDest; i += paso) {
				res.add(new Edge<>(stops.get(i), lineaComun));
			}
			res.add(new Edge<>(stops.get(posDest), lineaComun));
			return res;
		}

		Queue<String> cola = new LinkedList<>();
		Map<String, Edge<String, String>> padre = new HashMap<>();
		cola.add(orig);
		padre.put(orig, null);
		boolean encontrado = false;

		while (!cola.isEmpty() && !encontrado) {
			String actual = cola.poll();
			if (!actual.equals(dest)) {
				for (Edge<String, String> arco : grafoMetro.getAdjacentArcs(actual)) {
					String vecino = arco.getTarget();
					if (!padre.containsKey(vecino)) {
						padre.put(vecino, new Edge<>(actual, arco.getWeight()));
						cola.add(vecino);
					}
				}
			} else {
				encontrado = true;
			}
		}

		if (!encontrado) {
			return new ArrayList<>();
		}

		LinkedList<Edge<String, String>> ruta = new LinkedList<>();
		String nodo = dest;
		String lineaLlegada = padre.get(dest).getWeight();
		ruta.addFirst(new Edge<>(dest, lineaLlegada));

		while (!nodo.equals(orig)) {
			Edge<String, String> previo = padre.get(nodo);
			ruta.addFirst(new Edge<>(previo.getTarget(), previo.getWeight()));
			nodo = previo.getTarget();
		}
		return ruta;
	}


	public List<Edge<String, String>> rutaAlternativa(String origen, String destino, String estacionCerrada) {
		//TO DO EJERCICIO 7
		throw new UnsupportedOperationException("Ejercicio 7 (rutaAlternativa) sin implementar");
	}
}
