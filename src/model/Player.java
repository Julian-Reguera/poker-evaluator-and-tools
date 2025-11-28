package model;

import java.util.List;

public class Player {
    private String _id;
    private List<Card> _hand;
    private Double _equity;
    private boolean _fold = false;

    public Player(String id, List<Card> hand) {
        if(hand.size() != 2 && hand.size() != 4) {
            throw new IllegalArgumentException("A player's hand must consist of exactly two (Hold'em) or four (Omaha) cards.");
        }

        this._id = id;
        this._hand = hand;
        this._equity = 0.0;
        this._fold = false;
    }

    // Setters
    public void set_equity(Double equity) {
        this._equity = equity;
    }

    public void set_fold(boolean fold) {
        this._fold = fold;
    }

    // Getters
    public String get_id() {
        return _id;
    }

    public List<Card> get_hand() {
        return _hand;
    }

    public Double get_equity() {
        return _equity;
    }

    public boolean is_fold() {
        return _fold;
    }
}
