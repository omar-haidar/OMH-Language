# OMH Language & CodeEditor

> **Author**: Omar Haidar  
> **App**: OMH Custom Language Android IDE & CodeEditor  
> **Powered by**: Rosemoe Sora-Editor (`v0.23.6`), ANTLR4, & Material Design 3

---

## 💡 About OMH Language

**OMH** is a lightweight, statically-typed custom programming language designed for Android. It provides a rich set of features including explicit variable mutability (`var` vs `val`), strong type checking (`int`, `double`, `string`, `bool`), arithmetic expressions with operator precedence, and built-in diagnostic error reporting.

### Quick Code Preview (OMH Syntax)
```omh
// ==========================================
// OMH Programming Language - Quick Tutorial
// Author: Omar Haidar
// ==========================================

// 1. Variable Declarations (var = mutable, val = immutable)
var score:int = 100
var username:string = "OmarHaidar"
val pi:double = 3.14159
val isEnabled:bool = true

// 2. Arithmetic & Expressions
var bonus:int = 50
var totalScore:double = ((score + bonus) / pi)

// 3. Built-in Functions & Output
println("=== OMH Execution Output ===")
println(username)
println(totalScore)
printMoj3s()
```

---

## 🚀 App Features

- **Material 3 UI**: Full Material Design 3 styling generated from seed color `#3860AF`, featuring light and dark themes, custom toolbar, and refined typography.
- **Advanced Code Editor**: Powered by `sora-editor` with custom tokenizers, real-time syntax highlighting, line numbers, active line indicators, diagnostics tooltips, and robust Java-like auto-completion.
- **ANTLR4 Language Parser**: Custom grammar with ANTLR4-generated lexer, parser, and AST visitor framework.
- **Static Analyzer & Diagnostics**: Live error detection with wave indicator regions mapped directly onto the code editor canvas and interactive error popups.
- **Auto-Completion Engine**: Intelligent context-aware autocompletion for keywords (`var`, `val`, `int`, `double`, `string`, `bool`, `true`, `false`) and scope-bound variable identifiers.
- **Execution Sandbox**: Dedicated output console (`RunActivity`) that captures stdout/stderr output from the `OMHInterpreter` runtime.

---

## 🛠 Project Architecture

The project is structured into two Gradle sub-projects:

```
OMH-Language/
├── app/                  # Main Android Application module
│   └── src/main/java/dev/omar/codeeditor/
│       ├── editor/       # Sora-Editor binding, tokenizer (CodeAnalyzer), completion engine
│       ├── interpreter/  # OMH Compiler, static Analyzer, Diagnostic reporter, Interpreter runtime
│       ├── utils/        # Material 3 color schemes (SchemeMaterial3, SchemeMTManager, ThemeUtils)
│       ├── MainActivity.java
│       └── RunActivity.java
│
└── lexer/                # OMH Language Core ANTLR4 Library module
    └── src/main/java/omh/lang/lexer/
        ├── OMHLexer.java     # Generated ANTLR4 Lexer
        ├── OMHParser.java    # Generated ANTLR4 Parser & AST Nodes
        ├── OMHVisitor.java   # AST Visitor Interface
        └── OMHBaseVisitor.java
```

---

## 🎨 Theme Customization

The editor supports customizable theme color schemes:
- **`SchemeMaterial3`**: Dynamically maps to Material 3 system tokens and adapts to dynamic Android colors (Android 12+ Monet).
- **`SchemeMTManager`**: Dark code editor theme inspired by MT Manager text editor aesthetics.

---

## ⚙️ Building & Running

### Requirements
- **JDK**: Version 17 or higher
- **Android SDK**: `compileSdk = 36`, `minSdkVersion = 23`, `targetSdkVersion = 34`
- **Gradle**: 8.x / 9.x

### Build Commands
```bash
# Compile Debug APK
./gradlew :app:assembleDebug

# Run Java compilation checks
./gradlew :app:compileDebugJavaWithJavac
```

---

## 📄 License & Credits
Created by **Omar Haidar**.  
Educational and tutorial project distributed under open source terms.
