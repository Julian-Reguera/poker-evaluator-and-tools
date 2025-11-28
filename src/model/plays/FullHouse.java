package model.plays;

import java.util.ArrayList;
import java.util.List;

import model.Card;

public class FullHouse extends Play{
	public final static int PRIORITY_FULL_HOUSE= 12;

	private List<Card> _pair;
	private List<Card> _threeOfAKind;
	
	public FullHouse(List<Card> threeOfAKind, List<Card> pair) {
		super(combine(threeOfAKind,pair), "Full", 0);
		
		this._pair = pair;
		this._threeOfAKind = threeOfAKind;
	}

	@Override
	public int getPriority() {
		return PRIORITY_FULL_HOUSE;
	}

	private static List<Card> combine(List<Card> a, List<Card> b) {
	    List<Card> result = new ArrayList<>(a);
	    result.addAll(b);
	    return result;
	}
	
	@Override
	public String toString(int version) {
		String value_one =  super.parseValueConsole(_pair.get(0).getValue());
		String value_two =  super.parseValueConsole(_threeOfAKind.get(0).getValue());
		
		if(version == 1)
			return "Full of " + value_one+ "s and "+ value_two + "s (" + stringFromCard(_cards) + ")\n";
		else
			return "Full of " + value_one+ "s and "+ value_two + "s with " + stringFromCard(_cards) + "\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			FullHouse f2 = (FullHouse)p2;
			
			res = this._threeOfAKind.get(0).getValue() - f2._threeOfAKind.get(0).getValue();
			
			if(res == 0) {
				res = this._pair.get(0).getValue() - f2._pair.get(0).getValue();
			}
		}
		
		return res;
	}
}