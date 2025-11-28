package model.ranges;

public class RangeParser {
    public static final String STANDARD_imported_SOURCE = "/ranges/SkylanskyChubukov.rank";
    private String importedSource;

    public RangeParser(String importedSource) {
       this.importedSource = importedSource;
    }

    public PokerRange parseRange(String textRange) {
        return _parseRange(textRange, importedSource);
    }

    public String getImportedSource() {
        return importedSource;
    }

    public void setImportedSource(String importedSource) {
        this.importedSource = importedSource;
    }

    public static PokerRange staticParseRange(String textRange) {
        return _parseRange(textRange, STANDARD_imported_SOURCE);
    }

	private static PokerRange _parseRange(String textRange, String importedSource) {
		textRange = textRange.replace(" ", "");
		
		if(textRange.contains("%")) {
			textRange = textRange.replace("%", "");
			
			try {
		        Double numero = Double.parseDouble(textRange);
		        return new ImportedRange(
	        		RangeParser.class.getResourceAsStream(importedSource),
	        		numero
		        );
		    } catch (NumberFormatException e) {
		        return null;
		    }
			
		} else return new TextRange(textRange);
	}
}
