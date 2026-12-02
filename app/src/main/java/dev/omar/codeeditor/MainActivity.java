package dev.omar.codeeditor;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textview.MaterialTextView;

import dev.omar.codeeditor.databinding.ActivityMainBinding;
import dev.omar.codeeditor.editor.OMHLanguage;
import dev.omar.codeeditor.editor.scheme.SchemeMaterial3;
import dev.omar.codeeditor.viewmodel.MainViewModel;
import io.github.rosemoe.sora.event.ContentChangeEvent;
import io.github.rosemoe.sora.event.SelectionChangeEvent;
import io.github.rosemoe.sora.widget.CodeEditor;
import io.github.rosemoe.sora.widget.DirectAccessProps;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private MainViewModel viewModel;

    private BottomSheetDialog executionBottomSheetDialog;
    private MaterialTextView txtOutput;
    private android.widget.ScrollView outputScroll;
    private boolean isSettingTextFromViewModel = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setSupportActionBar(binding.toolbar);

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        initEditor();
        setupBottomSheetDialog();
        setupActions();
        observeViewModel();
    }

    private void initEditor() {
        CodeEditor editor = binding.editor;
        DirectAccessProps props = editor.getProps();
        props.indicatorWaveAmplitude = 4;
        props.indicatorWaveLength = 8;
        props.indicatorWaveWidth = 2;
        editor.setEditable(true);
        editor.setBlockLineEnabled(true);
        editor.setPinLineNumber(true);
        editor.setEditorLanguage(new OMHLanguage(editor));
        editor.setColorScheme(new SchemeMaterial3(this));

        binding.gutterView.attachEditor(editor);
        binding.gutterView.setOnBreakpointClickListener((line, isAdded) ->
            android.widget.Toast.makeText(this, "Breakpoint " + (isAdded ? "added" : "removed") + " at line " + (line + 1), android.widget.Toast.LENGTH_SHORT).show()
        );

        editor.subscribeEvent(ContentChangeEvent.class, (event, unsubscribe) -> {
            if (!isSettingTextFromViewModel) {
                String code = event.getEditor().getText().toString();
                viewModel.onCodeChanged(code);
            }
        });

        editor.subscribeEvent(SelectionChangeEvent.class, (event, unsubscribe) ->
            viewModel.updateCursorInfo(
                    event.getLeft().getLine(),
                    event.getLeft().getColumn(),
                    event.getRight().getLine(),
                    event.getRight().getColumn(),
                    event.isSelected()
            )
        );
    }

    private void setupBottomSheetDialog() {
        executionBottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.layout_execution_bottom_sheet, binding.getRoot(), false);
        executionBottomSheetDialog.setContentView(sheetView);

        txtOutput = sheetView.findViewById(R.id.txt_output);
        outputScroll = sheetView.findViewById(R.id.output_scroll);

        MaterialButton btnClose = sheetView.findViewById(R.id.btn_close_sheet);
        MaterialButton btnClear = sheetView.findViewById(R.id.btn_clear_output);

        if (btnClose != null) {
            btnClose.setOnClickListener(v -> executionBottomSheetDialog.dismiss());
        }

        if (btnClear != null) {
            btnClear.setOnClickListener(v -> viewModel.clearExecutionOutput());
        }
    }

    private void setupActions() {
        binding.fabRun.setOnClickListener(v -> {
            String code = binding.editor.getText().toString();
            viewModel.executeCode(code);
        });
    }

    private void observeViewModel() {
        viewModel.getCodeState().observe(this, code -> {
            if (code != null && !code.equals(binding.editor.getText().toString())) {
                isSettingTextFromViewModel = true;
                binding.editor.setText(code);
                isSettingTextFromViewModel = false;
            }
        });

        viewModel.getExecutionOutput().observe(this, output -> {
            if (txtOutput != null) {
                if (output == null || output.isEmpty()) {
                    txtOutput.setText(R.string.ready_to_run);
                } else {
                    txtOutput.setText(output);
                }
            }
            scrollToBottom();
        });

        viewModel.getIsExecuting().observe(this, isExecuting -> {
            binding.fabRun.setEnabled(!isExecuting);
        });

        viewModel.getShowExecutionSheet().observe(this, show -> {
            if (Boolean.TRUE.equals(show)) {
                if (executionBottomSheetDialog != null && !executionBottomSheetDialog.isShowing()) {
                    executionBottomSheetDialog.show();
                }
            }
        });

        viewModel.getDiagnosticsState().observe(this, diagnostics -> {
            if (diagnostics != null) {
                binding.editor.setDiagnostics(diagnostics);
            }
        });

        viewModel.getCursorInfoState().observe(this, cursorInfo -> {
            if (cursorInfo != null) {
                binding.txtCursorInfo.setText(cursorInfo);
            }
        });

        viewModel.getIsEditableState().observe(this, isEditable -> {
            if (isEditable != null) {
                binding.editor.setEditable(isEditable);
                invalidateOptionsMenu();
            }
        });
    }

    private void scrollToBottom() {
        if (outputScroll != null) {
            outputScroll.post(() -> outputScroll.fullScroll(View.FOCUS_DOWN));
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        viewModel.saveCode(binding.editor.getText().toString());
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem navItem = menu.findItem(R.id.item_navigation_mode);
        if (navItem != null) {
            boolean isEditable = binding.editor.isEditable();
            navItem.setIcon(isEditable ? R.drawable.ic_edit : R.drawable.ic_eye);
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.item_run) {
            viewModel.executeCode(binding.editor.getText().toString());
            return true;
        } else if (id == R.id.item_reset) {
            viewModel.resetCode();
            return true;
        } else if (id == R.id.item_navigation_mode) {
            viewModel.toggleEditable();
            return true;
        } else if (id == R.id.item_about) {
            showAboutDialog();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showAboutDialog() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.about_title)
                .setMessage(getString(R.string.about_developer_label) + ": " + getString(R.string.about_developer_name) + "\n\n" + getString(R.string.about_app_description))
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }
}
