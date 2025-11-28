package model.ranges;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Card;

public class ImportedRange implements PokerRange {
	private static final int NUMBER_OF_COMBINATIONS = 13 * 13;
	private Map<String, Integer> posiciones;
	private List<ComboValoration> valoraciones;
	private double percentage;
	
	private static final Map<Character, Integer> RANK_VALUES = new HashMap<>();
	private static final Map<Integer, Character> VALUES_RANK = new HashMap<>();

	public ImportedRange(InputStream inputStream, double percentage) {
		valoraciones = new ArrayList<>();
		posiciones = new HashMap<>();
		inicializarMaps(RANK_VALUES, VALUES_RANK);
		setPercentage(percentage);

		try {
			lecturaRango(inputStream);
		} catch (Exception e) {
			throw new IllegalArgumentException("Error al leer el archivo de carga del rango: ", e);
		}

		calcularPosiciones();
	}

	public void setPercentage(double percentage) {
		if (percentage < 0 || percentage > 100)
			throw new IllegalArgumentException("el pocentaje introducido no puede ser mayor que 100 ni menor que 0");

		this.percentage = percentage;
	}

	private void lecturaRango(InputStream inputStream) throws FileNotFoundException, IOException {
		try (BufferedReader br = new BufferedReader(new InputStreamReader(inputStream))) {
			String line;
			while ((line = br.readLine()) != null) {
				String[] parts = line.split(";");

				for (String textValoration : parts) {
					if (!textValoration.isEmpty()) {
						String[] valoracion = textValoration.split(",");

						if (valoracion.length != 2)
							throw new IllegalArgumentException("El formato del archivo no es valido.");

						valoraciones.add(new ComboValoration(valoracion[0], Double.parseDouble(valoracion[1])));
					}
				}
			}

			if (valoraciones.size() != NUMBER_OF_COMBINATIONS)
				throw new IllegalArgumentException("Falta información en el archivo de carga de rangos");
		}
	}

	private void calcularPosiciones() {
		Collections.sort(valoraciones, Collections.reverseOrder());

		for (int i = 0; i < valoraciones.size(); i++) {
			posiciones.put(valoraciones.get(i).getCombo(), i);
		}

		if (valoraciones.size() != NUMBER_OF_COMBINATIONS)
			throw new IllegalArgumentException("Falta información en el archivo de carga de rangos");
	}

	@Override
	public boolean contiene(Card card1, Card card2) {
		char suit = 'o';
		String text;
		
		if(card1.getValue() == 1) card1 = new Card(14,card1.getSuit());
		if(card2.getValue() == 1) card2 = new Card(14,card2.getSuit());

		if (card1.compareTo(card2) < 0) {
			Card buf = card1;
			card1 = card2;
			card2 = buf;
		}

		if (card1.getSuit() == card2.getSuit()) {
			suit = 's';
		}

		if (card1.getValue() == card2.getValue()) {
			text = "" + VALUES_RANK.get(card1.getValue()) + VALUES_RANK.get(card2.getValue());
		} else {
			text = "" + VALUES_RANK.get(card1.getValue()) + VALUES_RANK.get(card2.getValue()) + suit;
		}
		
		double pos = posiciones.get(text);
		double res = (pos / NUMBER_OF_COMBINATIONS) * 100 - percentage;

		return Math.round(res * 10000) <= 0;
	}

	private class ComboValoration implements Comparable<ComboValoration> {
		private String combo;
		private double valoration;

		public ComboValoration(String combo, double valoration) {
			this.combo = combo;
			this.valoration = valoration;
		}

		public String getCombo() {
			return combo;
		}

		@Override
		public int compareTo(ComboValoration o) {
			int res = (int) Math.round((this.valoration - o.valoration) * 10000);
			return res;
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