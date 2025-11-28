package model.plays;

import java.util.List;

import model.Card;

public class Flush extends Play{
	public final static int PRIORITY_FLUSH = 11;
	
	public Flush(List<Card> flush) {
		super(flush, "Flush", 0);
	}

	@Override
	public int getPriority() {
		return PRIORITY_FLUSH;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Flush (" + stringFromCard(_cards)+ ")\n";
		else
			return "Flush with " + stringFromCard(_cards)+ "\n";
	}
	
	@Override
	public int compareTo(Play p2) {
		int res = super.compareTo(p2);
		
		if(res == 0) {
			res = compareExcedents(this._cards, p2._cards);
		}
		
		return res;
	}
}