package dev.omar.codeeditor.editor.completion;
import io.github.rosemoe.sora.lang.completion.CompletionPublisher;
import java.util.List;
import java.util.LinkedList;
import io.github.rosemoe.sora.lang.completion.SimpleCompletionItem;
import android.graphics.drawable.Drawable;
import android.content.Context;
import dev.omar.codeeditor.R;
import dev.omar.codeeditor.editor.EditorCompletionItem;

public final class CompletionEngine {
    
    private static final CompletionEngine ENGINE = new CompletionEngine();
	private final List<CompletionProvider> providers = new LinkedList<>();
	
	
    public static CompletionEngine get(){
		return ENGINE;
	}
	
	private CompletionEngine(){
		registerProvider(new KeywordsCP());
		registerProvider(new IdentifierCP());
		registerProvider(new VarDeclCP());
	}
	
	public void complete(Context c,String prefix,CompletionPublisher publisher){
		for(CompletionProvider provider : providers){
			CompletionList list = provider.provideCompletionList();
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
			case KEYWORD:return context.getDrawable(R.drawable.ic_function_variant);
			case FUNCTION:return context.getDrawable(R.drawable.box_light_red);
			case VARIABLE:return context.getDrawable(R.drawable.box_light_blue);
			default:return context.getDrawable(R.drawable.ic_function_variant);
		}
	}
	
	public void registerProvider(CompletionProvider provider){
		providers.add(provider);
	}
	
}
