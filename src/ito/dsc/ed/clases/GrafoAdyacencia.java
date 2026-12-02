package ito.dsc.ed.clases;

import ito.dsc.ed.interfaces.Grafo;
import java.util.ArrayList;

/**
 * Grafo dirigido y ponderado representado con una matriz de adyacencia.
 * matriz[i][j] guarda el ArcoGrafo que va del nodo i al nodo j (o null si no hay arco).
 */
public class GrafoAdyacencia<T,K> implements Grafo<T, K> {

	private Object matriz[][];
	private ArrayList<NodoGrafo<T>> lista;
	private int size; // indice del ultimo nodo (-1 si el grafo esta vacio)

	public GrafoAdyacencia(int size) {
		Object[][] tmp=new Object[size][size];
		matriz= tmp ;
		lista= new ArrayList<NodoGrafo<T>>();
		this.size=-1;
	}

	private boolean contains(T item) {
		return existe(item)!=-1;
	}

	@Override
	public boolean addNodo(T item) {
		if(item==null || this.contains(item) || size==matriz.length-1)
		   return false;
		lista.add(new NodoGrafo<T>(item));
		size++;
		return true;
	}

	private int existe(NodoGrafo<T> nodo) {
		if(nodo==null)
			return -1;
		int pos=-1;
		for(int i=0;i<lista.size();i++)
			if(nodo.equals(lista.get(i))) {
				pos=i;
				break;
			}
		return pos;
	}

	@Override
	public boolean addArco(NodoGrafo<T> origen, NodoGrafo<T> destino, K item) {
		int i,j;
		boolean band=false;
		i=existe(origen);
		j=existe(destino);
		if(i!=-1 && j!=-1) {
			matriz[i][j]= new ArcoGrafo<K>(item);
			band=true;
		}
		return band;
	}

	private int existe(T item) {
		if(item==null)
			return -1;
		int pos=-1;
		for(int i=0;i<lista.size();i++)
			if(item.equals(lista.get(i).getItem())) {
				pos=i;
				break;
			}
		return pos;
	}

	/**
	 * Elimina el renglon y la columna i de la matriz recorriendo
	 * una posicion hacia arriba / izquierda los que estan despues.
	 * La ultima fila y columna ocupadas quedan en null.
	 */
	private void desplaza(int i) {
		for(int k=i;k<this.size;k++)
			for(int j=0;j<=this.size;j++)
			  matriz[k][j]=matriz[k+1][j];
		for(int k=i;k<this.size;k++)
			for(int j=0;j<=this.size;j++)
			   matriz[j][k]=matriz[j][k+1];
		for(int k=0;k<=this.size;k++) {
			matriz[this.size][k]=null;
			matriz[k][this.size]=null;
		}
	}

	@Override
	public NodoGrafo<T> removeNodo(T item) {
		int i=existe(item);
		NodoGrafo<T> res=null;
		if(i!=-1) {
			res=lista.remove(i);
			desplaza(i);
			this.size--;
		}
		return res;
	}

	@SuppressWarnings("unchecked")
	@Override
	public ArcoGrafo<K> removeArco(NodoGrafo<T> origen, NodoGrafo<T> destino) {
		ArcoGrafo<K> resultado=null;
		int y=existe(origen);
		int x=existe(destino);
		if(x!=-1 && y!=-1) {
		      resultado=(ArcoGrafo<K>)matriz[y][x];
		      matriz[y][x]=null;
		}
		return resultado;
	}

	@Override
	public boolean updateNodo(T item1, T item2) {
		int i;
		// No se permite que el nuevo valor duplique a otro nodo
		if(item2==null || (contains(item2) && !item2.equals(item1)))
			return false;
		if((i=existe(item1))!=-1) {
			lista.get(i).setItem(item2);
			return true;
		}
		return false;
	}

	/** Cambia el valor del primer arco que tenga item1 por item2. */
	@SuppressWarnings("unchecked")
	@Override
	public boolean updateArco(K item1, K item2) {
		for(int y=0;y<=this.size;y++)
			for(int x=0;x<=this.size;x++) {
				ArcoGrafo<K> arco=(ArcoGrafo<K>)matriz[y][x];
				if(arco!=null && java.util.Objects.equals(item1,arco.getItem())) {
					arco.setItem(item2);
					return true;
				}
			}
		return false;
	}

	/** Regresa true si existe un arco en cualquier sentido entre item1 e item2. */
	@Override
	public boolean hayConexion(T item1, T item2) {
		int x=existe(item1);
		int y=existe(item2);
		if(x!=-1 && y!=-1) {
			if(matriz[x][y]!=null || matriz[y][x]!=null)
				return true;
		}
		return false;
	}

	public NodoGrafo<T> getNodoGrafo(int i){
		if(i>=0 && i<this.lista.size())
			return lista.get(i);
		return null;
	}

	public NodoGrafo<T> getNodoGrafo(T item){
		return getNodoGrafo(existe(item));
	}

	@SuppressWarnings("unchecked")
	public ArcoGrafo<K> getArco(NodoGrafo<T> origen, NodoGrafo<T> destino){
		int y=existe(origen);
		int x=existe(destino);
		if(x!=-1 && y!=-1)
			return (ArcoGrafo<K>)matriz[y][x];
		return null;
	}

	public int numeroNodos() {
		return this.size+1;
	}

	public boolean isEmpty() {
		return this.size==-1;
	}

	/** Imprime la matriz de adyacencia (un "-" indica que no hay arco). */
	@SuppressWarnings("unchecked")
	@Override
	public String toString() {
		StringBuilder sb=new StringBuilder();
		sb.append(String.format("%6s",""));
		for(NodoGrafo<T> n:lista)
			sb.append(String.format("%6s",n.getItem()));
		sb.append('\n');
		for(int y=0;y<=this.size;y++) {
			sb.append(String.format("%6s",lista.get(y).getItem()));
			for(int x=0;x<=this.size;x++) {
				ArcoGrafo<K> arco=(ArcoGrafo<K>)matriz[y][x];
				sb.append(String.format("%6s",arco==null?"-":arco.getItem()));
			}
			sb.append('\n');
		}
		return sb.toString();
	}

}
