package model.plays;

import java.util.List;

import model.Card;

public class HighCard extends Play{
	public final static int PRIORITY_HIGH_CARD = 6;
	
	public HighCard(List<Card> high_cards) {
		super(high_cards, "High Card", 0);
	}

	@Override
	public int getPriority() {
		return PRIORITY_HIGH_CARD;
	}

	@Override
	public String toString(int version) {
		return "High Card\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			res = super.compareExcedents(this._cards, p2._cards);
		}
		
		return res;
	}
	

}