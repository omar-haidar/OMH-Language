package dev.omar.codeeditor.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import dev.omar.codeeditor.data.CodeRepository;
import dev.omar.codeeditor.interpreter.OMHAnalyzer;
import dev.omar.codeeditor.interpreter.OMHCompiler;
import dev.omar.codeeditor.interpreter.OMHInterpreter;
import dev.omar.codeeditor.interpreter.diagnostic.Diagnostic;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticDetail;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticRegion;
import io.github.rosemoe.sora.lang.diagnostic.DiagnosticsContainer;

public class MainViewModel extends AndroidViewModel {

    private final CodeRepository repository;
    private final ExecutorService executorService;

    private final MutableLiveData<String> codeState = new MutableLiveData<>();
    private final MutableLiveData<String> executionOutput = new MutableLiveData<>("");
    private final MutableLiveData<Boolean> isExecuting = new MutableLiveData<>(false);
    private final MutableLiveData<DiagnosticsContainer> diagnosticsState = new MutableLiveData<>(new DiagnosticsContainer());
    private final MutableLiveData<String> cursorInfoState = new MutableLiveData<>("1:0");
    private final MutableLiveData<Boolean> isEditableState = new MutableLiveData<>(true);
    private final MutableLiveData<Boolean> showExecutionSheet = new MutableLiveData<>(false);

    private final StringBuilder outputBuffer = new StringBuilder();

    public MainViewModel(@NonNull Application application) {
        super(application);
        this.repository = new CodeRepository(application);
        this.executorService = Executors.newSingleThreadExecutor();
        loadInitialCode();
    }

    public LiveData<String> getCodeState() {
        return codeState;
    }

    public LiveData<String> getExecutionOutput() {
        return executionOutput;
    }

    public LiveData<Boolean> getIsExecuting() {
        return isExecuting;
    }

    public LiveData<DiagnosticsContainer> getDiagnosticsState() {
        return diagnosticsState;
    }

    public LiveData<String> getCursorInfoState() {
        return cursorInfoState;
    }

    public LiveData<Boolean> getIsEditableState() {
        return isEditableState;
    }

    public LiveData<Boolean> getShowExecutionSheet() {
        return showExecutionSheet;
    }

    public void loadInitialCode() {
        String savedCode = repository.getSavedCode();
        codeState.setValue(savedCode);
        analyzeDiagnosticsAsync(savedCode);
    }

    public void onCodeChanged(String newCode) {
        saveCode(newCode);
        analyzeDiagnosticsAsync(newCode);
    }

    public void saveCode(String code) {
        repository.saveCode(code);
    }

    public void resetCode() {
        String templateCode = repository.resetCode();
        codeState.setValue(templateCode);
        analyzeDiagnosticsAsync(templateCode);
    }

    public void toggleEditable() {
        Boolean current = isEditableState.getValue();
        isEditableState.setValue(current == null || !current);
    }

    public void updateCursorInfo(int line, int col, int selLine, int selCol, boolean isSelected) {
        StringBuilder sb = new StringBuilder();
        sb.append(line + 1).append(":").append(col);
        if (isSelected) {
            sb.append(" (").append(selLine + 1).append(":").append(selCol).append(")");
        }
        cursorInfoState.setValue(sb.toString());
    }

    public void clearExecutionOutput() {
        outputBuffer.setLength(0);
        executionOutput.setValue("");
    }

    public void executeCode(String code) {
        if (Boolean.TRUE.equals(isExecuting.getValue())) {
            return;
        }

        clearExecutionOutput();
        isExecuting.setValue(true);
        showExecutionSheet.setValue(true);

        executorService.execute(() -> {
            try {
                OMHCompiler.CompileResult compileResult = OMHCompiler.compileWithDiagnostics(code);
                OMHAnalyzer analyzer = new OMHAnalyzer();
                List<Diagnostic> diagnostics = analyzer.analyze(compileResult.tree, compileResult.syntaxDiagnostics);

                boolean hasError = false;
                for (Diagnostic d : diagnostics) {
                    if (d.severity == Diagnostic.Severity.ERROR) {
                        hasError = true;
                        appendOutput("[ERROR] (" + d.line + ":" + d.column + ") : " + d.message + "\n");
                    }
                }

                if (!hasError) {
                    OMHInterpreter interpreter = new OMHInterpreter();
                    interpreter.setOutputListener(line -> appendOutput(line + "\n"));
                    interpreter.visit(compileResult.tree);
                }
            } catch (Exception e) {
                appendOutput("[EXCEPTION] " + e.getMessage() + "\n");
            } finally {
                isExecuting.postValue(false);
            }
        });
    }

    private void appendOutput(String text) {
        synchronized (outputBuffer) {
            outputBuffer.append(text);
            executionOutput.postValue(outputBuffer.toString());
        }
    }

    public void analyzeDiagnosticsAsync(String code) {
        executorService.execute(() -> {
            DiagnosticsContainer container = new DiagnosticsContainer();
            try {
                OMHCompiler.CompileResult compileResult = OMHCompiler.compileWithDiagnostics(code);
                OMHAnalyzer analyzer = new OMHAnalyzer();
                List<Diagnostic> diagnostics = analyzer.analyze(compileResult.tree, compileResult.syntaxDiagnostics);

                for (Diagnostic d : diagnostics) {
                    int start = Math.max(0, d.startIndex);
                    int end = Math.max(start + 1, d.endIndex + 1);
                    short severity = DiagnosticRegion.SEVERITY_ERROR;
                    if (d.severity == Diagnostic.Severity.WARNING) {
                        severity = DiagnosticRegion.SEVERITY_WARNING;
                    } else if (d.severity == Diagnostic.Severity.INFO) {
                        severity = DiagnosticRegion.SEVERITY_TYPO;
                    }
                    DiagnosticRegion region = new DiagnosticRegion(start, end, severity);
                    region.detail = new DiagnosticDetail(d.message, null, null, null);
                    container.addDiagnostic(region);
                }
            } catch (Exception ignored) {
            }
            diagnosticsState.postValue(container);
        });
    }

    @Override
    protected void onCleared() {
        super.onCleared();
        executorService.shutdown();
    }
}
