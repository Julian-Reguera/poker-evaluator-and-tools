package equityEvaluator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import evaluator.GeneralHandEvaluator;
import evaluator.HandEvaluation;
import model.Card;
import model.Suit;
import utils.CombinationGenerator;
import model.Player;


public class EquityCounter {

	private static final List<Card> _fullDeck;

    static {
        List<Card> deck = new ArrayList<>();

        for (Suit suit : Suit.values()) {         
            for (int value = 2; value <= 14; value++) {  // A,2,3,...,K
                deck.add(new Card(value, suit));
            }
        }

        _fullDeck = Collections.unmodifiableList(deck);  //non modifiable
    }

    public static void calculate_equity(List<Player> players, List<Card> communityCards) {
    	List<Player> playing = players.stream()
                .filter(n -> !n.is_fold())   // condition
                .collect(Collectors.toList()); // convert the stream back to list
    	
    	List<Player> fold = players.stream()
                .filter(n -> n.is_fold())   // condition
                .collect(Collectors.toList()); // convert the stream back to list
    	
    	for(Player p : fold) {
    		p.set_equity(0.0);
    	}
    	
    	_calculate_equity(playing, fold, communityCards);
    }

    private static void _calculate_equity(List<Player> players,List<Player> foldedPlayers,List<Card> communityCards) {
		Map<Integer, Double> totalEquity = new HashMap<>();
		Map<Integer, Double> totalVictories = new HashMap<>();
		Map<Integer, Double> totalTies = new HashMap<>();
		
		List<Card> deck = new ArrayList<>(_fullDeck);
		
		int simulationsCounter = 0;
		
		//initialize result Maps
		for (int i = 0; i < players.size(); i++) {
	        totalEquity.put(i, 0.0);
	        totalVictories.put(i, 0.0);
	        totalTies.put(i, 0.0);
		}
		
		//Deleted cards from deck (players + table)
		removeDealtCards(players, foldedPlayers,communityCards, deck);
		
		//starting combinations for simulations
		CombinationGenerator<Card> generator = new CombinationGenerator<>(deck,5 - communityCards.size());
		
		for(List<Card> tablecombinations: generator) {
			tablecombinations.addAll(communityCards);
			
			Map<Integer, Double> result = evaluateRound(players, tablecombinations);

            for (Map.Entry<Integer, Double> entry : result.entrySet()) {
                int playerIndex = entry.getKey();
                double previous = totalEquity.get(playerIndex);
                totalEquity.put(playerIndex, previous + entry.getValue());
                
                if(entry.getValue() == 1) {
                	totalVictories.put(playerIndex, totalVictories.get(playerIndex) +1 );
                }
                else if(entry.getValue() > 0 && entry.getValue() < 1) {
                	totalTies.put(playerIndex, totalTies.get(playerIndex) +1 );
                }
            }
            
            simulationsCounter++;
		}

		System.out.println("" + simulationsCounter);
		
		for (int i = 0; i < players.size(); i++) {
            double avgEquity = totalEquity.get(i) / simulationsCounter;
            Player player = players.get(i);
            System.out.println( i + " " + totalEquity.get(i) );
            player.set_equity(avgEquity);
        }
	}
	
	public static Map<Integer, Double> evaluateRound(List<Player> players, List<Card> communityCards) {
	    // init a map of results, each player has 0.0 at the beginning
	    Map<Integer, Double> results = new HashMap<>();
	    
	    for (int i = 0; i < players.size(); i++) {
	        results.put(i, 0.0);
	    }

	    // init a list of HandEvaluations representing each player
	    List<HandEvaluation> evaluations = new ArrayList<>();
	    for (Player jugador : players) {
	        evaluations.add(GeneralHandEvaluator.evaluate(jugador.get_hand(), communityCards));
	    }

	    HandEvaluation bestEvaluation = Collections.max(evaluations);

	    // contar cuanto jugadores tienen el mejor mano
	    long winnersCount = evaluations.stream()
	            .filter(h -> h.compareTo(bestEvaluation) == 0)
	            .count();

	    // asignar equity 1/ganadoresCoun
    	for (int i = 0; i < evaluations.size(); i++) {
	        double equity = 0.0;
	        if (evaluations.get(i).compareTo(bestEvaluation) == 0) {
	            equity = 1.0 / winnersCount;
	        }
	        results.put(i, equity);
	    }

	    return results; // for example. {0=1.0, 1=0.0, 2=0.0} o {0=0.5, 1=0.5, 2=0.0}
	}
	
	//deleted cards from deck (players + table)
	private static void removeDealtCards(List<Player> players, List<Player> foldPlayers,List<Card> tableCard, List<Card> deck) {
		List<Card> removeable = new ArrayList<>();
		
	    for (Player player : players) {
	    	for(Card card: player.get_hand())
	    	{
	    		if(card.getValue() == 1)
	    		{	
	    			removeable.add(new Card(14, card.getSuit()));
	    		}
	    		else if(card.getValue() == 14) {
	    			removeable.add(new Card(1, card.getSuit()));
	    		}
	    		
	    		removeable.add(card);
	    	}
	    }
	    
	    for (Player player : foldPlayers) {
	    	for(Card card: player.get_hand())
	    	{
	    		if(card.getValue() == 1)
	    		{	
	    			removeable.add(new Card(14, card.getSuit()));
	    		}
	    		else if(card.getValue() == 14) {
	    			removeable.add(new Card(1, card.getSuit()));
	    		}
	    		
	    		removeable.add(card);
	    	}
	    }
	    
	    for(Card card: tableCard) {
	    	if(card.getValue() == 1)
    		{	
    			removeable.add(new Card(14, card.getSuit()));
    		}
    		else if(card.getValue() == 14) {
    			removeable.add(new Card(1, card.getSuit()));
    		}
    		
    		removeable.add(card);
	    }
	    
	    deck.removeAll(removeable);
	}
}