package dev.omar.codeeditor.editor;
import java.util.Set;
import java.util.HashSet;

public class SymbolTable {
    private Set<Symbol> symbols = new HashSet<>();
	
	public void defineDymbol(String id,String type){
		symbols.add(new Symbol(id,type));
	}
	
	public Set<Symbol> getSymbols(){
		return symbols;
	}
	
    
    public static class Symbol {
		public String id,type;

		public Symbol(String id, String type) {
			this.id = id;
			this.type = type;
		}
	}
}
