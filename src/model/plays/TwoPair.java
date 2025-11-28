package model.plays;

import java.util.Collections;
import java.util.List;

import model.Card;

public class TwoPair extends Play{
	public final static int PRIORITY_TWO_PAIR= 8;
	
	private List<Card> _excedent;
	private List<Card> _pair_one;
	private List<Card> _pair_two;
	
	public TwoPair(List<Card> twopair, List<Card> excedent, int value1) {
		super(twopair, "Two pair",value1);
		this._excedent = excedent;
		Collections.sort(this._excedent);
		separatePairs();
	}

	@Override
	public int getPriority() {
		return PRIORITY_TWO_PAIR;
	}

	private void separatePairs() {
		Collections.sort(super._cards);
		_pair_one = super._cards.subList(0, 2);
		_pair_two = super._cards.subList(2, 4);
	}
	@Override
	public String toString(int version) {
		String value_one =  super.parseValueConsole(_pair_two.get(0).getValue());
		String value_two =  super.parseValueConsole(_pair_one.get(0).getValue());
		
		if(version == 1)
			return "Double pair of " + value_two + "s and "+ value_one + "s (" + super.stringFromCard(super._cards) + ")\n";
		else
			return "Double pair of " + value_two + "s and "+ value_one + "s with " + stringFromCard(super._cards) + stringFromCard(_excedent)+"\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			TwoPair pairs2 = (TwoPair) p2;
			
			res = this._pair_two.get(0).getValue() - pairs2._pair_two.get(0).getValue();
			
			// The first pair is equal
			if(res == 0) {
				res = this._pair_one.get(0).getValue() - pairs2._pair_one.get(0).getValue();
			}
			
			// The second pair is equal
			if(res == 0) {
				res = super.compareExcedents(this._excedent, pairs2._excedent);
			}
			
		}
		
		return res;
	}

}