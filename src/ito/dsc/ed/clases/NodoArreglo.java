package ito.dsc.ed.clases;

public class NodoArreglo<T extends Comparable<T>> {
	private T item;
	private int izq,der;
	
	public NodoArreglo(T item) {
		this.item=item;
		izq=der=-1;
	}

	public int getIzq() {
		return izq;
	}

	public void setIzq(int izq) {
		this.izq = izq;
	}

	public int getDer() {
		return der;
	}

	public void setDer(int der) {
		this.der = der;
	}

	public T getItem() {
		return item;
	}
	
	

}
