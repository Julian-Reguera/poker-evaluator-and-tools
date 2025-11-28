package model.ranges;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import model.Card;

public class TextRange implements PokerRange{
	//Los rangos se componen
	private Set<String> aperturas;
	private static final Map<Character, Integer> RANK_VALUES = new HashMap<>();
	private static final Map<Integer, Character> VALUES_RANK = new HashMap<>();
	
	static {
		inicializarMaps(RANK_VALUES,VALUES_RANK);
    }
	
	public TextRange(String rangoEscrito) {
		aperturas = new HashSet<>();
		rangoEscrito = rangoEscrito.replace(" ", "");
		
		String[] parts = rangoEscrito.split(",");
		 
        for (String p : parts) {
            if (!p.isEmpty()) {
                incluirCombo(p);
            }
        }
	}
	
	public boolean contiene(Card card1, Card card2) {
		char suit = 'o';
		boolean res = false;
		
		if(card1.getValue() == 1) card1 = new Card(14,card1.getSuit());
		if(card2.getValue() == 1) card2 = new Card(14,card2.getSuit());
		
		if(card1.compareTo(card2) < 0) {
			Card buf = card1;
			card1 = card2;
			card2 = buf;
		}
		
		if(card1.getSuit() == card2.getSuit()) {
			suit = 's';
		}
		
		if(card1.getValue() == card2.getValue()) {
			String text = "" + VALUES_RANK.get(card1.getValue()) + VALUES_RANK.get(card2.getValue());
			res = aperturas.contains(text);
		}
		else {
			String text = "" + VALUES_RANK.get(card1.getValue()) + VALUES_RANK.get(card2.getValue()) + suit;
			res = aperturas.contains(text);
		}
		
		return res;
	}
	
	public List<String> getAllAperturas(){
		return new ArrayList<>(aperturas);
	}
	
	private void incluirCombo(String combo) {
		try {
			if(combo.contains("-"))
				incluirComboRange(combo);
			else {
				if(combo.charAt(0) == combo.charAt(1))
					incluirPareja(combo);
				else 
					incluirComboSimple(combo);
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	private void incluirComboRange(String combo) {
		if(!combo.contains("-"))
			throw new IllegalArgumentException("No se puede añadir como un comboRange si no contiene -");
		
		String[] partes = combo.split("-");
		
		if(partes.length != 2)
			throw new IllegalArgumentException("numero inconsistente de -");
		
		if(!RANK_VALUES.containsKey(partes[0].charAt(0)) || !RANK_VALUES.containsKey(partes[0].charAt(1)))
			throw new IllegalArgumentException("Los valores de las cartas no son validos: " + combo);
		
		if(!RANK_VALUES.containsKey(partes[1].charAt(0)) || !RANK_VALUES.containsKey(partes[1].charAt(1)))
			throw new IllegalArgumentException("Los valores de las cartas no son validos: " + combo);
		
		if(RANK_VALUES.get(partes[0].charAt(0)) < RANK_VALUES.get(partes[0].charAt(1)))
			partes[0] = "" + partes[0].charAt(1) + partes[0].charAt(0) + partes[0].substring(2);
		
		if(RANK_VALUES.get(partes[1].charAt(0)) < RANK_VALUES.get(partes[1].charAt(1)))
			partes[1] = "" + partes[1].charAt(1) + partes[1].charAt(0) + partes[1].substring(2);
		
		if(partes[0].charAt(0) == partes[0].charAt(1) && partes[1].charAt(0) == partes[1].charAt(1)) {
			if(RANK_VALUES.get(partes[0].charAt(0)) < RANK_VALUES.get(partes[1].charAt(0))) {
				String buf = partes[0];
				partes[0] = partes[1];
				partes[1] = buf;
			}
			
			for(int i = RANK_VALUES.get(partes[1].charAt(0)); i<= RANK_VALUES.get(partes[0].charAt(0)); i++) {
				char letra = VALUES_RANK.get(i);
				aperturas.add("" + letra + letra);
			}
		}
		else {
			if(partes[0].charAt(0) != partes[1].charAt(0))
				throw new IllegalArgumentException("combo de rango invalido, la carta alta de ambas partes debe ser igual: " + combo);
			
			if(partes[0].charAt(2) != 's' && partes[0].charAt(2) != 'o')
				throw new IllegalArgumentException("Combo de rango invalido, la primera parte del combo debe incluir si es suited o no:" + combo);
			
			char suit = partes[0].charAt(2);
			char first = partes[0].charAt(0);
			
			if(RANK_VALUES.get(partes[0].charAt(1)) < RANK_VALUES.get(partes[1].charAt(1))) {
				String buf = partes[0];
				partes[0] = partes[1];
				partes[1] = buf;
			}
			
			for(int i = RANK_VALUES.get(partes[1].charAt(1)); i<= RANK_VALUES.get(partes[0].charAt(1)); i++) {
				char letra = VALUES_RANK.get(i);
				if(letra == first) 
					aperturas.add("" + first + letra);
				else
					aperturas.add("" + first + letra + suit);
			}
		}
		
	}
	
	private void incluirComboSimple(String combo) {
		try {
			if(combo.length() > 4)
				throw new IllegalArgumentException("Uno de los combos de rango no tiene un formato correcto: " + combo);
			
			if(combo.length() >= 3 && (combo.charAt(2) != 'o' && combo.charAt(2) != 's' && combo.charAt(2) != '+'))
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(combo.length() == 4 && combo.charAt(3) != '+')
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(combo.length() == 4 && combo.charAt(3) == combo.charAt(2))
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(!RANK_VALUES.containsKey(combo.charAt(0)) || !RANK_VALUES.containsKey(combo.charAt(1)))
				throw new IllegalArgumentException("Los valores de las cartas no son validos: " + combo);
			
			if(RANK_VALUES.get(combo.charAt(0)) < RANK_VALUES.get(combo.charAt(1)))
				combo = "" + combo.charAt(1) + combo.charAt(0) + combo.substring(2);
			
			if(!combo.contains("o") && !combo.contains("s")) {
				incluirComboSimple(combo.substring(0, 2) + "s" + combo.substring(2));
				incluirComboSimple(combo.substring(0, 2) + "o" + combo.substring(2));
			}
			else {
				char suit = combo.charAt(2);
				
				if(combo.contains("+")) {
					for(int i = RANK_VALUES.get(combo.charAt(1)); i<= RANK_VALUES.get(combo.charAt(0)); i++) {
						char letra = VALUES_RANK.get(i);
						if(combo.charAt(0) == letra) 
							aperturas.add("" + letra + letra);
						else
							aperturas.add("" + combo.charAt(0) + letra + suit);
						
					}
				}
				else {
					aperturas.add("" + combo.charAt(0) + combo.charAt(1) + suit);
				}
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	private void incluirPareja(String combo) {
		try {
			if(combo.charAt(0) != combo.charAt(1))
				throw new IllegalArgumentException("Se está intentando tratar como pareja un combo que no lo es: " + combo);
			
			if(combo.length() > 4)
				throw new IllegalArgumentException("Uno de los combos de rango no tiene un formato correcto: " + combo);
			
			if(combo.length() >= 3 && (combo.charAt(2) != 'o' && combo.charAt(2) != 's' && combo.charAt(2) != '+'))
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(combo.length() == 4 && combo.charAt(3) != '+')
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(combo.length() == 4 && combo.charAt(3) == combo.charAt(2))
				throw new IllegalArgumentException("Uno de los combos introducidos no es correcto");
			
			if(!RANK_VALUES.containsKey(combo.charAt(0)) || !RANK_VALUES.containsKey(combo.charAt(1)))
				throw new IllegalArgumentException("Los valores de las cartas no son validos: " + combo);
			
			if(combo.contains("+")) {
				for(int i = RANK_VALUES.get(combo.charAt(0)); i<= 14; i++) {
					char letra = VALUES_RANK.get(i);
					aperturas.add("" + letra + letra);
				}
			}
			else {
				aperturas.add(combo);
			}
		}
		catch(Exception e) {
			e.printStackTrace();
		}
	}
	
	private static void inicializarMaps(Map<Character, Integer> charToInt,  Map<Integer, Character> intToChar) {
		charToInt.put('A', 14);
		charToInt.put('K', 13);
		charToInt.put('Q', 12);
		charToInt.put('J', 11);
		charToInt.put('T', 10);
		charToInt.put('9', 9);
        charToInt.put('8', 8);
        charToInt.put('7', 7);
        charToInt.put('6', 6);
        charToInt.put('5', 5);
        charToInt.put('4', 4);
        charToInt.put('3', 3);
        charToInt.put('2', 2);
        
        intToChar.put(14, 'A');
        intToChar.put(13, 'K');
        intToChar.put(12, 'Q');
        intToChar.put(11, 'J');
        intToChar.put(10, 'T');
        intToChar.put(9, '9');
        intToChar.put(8, '8');
        intToChar.put(7, '7');
        intToChar.put(6, '6');
        intToChar.put(5, '5');
        intToChar.put(4, '4');
        intToChar.put(3, '3');
        intToChar.put(2, '2');
        intToChar.put(1, 'A');
	}
}