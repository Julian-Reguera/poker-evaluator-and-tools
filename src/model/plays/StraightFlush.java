package model.plays;

import java.util.List;

import model.Card;

public class StraightFlush extends Play{
	public final static int PRIORITY_STRAIGHT_FLUSH = 14;
	private int _highCard;
	
	public StraightFlush(List<Card> flush) {
		super(flush, "Straight Flush", 0);
		_highCard = super.getHighCard();
	}
	
	@Override
	public int getPriority() {
		return PRIORITY_STRAIGHT_FLUSH;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Straight Flush (" + stringFromCard(_cards) +")\n";
		else
			return "Straight Flush with " + stringFromCard(_cards) +"\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			StraightFlush straight2 = (StraightFlush) p2;
			res = this._highCard - straight2._highCard;
		}
		
		return res;
	}

}