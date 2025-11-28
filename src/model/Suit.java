package model;

public enum Suit {
    HEARTS,
    DIAMONDS,
    CLUBS,
    SPADES;
    
    public static Suit fromString(String str) {
        for (Suit c : Suit.values()) {
            if (c.name().equalsIgnoreCase(str)) {
                return c;
            }
        }
        throw new IllegalArgumentException("Invalid String");
    }
    
    @Override
    public String toString() {
        switch(this) {
	        case HEARTS:
	        	return "hearts";
			case DIAMONDS:
		        	return "diamonds";
			case CLUBS:
		        	return "clubs";
			case SPADES:
		        	return "spades";
			default:
		        	throw new IllegalArgumentException("Invalid Suit");
        }
    }
    
    public String toString(int version) {
        if(version == 1) {
        	switch(this) {
	        case HEARTS:
	        	return "h";
			case DIAMONDS:
		        	return "d";
			case CLUBS:
		        	return "c";
			case SPADES:
		        	return "s";
			default:
		        	throw new IllegalArgumentException("Invalid Suit");
	        }
	    }
        else {
        	return "";
        }
    }
}