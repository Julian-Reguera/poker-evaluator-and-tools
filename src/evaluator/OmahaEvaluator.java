package evaluator;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import model.Card;
import model.Draw;
import model.plays.*;


public class OmahaEvaluator {
	private Play _play;
	private Set<Draw> _draws;
	
	private List<Card> _playerCards;
	private List<Card> _communityCards;
	
	private static final HoldemEvaluator _holdemEvaluator = new HoldemEvaluator();
	
	//Constructor
	public OmahaEvaluator() {
	}
	
	/* ------------------  Functions to evaluate the hand  ------------------ */
	
	public HandEvaluation evaluate(List<Card> player_cards, List<Card> table_cards) {
		this._playerCards = player_cards;
		this._communityCards = table_cards;
		
		this._draws = new HashSet<Draw>();
		this._play = null;
		
		if(player_cards.size() != 4)
			throw new IllegalArgumentException("The number of player cards must be 2");
		
		if(table_cards.size() < 3 || table_cards.size() > 5)
			throw new IllegalArgumentException("The number of table cards must be between 2 and 5");
		
		this.chooseCards();
		
		return new HandEvaluation(_play, new ArrayList<>(_draws));
	}
	
	//Evaluates the Play of the tested Omaha hand-table variation, checks and adds the draws.
	private Play _evaluate(List<Card> hand_cards, List<Card> table_cards) {
		HandEvaluation holdemEvaluation = _holdemEvaluator.evaluate(hand_cards, table_cards); 
		this._draws.addAll(holdemEvaluation.getDraws());
		
		return holdemEvaluation.getPlay();
	}
	
	//Going through all the possible hand-table variations
	private void chooseCards() {
		int n_table_cards = this._communityCards.size();
		Play best_deck_play = null;
		this._draws.clear();
		
		
		for (int mano1 = 0; mano1 <= 2; mano1++) {
			for (int mano2 = mano1 + 1; mano2 <= 3; mano2++) {
				
				for (int mesa1 = 0; mesa1 <= n_table_cards - 3; mesa1++) {
					for (int mesa2 = mesa1 + 1; mesa2 <= n_table_cards - 2; mesa2++) {
						for (int mesa3 = mesa2 + 1; mesa3 <= n_table_cards - 1; mesa3++) {
							
							List<Card> curr_deck_hand = Arrays.asList(
								    this._playerCards.get(mano1),
								    this._playerCards.get(mano2)

							);
							
							List<Card> curr_deck_table = Arrays.asList(
									this._communityCards.get(mesa1),
									this._communityCards.get(mesa2),
									this._communityCards.get(mesa3)
							);
									
							Play curr_deck_play = _evaluate(curr_deck_hand, curr_deck_table);
							if(best_deck_play == null || best_deck_play.compareTo(curr_deck_play) < 0) {
								best_deck_play = curr_deck_play;
							}
						}
					}
				}
			}
		}
		this._play = best_deck_play;
	}
}