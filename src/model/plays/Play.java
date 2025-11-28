package model.plays;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import model.Card;

public abstract class Play implements Comparable<Play>{
	protected List<Card> _cards;
	private String _play;
	private int _value;
	
	public Play(List<Card> cartas, String play, int value) {
		this._cards = cartas;
		this._play = play;
		this._value = value;
	}
	
	public abstract int getPriority();
	
	public List<Card> get_cards(){
		return this._cards;
	}
	
	public String get_play() {
		return this._play;
	}
	
	public String get_value() {
		return parseValueConsole(this._value);
	}
	
	public abstract String toString(int version);

	@Override
	public String toString() {
		return this.toString(0);
	}
	
	@Override
	public int compareTo(Play play) {
		return this.getPriority() - play.getPriority();
	}
	
	public String stringFromCard(List<Card> cards) {
		StringBuilder sb = new StringBuilder();
		
		for(Card card : cards) {
			sb.append(card); // toString
		}
		
		return sb.toString();
	}
	
	protected String parseValueConsole(int value) {
		switch (value) {
	        case 1:  return "Ace";
	        case 2:  return "Two";
	        case 3:  return "Three";
	        case 4:  return "Four";
	        case 5:  return "Five";
	        case 6:  return "Six";
	        case 7:  return "Seven";
	        case 8:  return "Eight";
	        case 9:  return "Nine";
	        case 10: return "Ten";
	        case 11: return "Jack";
	        case 12: return "Queen";
	        case 13: return "King";
	        case 14: return "Ace";
	        default: return ""; // por poner algo
	    }
	}
	
	protected int compareExcedents(List<Card> ex1, List<Card> ex2) {
		Collections.sort(ex1, Collections.reverseOrder());
		Collections.sort(ex2, Collections.reverseOrder());
		Iterator<Card> it1 = ex1.iterator();
		Iterator<Card> it2 = ex2.iterator();
		int res = 0;
		
		while(res == 0 && it1.hasNext() && it2.hasNext()) {
			Card c1 = it1.next();
			Card c2 = it2.next();
			
			res = c1.getValue() - c2.getValue();
		}
		
		if(res == 0 && it1.hasNext()) 
			res = 1;
		else if(res == 0 && it2.hasNext())
			res = -1;
		
		return res;
	}
	
	protected int getHighCard() {
		int highCard = 0;
		
		for(Card card : this._cards) {
			if(card.getValue() > highCard) {
				highCard = card.getValue();
			}
		}
		
		return highCard;
	}
}