package model.ranges;

import model.Card;

public interface PokerRange {
	public boolean contiene(Card card1, Card card2);
}