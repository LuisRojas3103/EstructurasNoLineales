package ito.dsc.ed.clases;

public class NodoEnlazado<T extends Comparable<T>> {
	
	private T item;
	private NodoEnlazado<T> izq,der;
	
	public NodoEnlazado(T item) {
		this.item = item;
		izq=der=null;
	}

	public NodoEnlazado<T> getIzq() {
		return izq;
	}

	public void setIzq(NodoEnlazado<T> izq) {
		this.izq = izq;
	}

	public NodoEnlazado<T> getDer() {
		return der;
	}

	public void setDer(NodoEnlazado<T> der) {
		this.der = der;
	}

	public T getItem() {
		return item;
	}
	
	
	
	

}
