package dev.omar.codeeditor;

import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.MenuProvider;

import org.antlr.v4.runtime.tree.ParseTree;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import dev.omar.codeeditor.databinding.ActivityMainBinding;
import dev.omar.codeeditor.editor.OMHLanguage;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import dev.omar.codeeditor.interpreter.OMHCompiler;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import dev.omar.codeeditor.utils.ThemeUtils;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.EventReceiver;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.event.Unsubscribe;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticsContainer;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.DirectAccessProps;
import io.github.rosemoe.sora.widget.component.EditorCompletionAdapter;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SharedPreferences sp;
    private DiagnosticsContainer dc = new DiagnosticsContainer();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);
        initialize();
        initEditor();
        setupFab();
    }

    private void setupFab() {
        binding.fabRun.setOnClickListener(v -> RunActivity.run(MainActivity.this, binding.editor.getText().toString()));
    }

    private void initialize() {
        sp = getSharedPreferences("saved", 0);

    }

    private void initEditor() {
        final CodeEditor editor = binding.editor;
        DirectAccessProps props = binding.editor.getProps();
        props.indicatorWaveAmplitude = 4;
        props.indicatorWaveLength = 8;
        props.indicatorWaveWidth = 2;
        editor.setDiagnostics(dc);
        editor.setEditable(true);
        editor.setText(getCode());
        editor.setBlockLineEnabled(true);
        editor.setPinLineNumber(true);
        editor.setEditorLanguage(new OMHLanguage(binding.editor));
        editor.setColorScheme(ThemeUtils.getEditorScheme(this));
        editor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {

            dc.reset();
            ParseTree tree = OMHCompiler.compile(event.getEditor().getText().toString());
            OMHAnalyzer analyzer = new OMHAnalyzer();

            analyzer.setReporter(d -> {
                dc.addDiagnostic(new DiagnosticRegion(Math.max(0, d.startIndex), Math.max(5, d.endIndex + 1), DiagnosticRegion.SEVERITY_ERROR));
                editor.setDiagnostics(dc);
            });
            try {
                analyzer.visit(tree);
            } catch (Exception e) {

            }
        });
        editor.subscribeEvent(SelectionChangeEvent.class, (event, unsubscribe) -> {
            String str = (event.getLeft().getLine() + 1) + ":" + event.getLeft().getColumn();
            if (event.isSelected()) {
                str += " (" + (event.getRight().getLine() + 1) + ":" + event.getRight().getColumn() + ")";
            }
            binding.txtCursorInfo.setText(str);

        });


    }

    private String getCode() {
        String code = sp.getString("code", readCodeFromAssets());
        return code;
    }

    @NonNull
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
        } catch (IOException e) {
        }
        return "";
    }

    @Override
    protected void onPause() {
        sp.edit().putString("code", binding.editor.getText().toString()).apply();
        super.onPause();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu,menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item_run) {
            RunActivity.run(MainActivity.this, binding.editor.getText().toString());
        } else if (id == R.id.item_reset) {
            String code = readCodeFromAssets();
            sp.edit().putString("code", code).apply();
            binding.editor.setText(code);
        } else if (id == R.id.item_navigation_mode) {
            binding.editor.setEditable(!binding.editor.isEditable());
            item.setIcon(binding.editor.isEditable() ? R.drawable.ic_edit : R.drawable.ic_eye);
        } else if (id == R.id.item_about) {
            showAboutDialog();
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(getString(R.string.about_developer_label) + ": " + getString(R.string.about_developer_name) + "\n\n" + getString(R.string.about_app_description))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }



}
