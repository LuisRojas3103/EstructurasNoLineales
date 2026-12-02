package ito.dsc.ed.clases;

import java.util.LinkedList;
import java.util.List;

import ito.dsc.ed.interfaces.Arbol;

/**
 * Arbol binario de busqueda implementado sobre un arreglo.
 * Cada NodoArreglo guarda los indices (dentro del arreglo) de sus hijos;
 * -1 indica que no tiene hijo.
 */
public class ArbolBinario<T extends Comparable<T>> implements Arbol<T> {

	private NodoArreglo<T> items[];
	private int size;
	private int raiz; // indice de la raiz (-1 si el arbol esta vacio)

	@SuppressWarnings({"unchecked", "rawtypes"})
	public ArbolBinario(int size) {
		// Se crea un arreglo de NodoArreglo; un "new Object[]" no se puede convertir
		// a NodoArreglo[] y lanzaria ClassCastException.
		items = (NodoArreglo<T>[]) new NodoArreglo[size];
		this.size = 0;
		this.raiz = -1;
	}

	/**
	 * Busca (de forma iterativa) el padre donde se debe insertar el item.
	 * Regresa -1 si el item ya existe.
	 */
	@SuppressWarnings("unused")
	private int seLocaliza(T item) {
		int i = raiz;
		while (true) {
			if (items[i].getItem().equals(item))
				return -1;
			if (item.compareTo(items[i].getItem()) < 0) {
				if (items[i].getIzq() == -1)
					return i;
				i = items[i].getIzq();
			} else {
				if (items[i].getDer() == -1)
					return i;
				i = items[i].getDer();
			}
		}
	}

	/**
	 * Busca (de forma recursiva) el padre donde se debe insertar el item.
	 * Regresa -1 si el item ya existe.
	 */
	private int seLocaliza(int i, T item) {
		if (items[i].getItem().equals(item))
			return -1;
		if (item.compareTo(items[i].getItem()) < 0) {
			if (items[i].getIzq() == -1)
				return i;
			return seLocaliza(items[i].getIzq(), item);
		} else if (items[i].getDer() == -1)
			return i;
		return seLocaliza(items[i].getDer(), item);
	}

	@Override
	public boolean add(T item) {
		if (item == null || size == items.length)
			return false;
		if (size == 0) { // Verifica si el arbol esta vacio
			items[size] = new NodoArreglo<T>(item);
			raiz = size;
			size++;
			return true;
		}
		int padre;
		if ((padre = seLocaliza(raiz, item)) != -1) {
			items[size] = new NodoArreglo<T>(item);
			size++;
			if (items[padre].getItem().compareTo(item) > 0)
				items[padre].setIzq(size - 1);
			else
				items[padre].setDer(size - 1);
			return true;
		}
		return false;
	}

	/** Regresa el indice del nodo que contiene el item, o -1 si no existe. */
	private int indiceDe(T item) {
		int i = raiz;
		while (i != -1) {
			int cmp = item.compareTo(items[i].getItem());
			if (cmp == 0)
				return i;
			i = cmp < 0 ? items[i].getIzq() : items[i].getDer();
		}
		return -1;
	}

	@Override
	public boolean search(T item) {
		if (item == null)
			return false;
		return indiceDe(item) != -1;
	}

	/** Baja por la derecha hasta el ultimo nodo (el mayor del subarbol). */
	private int bajarDerecha(int i) {
		while (items[i].getDer() != -1)
			i = items[i].getDer();
		return i;
	}

	/**
	 * Quita el nodo i del arbol y regresa el indice del subarbol que lo reemplaza:
	 * el subarbol derecho se cuelga del mayor del subarbol izquierdo
	 * (misma estrategia que ArbolEnlazado.promueveIzq).
	 */
	private int promueveIzq(int i) {
		if (items[i].getIzq() == -1)
			return items[i].getDer();
		items[bajarDerecha(items[i].getIzq())].setDer(items[i].getDer());
		return items[i].getIzq();
	}

	@Override
	public boolean remove(T item) {
		if (item == null || size == 0)
			return false;

		// Localiza el nodo y su padre
		int padre = -1;
		int i = raiz;
		while (i != -1 && !item.equals(items[i].getItem())) {
			padre = i;
			i = item.compareTo(items[i].getItem()) < 0 ? items[i].getIzq() : items[i].getDer();
		}
		if (i == -1)
			return false;

		// Desconecta el nodo del arbol
		int reemplazo = promueveIzq(i);
		if (padre == -1)
			raiz = reemplazo;
		else if (items[padre].getIzq() == i)
			items[padre].setIzq(reemplazo);
		else
			items[padre].setDer(reemplazo);

		// Compacta el arreglo: el ultimo nodo ocupa el hueco que quedo en i
		int ultimo = size - 1;
		if (i != ultimo) {
			items[i] = items[ultimo];
			for (int k = 0; k < ultimo; k++) {
				if (items[k].getIzq() == ultimo)
					items[k].setIzq(i);
				if (items[k].getDer() == ultimo)
					items[k].setDer(i);
			}
			if (raiz == ultimo)
				raiz = i;
		}
		items[ultimo] = null;
		size--;
		if (size == 0)
			raiz = -1;
		return true;
	}

	@Override
	public int numeroDeHojas() {
		return numeroDeHojas(raiz);
	}

	private int numeroDeHojas(int i) {
		if (i == -1)
			return 0;
		if (items[i].getIzq() == -1 && items[i].getDer() == -1)
			return 1;
		return numeroDeHojas(items[i].getIzq()) + numeroDeHojas(items[i].getDer());
	}

	@Override
	public int altura() {
		return altura(raiz);
	}

	private int altura(int i) {
		if (i == -1)
			return 0;
		return Math.max(altura(items[i].getIzq()), altura(items[i].getDer())) + 1;
	}

	@Override
	public List<T> preorden() {
		List<T> l = new LinkedList<T>();
		preorden(raiz, l);
		return l;
	}

	private void preorden(int i, List<T> l) {
		if (i == -1)
			return;
		l.add(items[i].getItem());
		preorden(items[i].getIzq(), l);
		preorden(items[i].getDer(), l);
	}

	@Override
	public List<T> inorden() {
		List<T> l = new LinkedList<T>();
		inorden(raiz, l);
		return l;
	}

	private void inorden(int i, List<T> l) {
		if (i == -1)
			return;
		inorden(items[i].getIzq(), l);
		l.add(items[i].getItem());
		inorden(items[i].getDer(), l);
	}

	@Override
	public List<T> postorden() {
		List<T> l = new LinkedList<T>();
		postorden(raiz, l);
		return l;
	}

	private void postorden(int i, List<T> l) {
		if (i == -1)
			return;
		postorden(items[i].getIzq(), l);
		postorden(items[i].getDer(), l);
		l.add(items[i].getItem());
	}

	public int size() {
		return size;
	}

	public boolean isEmpty() {
		return size == 0;
	}

}
