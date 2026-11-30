# OMH Language & CodeEditor

A feature-rich Android Code Editor application for the **OMH Custom Programming Language**, built with **Rosemoe Sora-Editor**, **ANTLR4**, and **Material Design 3**.

> [!NOTE]
> **Learning & Tutorial Project**: This project is designed for learning, educational, and tutorial purposes.

---

## 🚀 Features

- **Material 3 UI**: Full Material Design 3 styling generated from seed color `#3860AF`, featuring light and dark themes, custom toolbar, and refined typography.
- **Advanced Code Editor**: Powered by `sora-editor` with custom tokenizers, real-time syntax highlighting, line numbers, active line indicators, and auto-completion.
- **ANTLR4 Language Parser**: Custom grammar with ANTLR4-generated lexer, parser, and AST visitor framework.
- **Static Analyzer & Diagnostics**: Live error detection with wave indicator regions mapped directly onto the code editor canvas.
- **Auto-Completion Engine**: Intelligent context-aware autocompletion for keywords (`var`, `val`, `int`, `double`, `string`, `bool`) and scope-bound variable identifiers.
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
└── language/             # OMH Language Core Library module
    └── src/main/java/omh/lang/lexer/
        ├── OMHLexer.java     # Generated ANTLR4 Lexer
        ├── OMHParser.java    # Generated ANTLR4 Parser & AST Nodes
        ├── OMHVisitor.java   # AST Visitor Interface
        └── OMHBaseVisitor.java
```

---

## 📝 OMH Language Syntax Overview

OMH is a clean, statically typed scripting language:

### Variable Declarations
```omh
# Mutable variable declaration
var x:int = 1
var name:string = "OMH Language"

# Immutable constant declaration
val checked:bool = true
val pi:double = 3.14159
```

### Arithmetic & Expressions
```omh
var a:int = 10
var b:int = 20
result:double = ((a + b) / 2)
```

### Built-in Output Functions
```omh
println(result)
printMoj3s()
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
- **Android SDK**: `compileSdk = 36`, `minSdkVersion = 21`, `targetSdkVersion = 34`
- **Gradle**: 8.x / 9.x

### Build Commands
```bash
# Compile Debug APK
./gradlew :app:assembleDebug

# Run unit / integration tasks
./gradlew :app:compileDebugJavaWithJavac
```

---

## 📄 License
Created by **OMAR HAIDAR**.
Distributed under project licenses.
