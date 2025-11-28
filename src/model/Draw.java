package model;

import model.plays.Flush;
import model.plays.Straight;

public enum Draw {
	FLUSH(Flush.PRIORITY_FLUSH),
	STRAIGHT_GUTSHOT(Straight.PRIORITY_STRAIGHT),
	STRAIGHT_OPEN_ENDED(Straight.PRIORITY_STRAIGHT);
	
	private final int prioridad;

    // Enum constructor
    Draw(int prioridad) {
        this.prioridad = prioridad;
    }

    // Getter
    public int getPrioridad() {
        return prioridad;
    }
    
	@Override
    public String toString() {
        // Here you decide how to present each constant
        switch (this) {
            case FLUSH:
                return "Flush";
            case STRAIGHT_GUTSHOT:
                return "Straight Gutshot";
            case STRAIGHT_OPEN_ENDED:
                return "Straight Open Ended";
            default:
                return super.toString();
        }
    }
	
}