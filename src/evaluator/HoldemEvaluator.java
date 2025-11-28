package evaluator;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import model.Card;
import model.Suit;
import model.Draw;
import model.plays.*;

public class HoldemEvaluator{
	private List<Card> _allCards; //player and community cards
	private Play _play;
	private Set<Draw> _draws;
	private List<Card> _playerCards;
	private List<Card> _communityCards;
	
	// Data structures for comparisons
	private TreeMap<Integer, Set<Card>> _value_cards = new TreeMap<>();  // Value - Number of cards we have with that value
	private Map<Suit, TreeSet<Card>> _suit_cards= new HashMap<>();       // Swit - number of cards we have with that suit, being the cards ordered
	
	// Contructor
	public HoldemEvaluator() {
	}
	
	// ------------------------------- Principal functions -----------------------------------
	
	public HandEvaluation evaluate(List<Card> playerCards, List<Card> communityCards) {
		resetEvaluation();
		
		if(playerCards.size() != 2)
			throw new IllegalArgumentException("The number of cards of the player need to be 2");
		
		if(communityCards.size() > 5 || communityCards.size() < 3)
			throw new IllegalArgumentException("The number of table cards must be between 3 and 5");
		
		_playerCards = playerCards;
		_communityCards = communityCards;
		
		evaluation();
		
		return new HandEvaluation(_play, new ArrayList<>(_draws));
	}
	
	private void evaluation() {
		initializeAllCards();
		initializeMapValue();
		initializeMapSuit();
		this._play = null;
		this._draws = new HashSet<Draw>();;
		
		// Check if there is a royal flush or straight flush
		detectSpecialFlush();
		
		// If isn't Royal or Straight, check poker, full, trio, double pair, pair and high card
		if(this._play == null || this._play.getPriority() < FourOfAKind.PRIORITY_POKER)
			strategySuitFunctions();

		if(this._play == null || this._play.getPriority() < Flush.PRIORITY_FLUSH)
			flush();
		
		if(this._play == null || this._play.getPriority() < Straight.PRIORITY_STRAIGHT)
			straight();
	}
	
	// ------------------------------- initialization  ---------------------------------------
	
	private void resetEvaluation() {
		_value_cards.clear();
		_suit_cards.clear();
		_draws = null;
		
		_play = null;
		_communityCards = null;
		_playerCards = null;
		_allCards = null;
	}
	
	private void initializeAllCards() {
		this._allCards = new ArrayList<Card>(this._playerCards);
		this._allCards.addAll(this._communityCards);
		
		doubleAces(this._allCards);
		
		this._allCards.removeIf(card -> card.getValue() == 1);
	}

	private void initializeMapValue() {
			
		for(int i = 0; i < this._allCards.size(); i++) {
			int value = this._allCards.get(i).getValue();
			
			if(this._value_cards.containsKey(value)) {
				Set<Card> cardsOfSuit = this._value_cards.get(value);
				cardsOfSuit.add(this._allCards.get(i));
			}
			else {
				Set<Card> setCards = new HashSet<Card>();
				setCards.add(this._allCards.get(i));
				this._value_cards.put(value, setCards);
			}
		}
	}
		
	private void initializeMapSuit() {
		
		for(int i = 0; i < this._allCards.size(); i++) {
			Suit suit = this._allCards.get(i).getSuit();
			
			if(this._suit_cards.containsKey(suit)) {
				TreeSet<Card> cardsOfSuit = this._suit_cards.get(suit);
				cardsOfSuit.add(this._allCards.get(i));
			}
			else {
				TreeSet<Card> setCards = new TreeSet<Card>();
				setCards.add(this._allCards.get(i));
				this._suit_cards.put(suit, setCards);
			}
		}
	}
	
	// Check if there is a royal flush or straight flush
	private void detectSpecialFlush() {
		for(Suit suit: this._suit_cards.keySet()) {
			TreeSet<Card> cards = this._suit_cards.get(suit);
			
			if(cards.size() >= 5) {
				//duplicate aces
				List<Card> duplicateAces = doubleAces(cards);
				
				//search for straight
				Iterator<Card> it = cards.descendingIterator();
				List<Card> straight = new ArrayList<>();
				Card previous, actual;
				actual = it.next();
				
				straight.add(actual);
				while(it.hasNext() && this._play == null){
					previous = actual;
					actual = it.next();
					
					if(previous.getValue() != actual.getValue() +1) {
						straight.clear();
					}
					
					straight.add(actual);
					
					
					if(straight.size() == 5) {
						if(actual.getValue() == 10) {
							this._play = new RoyalFlush(straight);
							break;
						}
						else {
							this._play = new StraightFlush(straight);
							break;
						}
					}
				}
				
				//remove duplicated aces
				cards.removeAll(duplicateAces);
			}
		}
	}
	
	
	/**
	 * To have of a flush, you must have 5 consecutive cards (suit don't care) 
	 * In the event of a tie, the highest straight wins.
	 * 
	 */
	private void straight() {
		//duplicated aces
		List<Card> duplicatedAces = doubleAces(this._allCards);
		
		//order from highest to lowest
		Collections.sort(this._allCards, Collections.reverseOrder()); 
		Deque<Card> queue = new ArrayDeque<>();
		
		Iterator<Card> it = this._allCards.iterator();
		Card previous, actual = it.next();
		queue.addFirst(actual);
		boolean wildcard = true;
		
		while(it.hasNext() && (this._play == null || this._play.getPriority() < Straight.PRIORITY_STRAIGHT) ) {
			actual = it.next();
			previous = queue.getFirst();
			
			if(previous.getValue() == actual.getValue() +1)
				queue.addFirst(actual);
			else if(previous.getValue() == actual.getValue() +2) {
				
				if(wildcard) {
					wildcard = false;
					queue.addFirst(new Card(-1,Suit.HEARTS));
					queue.addFirst(actual);
				}
				else {
					Card takeOut = null;
					
					do {
						takeOut = queue.removeLast();
					}while(takeOut.getValue() != -1);
					
					queue.addFirst(new Card(-1,Suit.HEARTS));
					queue.addFirst(actual);
				}
				
			}
			else if(previous.getValue() != actual.getValue()) {
				queue.clear();
				queue.add(actual);
				wildcard = true;
			}
				
			
			if(queue.size() == 5) {
				if(!wildcard) {
					boolean eliminando = false;
					List<Card> removed = new ArrayList<>();
					for(Card eliminacion: queue) {
						if(eliminacion.getValue() == -1) 			
							eliminando = true;
						
						if(eliminando)
							removed.add(eliminacion);
					}
					
					queue.removeAll(removed);
					wildcard = true;
					this._draws.add(Draw.STRAIGHT_GUTSHOT);
				}
				else {
					if(this._play == null || this._play.getPriority() < Straight.PRIORITY_STRAIGHT) {
						this._play = new Straight( new ArrayList<>(queue) );
					}
					
					queue.removeLast();
				}
			}
			else if(queue.size() == 4 && wildcard) {
				if(queue.getLast().getValue() == 4 || queue.getLast().getValue() == 14)
					this._draws.add(Draw.STRAIGHT_GUTSHOT);
				else
					this._draws.add(Draw.STRAIGHT_OPEN_ENDED);
			}
		}
		
		//Remove duplicated aces
		this._allCards.removeAll(duplicatedAces);
	}
	
	/**
	 * Studying the poker playings, we can watch the following phenomeno:
	 * 
	 * HighCard ⊂ Pair ⊂ Trio ⊂ Double Pair 
	 * 
	 * Since we are checking suit, we can use the same loop to check pair, double pair, trio, and poker.
	 * 
	 * */
	private void strategySuitFunctions() {
		List<Card> pair_one = null;
		List<Card> pair_two = null;
		List<Card> threeOfAKind = null;
		List<Card> fourOfAKind = null;

		List<Integer> keys = new ArrayList<Integer>(this._value_cards.keySet());
		Collections.sort(keys, Collections.reverseOrder());
		
		Integer value = -1;
		
		for(Integer clave: keys) {
			Set<Card> cards = this._value_cards.get(clave);
			
			if(cards.size() >= 4 && fourOfAKind == null) {
				fourOfAKind = new ArrayList<>(cards);
				fourOfAKind = fourOfAKind.subList(0, 4);
			}
		}
		
		if(fourOfAKind == null) {
			Integer betterThreeOfAKind = null;
			Integer betterPair = null;
			
			for (Integer key : keys) {
				if(this._value_cards.get(key).size() >= 3 && (betterThreeOfAKind == null || betterThreeOfAKind < key)) {
					betterThreeOfAKind = key;
				}
			}
			
			if(betterThreeOfAKind != null) {
				threeOfAKind = new ArrayList<>(this._value_cards.get(betterThreeOfAKind));
				threeOfAKind = threeOfAKind.subList(0, 3);
				keys.remove(betterThreeOfAKind);
			}
			
			for (Integer clave : keys) {
				if(this._value_cards.get(clave).size() >= 2 && (betterPair == null || betterPair < clave)) {
					betterPair = clave;
				}
			}
			
			if(betterPair != null) {
				pair_one = new ArrayList<>(this._value_cards.get(betterPair));
				pair_one = pair_one.subList(0, 2);
				keys.remove(betterPair);
			}
			
			betterPair = null;
			
			for (Integer clave : keys) {
				if(this._value_cards.get(clave).size() >= 2 && (betterPair == null || betterPair < clave)) {
					betterPair = clave;
				}
			}
			
			if(betterPair != null) {
				pair_two = new ArrayList<>(this._value_cards.get(betterPair));
				pair_two = pair_two.subList(0, 2);
				keys.remove(betterPair);
			}
		}
		
		if(fourOfAKind != null) {
			List<Card> unused = new ArrayList<>(this._allCards);
			unused.removeAll(fourOfAKind);
			Collections.sort(unused, Collections.reverseOrder());
			unused = unused.subList(0, 1);
					
			setBetterPlay(new FourOfAKind(fourOfAKind,unused));
		}
		else if(threeOfAKind != null && pair_one != null){
			setBetterPlay(new FullHouse(threeOfAKind,pair_one));
		}
		else if(threeOfAKind != null) {
			List<Card> unused = new ArrayList<>(this._allCards);
			unused.removeAll(threeOfAKind);
			Collections.sort(unused, Collections.reverseOrder());
			
			unused = unused.subList(0, 2);
			setBetterPlay(new ThreeOfAKind(threeOfAKind,unused, value));
		}
		else if(pair_one != null && pair_two != null) {
			List<Card> used = new ArrayList<>(pair_one);
			used.addAll(pair_two);
			
			List<Card> unused = new ArrayList<>(this._allCards);
			unused.removeAll(used);
			Collections.sort(unused, Collections.reverseOrder());
			
			unused = unused.subList(0, 1);
			setBetterPlay(new TwoPair(used,unused,value));
		}
		else if(pair_one != null){
			List<Card> unused = new ArrayList<>(this._allCards);
			unused.removeAll(pair_one);
			Collections.sort(unused, Collections.reverseOrder());
			unused = unused.subList(0, 3);
			
			setBetterPlay(new Pair(pair_one, unused, value));
		}
		else {
				List<Card> unused = new ArrayList<>(this._allCards);
				Collections.sort(unused, Collections.reverseOrder());
				unused = unused.subList(0, 5);
				
				setBetterPlay(new HighCard(unused));
		}
		
	}
	
	/* 
	 * To have of a flush, you should have 5 cards with the same suit.
	 * 
	 * For example: Ah-7h-2h-Kh-9h
	 */
	private void flush() {
		
		for (Entry<Suit, TreeSet<Card>> entry : this._suit_cards.entrySet()) {
			if(entry.getValue().size() >= 5 && (this._play == null || this._play.getPriority() < Flush.PRIORITY_FLUSH)) {
				List<Card> aux = new ArrayList<>(entry.getValue()); 
				doubleAces(aux);
				Collections.sort(aux);
				
				this._play = new Flush( aux.subList(Math.max(aux.size() - 5, 0), aux.size()) );
				return;
			}
			else if(entry.getValue().size() == 4){
				this._draws.add(Draw.FLUSH);
			}
		}
	}
	
	// --------------------------- Auxiliar functions -----------------------------------------------------

		private void setBetterPlay(Play p2) {
			if(this._play == null || this._play.compareTo(p2) < 0)
				this._play = p2;
		}
		
		private List<Card> doubleAces(Collection<Card> cards){
			List<Card> duplicates = new ArrayList<>();
			
			for(Card card: cards) {
				if(card.getValue() == 1) 
					duplicates.add(new Card(14,card.getSuit()));
				else if(card.getValue() == 14)
					duplicates.add(new Card(1,card.getSuit()));
			}
			
			cards.addAll(duplicates);
			
			return duplicates;
		}
}