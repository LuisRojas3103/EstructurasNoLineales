package ito.dsc.ed.app;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import ito.dsc.ed.clases.ArbolBinario;
import ito.dsc.ed.clases.ArbolEnlazado;
import ito.dsc.ed.clases.ArcoGrafo;
import ito.dsc.ed.clases.GrafoAdyacencia;


public class App {

	static GrafoAdyacencia<String,Integer> grafo;

	public static void main(String[] args) {
		pruebaGrafo();
		pruebaArboles();
	}

	static void pruebaGrafo() {
		System.out.println("===== GRAFO DE ADYACENCIA =====");
		grafo= new GrafoAdyacencia<String,Integer>(10);

		grafo.addNodo("A");
		grafo.addNodo("B");
		grafo.addNodo("C");
		grafo.addNodo("D");
		grafo.addNodo("E");

		grafo.addArco(grafo.getNodoGrafo(0), grafo.getNodoGrafo(0), 3);
		grafo.addArco(grafo.getNodoGrafo(0), grafo.getNodoGrafo(2), 7);
		grafo.addArco(grafo.getNodoGrafo(0), grafo.getNodoGrafo(4), 8);
		grafo.addArco(grafo.getNodoGrafo(1), grafo.getNodoGrafo(2), 5);
		grafo.addArco(grafo.getNodoGrafo(2), grafo.getNodoGrafo(3), 6);
		grafo.addArco(grafo.getNodoGrafo(2), grafo.getNodoGrafo(4), 9);
		grafo.addArco(grafo.getNodoGrafo(3), grafo.getNodoGrafo(0), 5);
		grafo.addArco(grafo.getNodoGrafo(4), grafo.getNodoGrafo(1), 7);
		grafo.addArco(grafo.getNodoGrafo(4), grafo.getNodoGrafo(4), 1);

		System.out.println("Matriz inicial:");
		System.out.println(grafo);

		ArcoGrafo<Integer> a=grafo.removeArco(grafo.getNodoGrafo(2),grafo.getNodoGrafo(3));
		System.out.println("removeArco(C,D) -> "+a);
		System.out.println("hayConexion(C,D) -> "+grafo.hayConexion("C","D"));
		System.out.println("updateArco(9,90) -> "+grafo.updateArco(9,90));
		System.out.println("updateNodo(B,Z) -> "+grafo.updateNodo("B","Z"));
		System.out.println("removeNodo(E) -> "+grafo.removeNodo("E"));
		System.out.println();
		System.out.println("Matriz final:");
		System.out.println(grafo);
	}

	static void pruebaArboles() {
		List<String> nombres;
		try {
			nombres=Files.readAllLines(Path.of("texto"));
		} catch (IOException e) {
			nombres=List.of("juan","pedro","ana","luisa","sandra","ximena",
					"juana","lupe","julian","alma","petra","ulises");
		}

		System.out.println("===== ARBOL ENLAZADO =====");
		ArbolEnlazado<String> enlazado=new ArbolEnlazado<String>();
		for(String n:nombres)
			if(!n.isBlank())
				enlazado.add(n.trim());
		imprimir(enlazado.preorden(),enlazado.inorden(),enlazado.postorden(),
				enlazado.altura(),enlazado.numeroDeHojas());
		System.out.println("search(lupe) -> "+enlazado.search("lupe"));
		System.out.println("remove(pedro) -> "+enlazado.remove("pedro"));
		System.out.println("Inorden:   "+enlazado.inorden());
		System.out.println("Balanceado? "+enlazado.estaBalanceado());
		enlazado.balancear();
		System.out.println("Tras balancear -> altura "+enlazado.altura()
				+", balanceado? "+enlazado.estaBalanceado());
		System.out.println();

		System.out.println("===== ARBOL BINARIO (ARREGLO) =====");
		ArbolBinario<String> arreglo=new ArbolBinario<String>(20);
		for(String n:nombres)
			if(!n.isBlank())
				arreglo.add(n.trim());
		imprimir(arreglo.preorden(),arreglo.inorden(),arreglo.postorden(),
				arreglo.altura(),arreglo.numeroDeHojas());
		System.out.println("search(lupe) -> "+arreglo.search("lupe"));
		System.out.println("remove(juan) -> "+arreglo.remove("juan"));
		System.out.println("Inorden:   "+arreglo.inorden());
	}

	static void imprimir(List<String> pre,List<String> in,List<String> post,int altura,int hojas) {
		System.out.println("Preorden:  "+pre);
		System.out.println("Inorden:   "+in);
		System.out.println("Postorden: "+post);
		System.out.println("Altura: "+altura+"  Hojas: "+hojas);
	}

}
