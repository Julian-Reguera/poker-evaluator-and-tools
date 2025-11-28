package evaluator;

import java.util.List;

import model.Draw;
import model.plays.Play;

public class HandEvaluation implements Comparable<HandEvaluation>{
	private Play _play;
	private List<Draw> _draws;
	 
	public HandEvaluation(Play play,List<Draw> draws) {
		this._play = play;
		this._draws = draws;
	}
	
	public Play getPlay() {
		return _play;
	}
	
	public List<Draw> getDraws(){
		return _draws;
	}

	@Override
	public int compareTo(HandEvaluation o) {
		return this._play.compareTo(o.getPlay());
	}
}
