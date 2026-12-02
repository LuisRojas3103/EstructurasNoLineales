package ito.dsc.ed.clases;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedList;

import ito.dsc.ed.interfaces.Arbol;

public class ArbolEnlazado<T extends Comparable<T>> implements Arbol<T> {

	private NodoEnlazado<T> raiz;
	
	
	public ArbolEnlazado() {
		raiz=null;
	}
	
	private NodoEnlazado<T> getPadre(NodoEnlazado<T> r, T item){
		if(item.equals(r.getItem()))
			return null;
		if(item.compareTo(r.getItem())<0)
			if(r.getIzq()==null)
				return r;
			else 
				return getPadre(r.getIzq(),item);
		else if(r.getDer()==null)
			     return r;
		else return getPadre(r.getDer(),item);
	}

	@Override
	public boolean add(T item) {
		if(item==null)
			return false;
		if(raiz==null) {
			raiz=new NodoEnlazado<T>(item);
			return true;
		}
		NodoEnlazado<T> padre;
		if((padre=getPadre(raiz,item))!=null) {
			if(item.compareTo(padre.getItem())<0)
				padre.setIzq(new NodoEnlazado<T>(item));
			else
				padre.setDer(new NodoEnlazado<T>(item));
		}
		return padre!=null;
	}

	@Override
	public boolean search(T item) {
		if(item==null)
			return false;
		return search(raiz,item);
	}

	private boolean search(NodoEnlazado<T> r, T item) {
		if(r==null)
			return false;
		int cmp=item.compareTo(r.getItem());
		if(cmp==0)
			return true;
		if(cmp<0)
			return search(r.getIzq(),item);
		return search(r.getDer(),item);
	}
 
	private NodoEnlazado<T> getPadre(NodoEnlazado<T> padre,
			                         NodoEnlazado<T> r,
			                         T item){
		if(r==null)
			return null;
		if(item.equals(r.getItem()))
			return padre;
		if(item.compareTo(r.getItem())<0)
			return getPadre(r,r.getIzq(),item);
		return getPadre(r,r.getDer(),item);
	}
	
	private NodoEnlazado<T> bajarDerecha(NodoEnlazado<T> r){
		if(r.getDer()==null)
			return r;
		return bajarDerecha(r.getDer());
	}
	
	private NodoEnlazado<T> promueveIzq(NodoEnlazado<T> r){
		if(r.getIzq()==null)
			return r.getDer();
		bajarDerecha(r.getIzq()).setDer(r.getDer());
		return r.getIzq();
	}
	@Override
	public boolean remove(T item) {
		if(raiz==null || item==null)
			return false;
		if(item.equals(raiz.getItem()))
			raiz=promueveIzq(raiz);
		else {
			NodoEnlazado<T> padre=getPadre(null,raiz,item);
			if(padre==null)
				return false;
			if(padre.getIzq()!=null && item.equals(padre.getIzq().getItem()))
				padre.setIzq(promueveIzq(padre.getIzq()));
			else
				padre.setDer(promueveIzq(padre.getDer()));
		}
		return true;
	}

	@Override
	public int numeroDeHojas() {
		return numeroDeHojas(raiz);
	}
	
	private int numeroDeHojas(NodoEnlazado<T> r) {
		if(r==null)
			return 0;
		if(esHoja(r))
			return 1;
		return numeroDeHojas(r.getIzq())+numeroDeHojas(r.getDer());
	}
	
	private boolean esHoja(NodoEnlazado<T> r) {
		return r.getIzq()==null && r.getDer()==null;
	}

	@Override
	public int altura() {
		return altura(raiz);
	}
	
	private int altura(NodoEnlazado<T> r) {
		if(r==null)
			return 0;
		int alturaIzq=altura(r.getIzq());
		int alturaDer=altura(r.getDer());
		return alturaIzq>alturaDer?alturaIzq+1:alturaDer+1;
	}
	
	// Factor de equilibrio: altura(der) - altura(izq)
	private int alturaRotacion(NodoEnlazado<T> r) {
		if(r==null)
			return 0;
		return altura(r.getDer())-altura(r.getIzq());
	}
	
	 

	@Override
	public List<T> preorden() {
		LinkedList<T> l= new LinkedList<T>();
		return preorden(raiz,l);
	}
	
	private List<T>preorden(NodoEnlazado<T> r,List<T> l){
		if(r==null)
		   return l;
	    l.add(r.getItem());
	    l=preorden(r.getIzq(),l);
	    return preorden(r.getDer(),l);
	}

	@Override
	public List<T> inorden() {
		List<T> l= new LinkedList<T>();
		return inorden(raiz,l);
	}
	
	private List<T> inorden(NodoEnlazado<T> r,List<T> l){
		if(r==null)
		    return l;
		l=inorden(r.getIzq(),l);
		l.add(r.getItem());
		return inorden(r.getDer(),l);
	}

	@Override
	public List<T> postorden() {
		List<T> l= new LinkedList<T>();
		return postorden(raiz,l);
	}
	
	private List<T>postorden(NodoEnlazado<T> r,List<T>l){
		if(r==null)
		    return l;
		l=postorden(r.getIzq(),l);
		l=postorden(r.getDer(),l);
		l.add(r.getItem());
		return l;
	}
	
	private NodoEnlazado<T> rsi(NodoEnlazado<T> r){
		NodoEnlazado<T> hijoDer=r.getDer();
		r.setDer(hijoDer.getIzq());
		hijoDer.setIzq(r);
		return hijoDer;
	}
	
	private NodoEnlazado<T> rsd(NodoEnlazado<T> r){
		NodoEnlazado<T> hijoIzq=r.getIzq();
		r.setIzq(hijoIzq.getDer());
		hijoIzq.setDer(r);
		return hijoIzq;
	}
	
	private NodoEnlazado<T> rdi(NodoEnlazado<T> r){
		NodoEnlazado<T> hijoIzq=r.getIzq();
		NodoEnlazado<T> nietoDerIzq=hijoIzq.getDer();
		hijoIzq.setDer(nietoDerIzq.getIzq());
		nietoDerIzq.setIzq(hijoIzq);
		r.setIzq(nietoDerIzq.getDer());
		nietoDerIzq.setDer(r);
		return nietoDerIzq;
	}
	
	private NodoEnlazado<T> rdd(NodoEnlazado<T> r){
		NodoEnlazado<T> hijoDer=r.getDer();
		NodoEnlazado<T> nietoIzqDer=hijoDer.getIzq();
		hijoDer.setIzq(nietoIzqDer.getDer());
		nietoIzqDer.setDer(hijoDer);
		r.setDer(nietoIzqDer.getIzq());
		nietoIzqDer.setIzq(r);
		return nietoIzqDer;
	}
	
	// Aplica (si hace falta) la rotacion correspondiente sobre el nodo r
	// y regresa la nueva raiz de ese subarbol.
	private NodoEnlazado<T> rotacion(NodoEnlazado<T> r) {
		if(r==null)
			return null;
		int altura=alturaRotacion(r);
		if(altura>1 && alturaRotacion(r.getDer())>=0)
			return rsi(r);
		if(altura<-1 && alturaRotacion(r.getIzq())<=0)
			return rsd(r);
		if(altura<-1 && alturaRotacion(r.getIzq())>0)
			return rdi(r);
		if(altura>1 && alturaRotacion(r.getDer())<0)
			return rdd(r);
		return r;
	}

	// Rota unicamente en la raiz
	public void rotacion() {
		raiz=rotacion(raiz);
	}

	// Equilibra todo el arbol: toma los elementos en inorden (ya ordenados)
	// y lo reconstruye colocando siempre el elemento de en medio como raiz.
	public void balancear() {
		List<T> ordenados=new ArrayList<T>(inorden());
		raiz=construir(ordenados,0,ordenados.size()-1);
	}

	private NodoEnlazado<T> construir(List<T> l,int ini,int fin){
		if(ini>fin)
			return null;
		int medio=(ini+fin)/2;
		NodoEnlazado<T> r=new NodoEnlazado<T>(l.get(medio));
		r.setIzq(construir(l,ini,medio-1));
		r.setDer(construir(l,medio+1,fin));
		return r;
	}

	public boolean estaBalanceado() {
		return estaBalanceado(raiz);
	}

	private boolean estaBalanceado(NodoEnlazado<T> r) {
		if(r==null)
			return true;
		return Math.abs(alturaRotacion(r))<=1
				&& estaBalanceado(r.getIzq())
				&& estaBalanceado(r.getDer());
	}

	public boolean isEmpty() {
		return raiz==null;
	}

}
