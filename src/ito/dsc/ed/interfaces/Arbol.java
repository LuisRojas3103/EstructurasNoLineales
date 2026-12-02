package ito.dsc.ed.interfaces;
import java.util.List;

public interface Arbol<T> {
	
	public boolean add(T item);
	public boolean search(T item);
	public boolean remove(T item);
	public int numeroDeHojas();
	public int altura();
	public List<T> preorden();
	public List<T> inorden();
	public List<T> postorden();

}
