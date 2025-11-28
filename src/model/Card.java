package model;

import java.util.Objects;

/*
 * The Card class represents a card in the game.
 * Each card has a value and can be compared to other cards
 * based on that value.
 * */
public final class Card implements Comparable<Card>{
	private int _value; // Represents the card number
	private Suit _suit; // Represents the card symbol
	
	
	public Card(int value, Suit suit) {
		this._value = value;
		this._suit = suit;
		
	}
	
	public Card(String rank, String suit) {
		switch(rank) {
		default:
			this._value = Integer.parseInt(rank);
			break;
		case "ace":
			this._value = 1;
			break;
		case "jack":
			this._value = 11;
			break;
		case "queen":
			this._value = 12;
			break;
		case "king":
			this._value = 13;
			break;
		}
		
		if(suit.equals("hearts")) 
			this._suit = Suit.HEARTS;
		else if(suit.equals("diamonds")) 
			this._suit = Suit.DIAMONDS;
		else if(suit.equals("clubs")) 
			this._suit = Suit.CLUBS;
		else if(suit.equals("spades")) 
			this._suit = Suit.SPADES;
		else 
			throw new IllegalArgumentException("The suit is not a valid character.");
	}
	
	public Card(char value, char suit) {
		
		//Parse char value to int value
		if (Character.getNumericValue(value) > 1 && Character.getNumericValue(value) < 10)
			this._value = Character.getNumericValue(value);
		else if(value == 'A') 
			this._value = 1;
		else if(value == 'T') 
			this._value = 10;
		else if(value == 'J') 
			this._value = 11;
		else if(value == 'Q') 
			this._value = 12;
		else if(value == 'K') 
			this._value = 13;
		else 
			throw new IllegalArgumentException("The card value is not a valid character.");
		
		//Parse char suit to Suit enum
		if(suit =='h') 
			this._suit = Suit.HEARTS;
		else if(suit =='d') 
			this._suit = Suit.DIAMONDS;
		else if(suit == 'c') 
			this._suit = Suit.CLUBS;
		else if(suit == 's') 
			this._suit = Suit.SPADES;
		else 
			throw new IllegalArgumentException("The suit is not a valid character.");
	}
	
	//Getters
	public int getValue() {
		return _value;
	}
	
	public Suit getSuit() {
		return _suit;
	}
	
	@Override
	public String toString() {
		String value = valueToString(this._value);
		String suit = _suit.toString();
		
		return value + suit;
	}
	
	public static String valueToString(int value) {
		if(value == 1 || value == 14) 
			return "A";
		else if(value == 10) 
			return "T"; // En teoria 10 es T ¿?
		else if(value == 11) 
			return "J";
		else if(value == 12) 
			return "Q";
		else if(value == 13) 
			return "K";
		else 
			return Integer.toString(value);
	}

	@Override
	public int compareTo(Card o) {
		return Integer.compare(_value, o._value);
	}
	
	@Override
	public boolean equals(Object o) {
		Card c = (Card) o;
		
	    if (this == o) return true;
	    if (!(o instanceof Card)) return false;

	    return _value == c._value && _suit == c._suit;
	}

	@Override
	public int hashCode() {
	    return Objects.hash(_value, _suit);
	}
}