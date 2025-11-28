package model.plays;

import java.util.List;

import model.Card;

public class Pair extends Play{
	public final static int PRIORITY_PAIR= 7;
	private List<Card> _excedent;
	
	public Pair(List<Card> pair, List<Card> excedente, int value) {
		super(pair, "Pair", value);
		this._excedent = excedente;
	}

	@Override
	public int getPriority() {
		return PRIORITY_PAIR;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Pair of " + parseValueConsole(_cards.get(0).getValue()) + "s (" + stringFromCard(_cards)+ ")\n";
		else
			return "Pair of " + parseValueConsole(_cards.get(0).getValue()) + "s with " + stringFromCard(_cards)+ stringFromCard(_excedent)+"\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			Pair t2 = (Pair)p2;
			
			res = this._cards.get(0).getValue() - t2._cards.get(0).getValue();
			
			// The pair is equal
			if(res == 0) {
				res = super.compareExcedents(this._excedent , t2._excedent);
			}
		}

		return res;
	}

}