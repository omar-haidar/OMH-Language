package dev.omar.codeeditor;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import dev.omar.codeeditor.databinding.ActivityRunBinding;
import java.io.OutputStream;
import java.io.PrintStream;
import omh.lang.lexer.OMHLexer;
import omh.lang.lexer.OMHParser;
import org.antlr.v4.runtime.CharStream;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.tree.ParseTree;
import dev.omar.codeeditor.interpreter.OMHInterpreter;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import androidx.appcompat.app.AppCompatActivity;
import android.view.MenuItem;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import java.io.UnsupportedEncodingException;

public class RunActivity extends AppCompatActivity {

    public static final String TAG = "RunActivity";
    private ActivityRunBinding binding;
    private Handler mainHandler;
    private PrintStream originalOut;
    private PrintStream originalErr;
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

        // حفظ الـ streams الأصلية
        originalOut = System.out;
        originalErr = System.err;

        setupUI();

        final String code = getIntent().getStringExtra("code");
        
        CharStream charStream = CharStreams.fromString(code);
		OMHLexer lexer = new OMHLexer(charStream);
		CommonTokenStream tokens = new CommonTokenStream(lexer);

		// Parse the input
		OMHParser parser = new OMHParser(tokens);
		
		ParseTree tree = parser.program();
		
		OMHAnalyzer analyzer = new OMHAnalyzer();
		analyzer.setReporter(new OMHAnalyzer.DiagnosticReporter(){

				@Override
				public void report(Diagnostic d) {
					System.out.println("[ERROR] ("+d.line+":"+d.column+") : "+d.message);
				}
			});
		analyzer.visit(tree);
		if(analyzer.getDiagnostics().isEmpty()){
			OMHInterpreter interpreter = new OMHInterpreter();
			interpreter.visit(tree);
		}
		
		
    }

    private void setupUI() {
        
        redirectSystemOut();
        redirectSystemErr();

    }

    private void redirectSystemOut() {
		System.setOut(new PrintStream(new OutputStream() {
							  private java.io.ByteArrayOutputStream byteBuffer = new java.io.ByteArrayOutputStream();

							  @Override
							  public void write(int b) {
								  // نخزن البايت كما هو بدون تحويله لـ char فوراً
								  byteBuffer.write(b);

								  // إذا وصل سطر جديد، نقوم بتحويل كل ما جمعناه إلى نص UTF-8
								  if (b == '\n') {
									  processBuffer();
								  }
							  }

							  @Override
							  public void flush() {
								  processBuffer();
							  }

							  private void processBuffer() {
								  if (byteBuffer.size() > 0) {
									  try {
										  // هنا السحر: نحول كل البايتات المجتمعة دفعة واحدة باستخدام UTF-8
										  final String line = byteBuffer.toString("UTF-8");
										  byteBuffer.reset(); // تفريغ المخزن للمرة القادمة

										  mainHandler.post(new Runnable() {

												  @Override
												  public void run() {
													  outputBuffer.append(line);
													  binding.editor.setText(outputBuffer.toString());  
												  }
											  });
									  } catch (UnsupportedEncodingException e) {
										  e.printStackTrace();
									  }
								  }
							  }
						  }));
	}
	

    private void redirectSystemErr() {
        System.setErr(new PrintStream(new OutputStream() {
							  private StringBuilder errorBuffer = new StringBuilder();

							  @Override
							  public void write(int b) {
								  char c = (char) b;
								  errorBuffer.append(c);

								  if (c == '\n') {
									  final String errorLine = errorBuffer.toString();
									  errorBuffer.setLength(0);

									  mainHandler.post(new Runnable(){

											  @Override
											  public void run() {
												  String formattedError = "[ERROR] " + errorLine;
												  outputBuffer.append(formattedError);
												  binding.editor.setText(outputBuffer.toString());
												  //showToast("خطأ أثناء التنفيذ");
											  }
										  });
								  }
							  }
						  }));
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
