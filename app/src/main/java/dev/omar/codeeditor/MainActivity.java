package dev.omar.codeeditor;

import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomsheet.BottomSheetBehavior;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;

import dev.omar.codeeditor.databinding.ActivityMainBinding;
import dev.omar.codeeditor.editor.OMHLanguage;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import dev.omar.codeeditor.interpreter.OMHCompiler;
import dev.omar.codeeditor.interpreter.OMHInterpreter;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import dev.omar.codeeditor.utils.ThemeUtils;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticsContainer;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.DirectAccessProps;
import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private SharedPreferences sp;
    private DiagnosticsContainer dc = new DiagnosticsContainer();
    private BottomSheetBehavior<View> bottomSheetBehavior;
    private Handler mainHandler;
    private StringBuilder outputBuffer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        mainHandler = new Handler(Looper.getMainLooper());
        outputBuffer = new StringBuilder();

        initialize();
        initEditor();
        setupBottomSheet();
        setupRunAction();
        setupBackPress();
    }

    private void initialize() {
        sp = getSharedPreferences("saved", 0);
    }

    private void setupBottomSheet() {
        View sheetView = binding.getRoot().findViewById(R.id.bottom_sheet_layout);
        bottomSheetBehavior = BottomSheetBehavior.from(sheetView);
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);

        binding.bottomSheetExecution.btnCloseSheet.setOnClickListener(v -> bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN));
        binding.bottomSheetExecution.btnClearOutput.setOnClickListener(v -> {
            outputBuffer.setLength(0);
            binding.bottomSheetExecution.txtOutput.setText(R.string.ready_to_run);
        });
    }

    private void setupRunAction() {
        View.OnClickListener runListener = v -> executeCode();
        binding.fabRun.setOnClickListener(runListener);
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (bottomSheetBehavior != null && bottomSheetBehavior.getState() != BottomSheetBehavior.STATE_HIDDEN) {
                    bottomSheetBehavior.setState(BottomSheetBehavior.STATE_HIDDEN);
                } else {
                    setEnabled(false);
                    getOnBackPressedDispatcher().onBackPressed();
                }
            }
        });
    }

    private void executeCode() {
        outputBuffer.setLength(0);
        binding.bottomSheetExecution.txtOutput.setText("");
        bottomSheetBehavior.setState(BottomSheetBehavior.STATE_EXPANDED);

        final String code = binding.editor.getText().toString();

        // Run in background thread to avoid blocking UI
        new Thread(() -> {
            PrintStream originalOut = System.out;
            PrintStream originalErr = System.err;

            try {
                System.setOut(new PrintStream(new OutputStream() {
                    private final ByteArrayOutputStream byteBuffer = new ByteArrayOutputStream();

                    @Override
                    public void write(int b) {
                        byteBuffer.write(b);
                        if (b == '\n') {
                            flushBuffer();
                        }
                    }

                    @Override
                    public void flush() {
                        flushBuffer();
                    }

                    private void flushBuffer() {
                        if (byteBuffer.size() > 0) {
                            try {
                                final String line = byteBuffer.toString("UTF-8");
                                byteBuffer.reset();
                                mainHandler.post(() -> {
                                    outputBuffer.append(line);
                                    binding.bottomSheetExecution.txtOutput.setText(outputBuffer.toString());
                                    scrollToBottom();
                                });
                            } catch (UnsupportedEncodingException e) {
                                e.printStackTrace();
                            }
                        }
                    }
                }));

                System.setErr(new PrintStream(new OutputStream() {
                    private final StringBuilder errorBuffer = new StringBuilder();

                    @Override
                    public void write(int b) {
                        char c = (char) b;
                        errorBuffer.append(c);
                        if (c == '\n') {
                            final String errorLine = errorBuffer.toString();
                            errorBuffer.setLength(0);
                            mainHandler.post(() -> {
                                String formattedError = "[ERROR] " + errorLine;
                                outputBuffer.append(formattedError);
                                binding.bottomSheetExecution.txtOutput.setText(outputBuffer.toString());
                                scrollToBottom();
                            });
                        }
                    }
                }));

                CharStream charStream = CharStreams.fromString(code);
                OMHLexer lexer = new OMHLexer(charStream);
                CommonTokenStream tokens = new CommonTokenStream(lexer);

                OMHParser parser = new OMHParser(tokens);
                ParseTree tree = parser.program();

                OMHAnalyzer analyzer = new OMHAnalyzer();
                analyzer.setReporter(d -> System.out.println("[ERROR] (" + d.line + ":" + d.column + ") : " + d.message));
                analyzer.visit(tree);

                if (analyzer.getDiagnostics().isEmpty()) {
                    OMHInterpreter interpreter = new OMHInterpreter();
                    interpreter.visit(tree);
                }

            } catch (Exception e) {
                mainHandler.post(() -> {
                    outputBuffer.append("[EXCEPTION] ").append(e.getMessage()).append("\n");
                    binding.bottomSheetExecution.txtOutput.setText(outputBuffer.toString());
                    scrollToBottom();
                });
            } finally {
                System.setOut(originalOut);
                System.setErr(originalErr);
            }
        }).start();
    }

    private void scrollToBottom() {
        binding.bottomSheetExecution.outputScroll.post(() -> binding.bottomSheetExecution.outputScroll.fullScroll(View.FOCUS_DOWN));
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
        return sp.getString("code", readCodeFromAssets());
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
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item_run) {
            executeCode();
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
