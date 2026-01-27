package dev.omar.codeeditor.editor.completion;


import android.content.Context;
import android.graphics.drawable.Drawable;
import dev.omar.codeeditor.R;
import dev.omar.codeeditor.editor.EditorCompletionItem;
import io.github.rosemoe.sora.lang.completion.CompletionPublisher;
import java.util.LinkedList;
import java.util.List;
import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.text.CharPosition;

public final class CompletionEngine {
    
    private static final CompletionEngine ENGINE = new CompletionEngine();
	private final List<CompletionProvider> providers = new LinkedList<>();
	
	
    public static CompletionEngine get(){
		return ENGINE;
	}
	
	private CompletionEngine(){
		registerProvider(new KeywordsCP());
		registerProvider(new VarDeclCP());
		registerProvider(new IdentifierCP());
		
	}
	
	public void complete(Context c,ParseTree tree,CharPosition position,String prefix,CompletionPublisher publisher){
		for(CompletionProvider provider : providers){
			if(!provider.accept(tree))continue;
			CompletionList list = provider.provideCompletionList(tree,position);
			list.sort();
			for(CompletionItem item : list.getItems()){
				if(item.title.toLowerCase().startsWith(prefix.toLowerCase())){
					publisher.addItem(wrap(c,prefix,item));
				}
			}
			
			
		}
	}
	private EditorCompletionItem wrap(Context c,String prefix,CompletionItem item){
		return new EditorCompletionItem(item.title,item.description,getIcon(c,item.kind),prefix.length(),item.commitText);
		
	}
	
	private Drawable getIcon(Context context,CompletionKind kind){
		switch(kind){
			case KEYWORD:return context.getDrawable(R.drawable.box_pink);
			case FUNCTION:return context.getDrawable(R.drawable.box_light_red);
			case VARIABLE:return context.getDrawable(R.drawable.box_light_blue);
			default:return context.getDrawable(R.drawable.ic_function_variant);
		}
	}
	
	public void registerProvider(CompletionProvider provider){
		providers.add(provider);
	}
	
}
