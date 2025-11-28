package model.plays;

import java.util.List;

import model.Card;

public class FourOfAKind extends Play{
	public final static int PRIORITY_POKER = 13;
	private List<Card> _excedent;
	
	public FourOfAKind(List<Card> fourOfAKind, List<Card> excedent) {
		super(fourOfAKind, "Poker", 0);
		this._excedent = excedent;
	}

	@Override
	public int getPriority() {
		return PRIORITY_POKER;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Poker of " + parseValueConsole(_cards.get(0).getValue()) + "s (" + stringFromCard(_cards) + ")\n";
		else
			return "Poker of " + parseValueConsole(_cards.get(0).getValue()) + "s with " + stringFromCard(_cards) + "\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			FourOfAKind fourOfAKind = (FourOfAKind)p2;
			res = this._cards.get(0).getValue() - fourOfAKind._cards.get(0).getValue();
			
			if(res == 0) {
				res = super.compareExcedents(this._excedent, fourOfAKind._excedent);
			}
		}
		
		return res;
	}

}