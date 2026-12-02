package dev.omar.codeeditor;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;

import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;

import dev.omar.codeeditor.databinding.ActivityRunBinding;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import dev.omar.codeeditor.interpreter.OMHInterpreter;
import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;

public class RunActivity extends AppCompatActivity {

    public static final String TAG = "RunActivity";
    private ActivityRunBinding binding;
    private Handler mainHandler;
    private StringBuilder outputBuffer;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRunBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Output");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mainHandler = new Handler(Looper.getMainLooper());
        outputBuffer = new StringBuilder();

        final String code = getIntent().getStringExtra("code");
        if (code != null) {
            executeCode(code);
        }
    }

    private void executeCode(String code) {
        new Thread(() -> {
            try {
                CharStream charStream = CharStreams.fromString(code);
                OMHLexer lexer = new OMHLexer(charStream);
                CommonTokenStream tokens = new CommonTokenStream(lexer);

                OMHParser parser = new OMHParser(tokens);
                ParseTree tree = parser.program();

                OMHAnalyzer analyzer = new OMHAnalyzer();
                analyzer.setReporter(d -> appendOutput("[ERROR] (" + d.line + ":" + d.column + ") : " + d.message + "\n"));
                analyzer.visit(tree);

                if (analyzer.getDiagnostics().isEmpty()) {
                    OMHInterpreter interpreter = new OMHInterpreter();
                    interpreter.setOutputListener(line -> appendOutput(line + "\n"));
                    interpreter.visit(tree);
                }
            } catch (Exception e) {
                appendOutput("[EXCEPTION] " + e.getMessage() + "\n");
            }
        }).start();
    }

    private void appendOutput(String text) {
        mainHandler.post(() -> {
            outputBuffer.append(text);
            binding.editor.setText(outputBuffer.toString());
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public static void run(Context context, String code) {
        Intent intent = new Intent(context, RunActivity.class);
        intent.putExtra("code", code);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }
}
