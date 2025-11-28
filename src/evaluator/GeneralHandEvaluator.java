package evaluator;

import java.util.List;
import model.Card;

public class GeneralHandEvaluator {
	private static final HoldemEvaluator _holdemEvaluator = new HoldemEvaluator();
	private static final OmahaEvaluator _omahaEvaluator = new OmahaEvaluator();
	
	public static HandEvaluation evaluate(List<Card> playerCards, List<Card> tableCards) {
		
		if(tableCards.size() < 3 && tableCards.size() > 5)
			throw new IllegalArgumentException("The number of board cards must be between 3 and 5");
		
		if(playerCards.size() == 2)
			return _holdemEvaluator.evaluate(playerCards, tableCards);
		else if(playerCards.size() == 4)
			return _omahaEvaluator.evaluate(playerCards, tableCards);
		else
			throw new IllegalArgumentException("The number of player cards must be 2 or 4");
		
	}
}
