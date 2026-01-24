package dev.omar.codeeditor;

import android.app.Activity;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import dev.omar.codeeditor.databinding.ActivityMainBinding;
import dev.omar.codeeditor.editor.OMHLanguage;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import dev.omar.codeeditor.utils.ThemeUtils;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.EventReceiver;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.event.Unsubscribe;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticsContainer;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;
import dev.omar.codeeditor.interpreter.OMHSyntaxErrorListener;
import io.github.rosemoe.sora.widget.DirectAccessProps;

public class MainActivity extends Activity {
    private ActivityMainBinding binding;
	private SharedPreferences sp;
	DiagnosticsContainer dc = new DiagnosticsContainer();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
		binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getActionBar().setSubtitle("Created by OMAR");
		getActionBar().setElevation(0);
		sp = getSharedPreferences("saved", 0);
		initEditor();

    }

	private void initEditor() {
		DirectAccessProps props = binding.editor.getProps();
		props.indicatorWaveAmplitude = 4;
		props.indicatorWaveLength = 8;
		props.indicatorWaveWidth = 2;
		binding.editor.setDiagnostics(dc);
		binding.editor.setEditable(true);
		binding.editor.setText(getCode());
		binding.editor.setEditorLanguage(new OMHLanguage(binding.editor));
		binding.editor.setColorScheme(ThemeUtils.getEditorScheme(this));
		binding.editor.subscribeEvent(ContentChangeEvent.class, new EventReceiver<ContentChangeEvent>(){
				@Override
				public void onReceive(ContentChangeEvent event, Unsubscribe unsubscribe) {
					dc.reset();
					CharStream charStream = CharStreams.fromString(event.getEditor().getText().toString());
					OMHLexer lexer = new OMHLexer(charStream);
					CommonTokenStream tokens = new CommonTokenStream(lexer);

					// Parse the input
					OMHParser parser = new OMHParser(tokens);
					parser.removeErrorListeners();
					
					ParseTree tree = parser.program();
					OMHAnalyzer analyzer = new OMHAnalyzer();
					parser.addErrorListener(new OMHSyntaxErrorListener(analyzer));
					analyzer.setReporter(new OMHAnalyzer.DiagnosticReporter(){
							@Override
							public void report(Diagnostic d) {
								dc.addDiagnostic(new DiagnosticRegion(Math.max(0,d.startIndex),Math.max(5,d.endIndex+1),DiagnosticRegion.SEVERITY_ERROR));
								binding.editor.setDiagnostics(dc);
							}
						});
						try{
							analyzer.visit(tree);
						}catch(Exception e){
							
						}
				}
			});
		binding.editor.subscribeEvent(SelectionChangeEvent.class, new EventReceiver<SelectionChangeEvent>(){
				@Override
				public void onReceive(SelectionChangeEvent event, Unsubscribe unsubscribe) {
					String str = (event.getLeft().getLine()+1)+":"+event.getLeft().getColumn();
					if(event.isSelected()){
						str+=" ("+(event.getRight().getLine()+1)+":"+event.getRight().getColumn()+")";
					}
					binding.txtCursorInfo.setText(str);

				}
			});
		
		
	}



	private void toast(final CharSequence msg) {
		runOnUiThread(new Runnable(){

				@Override
				public void run() {
					Toast.makeText(MainActivity.this, msg, 1).show();
				}
			});
	}

	private String getCode() {
		String code = sp.getString("code", readCodeFromAssets());
		return code;
	}

	private String readCodeFromAssets() {
		AssetManager am = getAssets();
		try {
			InputStreamReader in = new InputStreamReader(am.open("code.txt"));
			BufferedReader br = new BufferedReader(in);
			String line;
			StringBuffer sb = new StringBuffer();
			while ((line = br.readLine()) != null) {
				sb.append(line).append("\n");
			}
			return sb.toString();
		} catch (IOException e) {}
		return "";
	}

	@Override
	protected void onPause() {
		sp.edit().putString("code", binding.editor.getText().toString()).apply();
		super.onPause();
	}



	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.main_menu, menu);
		return super.onCreateOptionsMenu(menu);
	}
	
	

	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
		switch (item.getItemId()) {
			case R.id.item_run:
				RunActivity.run(MainActivity.this,binding.editor.getText().toString());
				break;
			case R.id.item_reset:
				String code = readCodeFromAssets();
				sp.edit().putString("code", code).apply();
				binding.editor.setText(code);
				break;
			case R.id.item_navigation_mode:
				binding.editor.setEditable(!binding.editor.isEditable());
				item.setIcon(binding.editor.isEditable() ? R.drawable.ic_edit : R.drawable.ic_eye);
				break;
		}
		return super.onOptionsItemSelected(item);
	}





}
