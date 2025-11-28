package model.plays;

import java.util.List;

import model.Card;

public class RoyalFlush extends Play{
	public final static int PRIORITY_ROYAL_FLUSH = 15;
	
	public RoyalFlush(List<Card> royalFlush) {
		super(royalFlush, "Royal Flush", 0);
	}

	@Override
	public int compareTo(Play o) {
		return super.compareTo(o);
	}

	@Override
	public int getPriority() {
		return PRIORITY_ROYAL_FLUSH;
	}

	@Override
	public String toString(int version) {
		if(version == 1)
			return "Royal Flush (" + stringFromCard(_cards) +")\n";
		else
			return "Royal Flush with " + stringFromCard(_cards) +"\n";
	}

}