package ito.dsc.ed.interfaces;
import ito.dsc.ed.clases.NodoGrafo;
import ito.dsc.ed.clases.ArcoGrafo;

public interface Grafo<T,K> {
	
	public boolean addNodo(T item);
	public boolean addArco(NodoGrafo<T> origen, NodoGrafo<T> destino, K item);
	public NodoGrafo<T> removeNodo(T item);
	public ArcoGrafo<K> removeArco(NodoGrafo<T> origen, NodoGrafo<T> destino);
	public boolean updateNodo(T item1,T item2);
	public boolean updateArco(K item1,K item2);
	public boolean hayConexion(T item1,T item2);

}
