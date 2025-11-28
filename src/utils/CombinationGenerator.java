package utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

public class CombinationGenerator<T> implements Iterable<List<T>>{
	private Deque<Integer> incluidos = new ArrayDeque<>() ;
	private Deque<T> combinacion = new ArrayDeque<>();
	private List<T> elementos;
	private List<T> siguiente;
	private int longitud;
	
	public CombinationGenerator(List<T> elementos, int longitud) {
		this.elementos = elementos;
		this.longitud = longitud;
		
		for(int i = 1; i <= longitud;i++) {
		 incluidos.addLast(elementos.size()-i);
		 combinacion.addLast(elementos.get(elementos.size()-i));
		}
		
		siguiente = new ArrayList<>(combinacion);
	}
	
	private List<T> siguienteCombinacion() {

		if(incluidos.isEmpty()) {
			return null;
		}
		if(incluidos.getLast() == 0 || incluidos.getLast()-1 < longitud-incluidos.size()) {
			incluidos.removeLast();
			combinacion.removeLast();
			return siguienteCombinacion();
		}
		else {
			int aux = incluidos.getLast()-1;
			
			incluidos.removeLast();
			combinacion.removeLast();
			
			while(incluidos.size() != longitud) {
				incluidos.addLast(aux);
				combinacion.addLast(elementos.get(aux));
				aux--;
			}
			
			return new ArrayList<>(combinacion);
		}
	}
	
	@Override
    public Iterator<List<T>> iterator() {
        // Creamos una nueva instancia de generator para no modificar el original
        return new Iterator<>() {
            @Override
            public boolean hasNext() {
                return siguiente != null;
            }

            @Override
            public List<T> next() {
                if (siguiente == null)
                    throw new NoSuchElementException();
                
                List<T> actual = siguiente;
                siguiente = siguienteCombinacion();
                
                return actual;
            }
        };
    }
}