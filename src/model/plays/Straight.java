package model.plays;

import java.util.List;

import model.Card;

public class Straight extends Play{
	public final static int PRIORITY_STRAIGHT = 10;
	private int _highCard;
	
	public Straight(List<Card> straight) {
		super(straight, "Straight", 0);
		_highCard = super.getHighCard();
	}

	@Override
	public int getPriority() {
		return PRIORITY_STRAIGHT;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Straight (" + stringFromCard(_cards)+")\n";
		else
			return "Straight with " + stringFromCard(_cards) +"\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			Straight straight2 = (Straight) p2;
			res = this._highCard - straight2._highCard;
		}
		
		return res;
	}

}