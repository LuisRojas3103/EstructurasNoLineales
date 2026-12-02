package ito.dsc.ed.clases;

import java.util.Objects;

public class NodoGrafo<T> {
	
	private T item;
	
	public NodoGrafo(T item) {
		this.item=item;
	}

	public T getItem() {
		return item;
	}

	public void setItem(T item) {
		this.item = item;
	}

	@Override
	public int hashCode() {
		return Objects.hash(item);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		NodoGrafo<?> other = (NodoGrafo<?>) obj;
		return Objects.equals(item, other.item);
	}

	@Override
	public String toString() {
		return "NodoGrafo [item=" + item + "]";
	}
	
	

}
