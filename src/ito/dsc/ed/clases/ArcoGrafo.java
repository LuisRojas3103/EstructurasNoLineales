package ito.dsc.ed.clases;

import java.util.Objects;

public class ArcoGrafo<K> {
	
	private K item;
	
	public ArcoGrafo(K item) {
		this.item=item;
	}

	public K getItem() {
		return item;
	}

	public void setItem(K item) {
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
		ArcoGrafo<?> other = (ArcoGrafo<?>) obj;
		return Objects.equals(item, other.item);
	}

	@Override
	public String toString() {
		return "ArcoGrafo [item=" + item + "]";
	}
	

	
}
