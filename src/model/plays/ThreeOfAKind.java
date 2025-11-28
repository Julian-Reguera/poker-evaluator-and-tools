package model.plays;

import java.util.List;

import model.Card;

public class ThreeOfAKind  extends Play{
	

	public final static int PRIORITY_THREE_OF_A_KIND = 9;
	
	private List<Card> _excedent;
	
	public ThreeOfAKind(List<Card> threeOfAKind, List<Card> excedent, int value) {
		super(threeOfAKind, "Three of a kind", value);
		this._excedent = excedent;
	}

	@Override
	public int getPriority() {
		return PRIORITY_THREE_OF_A_KIND;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Three of a kind of " + parseValueConsole(_cards.get(0).getValue()) + "s (" + stringFromCard(_cards)+ ")\n";
		else 
			return "Three of a kind (" + parseValueConsole(_cards.get(0).getValue()) + "s) with " + stringFromCard(_cards)+ stringFromCard(_excedent)+"\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			ThreeOfAKind t2 = (ThreeOfAKind)p2;
			
			res = this._cards.get(0).getValue() - t2._cards.get(0).getValue();
			
			// The three of a kind is equal (theoretically impossible)
			if(res == 0) {
				res = super.compareExcedents(this._excedent , t2._excedent);
			}
		}

		return res;
	}
}