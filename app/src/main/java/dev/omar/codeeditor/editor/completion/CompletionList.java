package dev.omar.codeeditor.editor.completion;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;

public class CompletionList {

	private List<CompletionItem> items = new LinkedList<>();

	public CompletionItem get(int index) {
		return items.get(index);
	}

	public void addItem(CompletionItem item) {
		if (item != null) {
			items.add(item);
		
		}
	}

	public void removeItem(CompletionItem item) {
		if (item != null) {
			items.remove(item);
		}
	}

	public List<CompletionItem> getItems() {
		return Collections.unmodifiableList(items);
	}

	public void addAll(CompletionList list) {
		if (list != null) {
			for (CompletionItem item : list.getItems()) {
				addItem(item);
			}
		}
	}


	public List<CompletionItem> filter(String prefix) {
		List<CompletionItem> result = new LinkedList<>();
		for (CompletionItem item : items) {
			if (item.title.toLowerCase().startsWith(prefix.toLowerCase())) {
				result.add(item);
			}
		}
		return result;
	}
	
	public void sort(){
		Collections.sort(items);
	}

    public static CompletionList empty() {
		return new CompletionList();
	}

}
