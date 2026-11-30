---
name: omh-language-codeeditor
description: Instructions and architectural workflows for maintaining, extending, and customizing the OMH Custom Programming Language engine, Sora-Editor integration, ANTLR4 lexer/parser, AST analyzer, interpreter runtime, completion engine, and Material 3 theme schemes in this project.
---

# OMH Language & CodeEditor Developer Skill Guide

This skill guide outlines patterns, rules, and architectural guidelines for developing, extending, and customizing the OMH programming language engine and its Android code editor interface.

---

## 1. Project Module Overview

- **`:language` (Library Module)**:
  - Contains ANTLR4-generated lexer and parser (`omh.lang.lexer.*`).
  - AST node representations: `OMHLexer`, `OMHParser`, `OMHVisitor`, `OMHBaseVisitor`.

- **`:app` (Android Application Module)**:
  - **`dev.omar.codeeditor.editor`**: Sora CodeEditor integration (`OMHLanguage`), syntax highlighter (`CodeAnalyzer`), completion engine (`CompletionEngine`, `KeywordsCP`, `VarDeclCP`, `IdentifierCP`).
  - **`dev.omar.codeeditor.interpreter`**: Compiler entry point (`OMHCompiler`), semantic static analyzer (`OMHAnalyzer`), runtime execution engine (`OMHInterpreter`), diagnostic model (`Diagnostic`).
  - **`dev.omar.codeeditor.utils`**: Material 3 color schemes (`SchemeMaterial3`, `SchemeMTManager`, `ThemeUtils`).

---

## 2. Extending the OMH Language

When adding new language constructs, statements, or built-in functions to OMH, follow this 4-step pipeline:

### Step 1: Lexer & Parser Rules (`:language`)
- Update ANTLR tokens in `OMHLexer.java` / `OMHParser.java`.
- Regenerate or maintain AST contexts (e.g., `PrintExprContext`, `IdExprContext`, `VarDeclContext`).

### Step 2: Syntax Highlighting (`CodeAnalyzer.java`)
- Map token types in `CodeAnalyzer.tokenizeLine()` to sora-editor `EditorColorScheme` styles:
  ```java
  switch (token.getType()) {
      case OMHLexer.MY_NEW_KEYWORD:
          spans.add(Span.obtain(token.getStartIndex(), TextStyle.makeStyle(EditorColorScheme.KEYWORD)));
          break;
  }
  ```

### Step 3: Auto-Completion Suggestions (`KeywordsCP.java`)
- Add new keywords to `KeywordsCP.java` list of completion items so the autocompleter suggests them as the user types.

### Step 4: Analysis & Execution (`OMHAnalyzer.java` & `OMHInterpreter.java`)
- **Static Analysis**: Implement visitor in `OMHAnalyzer` to validate types or scope and emit `Diagnostic` errors via `DiagnosticReporter`.
- **Runtime Execution**: Implement visitor in `OMHInterpreter` to evaluate the AST node when executed in `RunActivity`.

---

## 3. Sora-Editor Theme & Scheme Customization

### Creating a Custom `EditorColorScheme`
To create a new editor color scheme:
1. Extend `io.github.rosemoe.sora.widget.schemes.EditorColorScheme`.
2. Override `applyDefault()` and set colors using `setColor(int key, int color)`.
3. Useful color key IDs:
   - `WHOLE_BACKGROUND`, `LINE_NUMBER_BACKGROUND`, `LINE_NUMBER`, `LINE_NUMBER_CURRENT`, `LINE_DIVIDER`
   - `TEXT_NORMAL`, `TEXT_SELECTED`, `SELECTED_TEXT_BACKGROUND`, `SELECTION_INSERT`, `SELECTION_HANDLE`
   - `KEYWORD`, `ANNOTATION`, `LITERAL`, `IDENTIFIER_VAR`, `FUNCTION_NAME`, `COMMENT`, `OPERATOR`
   - `COMPLETION_WND_BACKGROUND`, `COMPLETION_WND_CORNER`, `COMPLETION_WND_ITEM_CURRENT`

### Material 3 Integration (`SchemeMaterial3`)
- `SchemeMaterial3` dynamically extracts Material Design 3 theme tokens (`colorPrimary`, `colorSurface`, `colorOnSurface`, `colorTertiary`, `colorOutline`) using `MaterialColors.getColor(context, attr, defaultColor)`.
- Enable it in `ThemeUtils.java`:
  ```java
  public static EditorColorScheme getEditorScheme(Context context) {
      return new SchemeMaterial3(context);
  }
  ```

---

## 4. Diagnostics & Live Error Reporting

- `MainActivity` subscribes to Sora-Editor's `ContentChangeEvent`.
- On code change, `OMHCompiler.compile()` generates the parse tree.
- `OMHAnalyzer` inspects the tree and feeds errors to `DiagnosticsContainer`:
  ```java
  dc.addDiagnostic(new DiagnosticRegion(startIndex, endIndex, DiagnosticRegion.SEVERITY_ERROR));
  binding.editor.setDiagnostics(dc);
  ```

---

## 5. Build Verification

Always verify changes using Gradle tasks:
```bash
# Verify compilation of Java sources
./gradlew :app:compileDebugJavaWithJavac

# Build full debug APK
./gradlew :app:assembleDebug
```
