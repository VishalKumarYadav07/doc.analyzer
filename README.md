# DocumentAnalyzer — File Size Calculator for Documents

A Java Swing desktop app that analyzes `.txt` and `.pdf` documents and displays
rich statistics in a dark, polished UI.

---

## How to Compile & Run

**Requirements:** Java JDK 11 or later

```bash
# Compile
javac DocumentAnalyzer.java

# Run
java DocumentAnalyzer
```

On Windows (double-click alternative), create a `run.bat`:
```bat
javac DocumentAnalyzer.java && java DocumentAnalyzer
pause
```

---

## Features

| Feature | Details |
|---|---|
| **File Selection** | Browse for `.txt` or `.pdf` files via a file chooser dialog |
| **File Size** | Displayed in B / KB / MB / GB automatically |
| **Word Count** | Splits on whitespace, handles multi-line content |
| **Character Count** | Total characters + characters excluding spaces |
| **Line Count** | Number of lines in the document |
| **Sentence Count** | Approximate count by `.!?` delimiters |
| **Longest Word** | The longest alphabetic token in the document |
| **Average Word Length** | Mean character count per word |
| **Unique Words** | Distinct lowercased words (punctuation stripped) |
| **Paragraph Count** | Blocks separated by blank lines |
| **Document Preview** | First 600 characters shown in a scrollable pane |

---

## PDF Support Notes

The built-in PDF extractor uses a naive approach suitable for simple/text-based PDFs.
For full PDF support (scanned docs, complex layouts), integrate **Apache PDFBox**:

1. Download `pdfbox-app-3.x.x.jar` from https://pdfbox.apache.org
2. Replace the `extractPdfText()` method body with:

```java
try (PDDocument doc = Loader.loadPDF(file)) {
    PDFTextStripper stripper = new PDFTextStripper();
    return stripper.getText(doc);
}
```

3. Compile with the jar on the classpath:
```bash
javac -cp pdfbox-app-3.x.x.jar DocumentAnalyzer.java
java  -cp .:pdfbox-app-3.x.x.jar DocumentAnalyzer
```

---

## Project Structure

```
DocumentAnalyzer.java    ← Single-file application (all code here)
README.md                ← This file
```

All UI components, logic, and custom Swing renderers are in one file for
beginner-friendliness. Refactor into packages as the project grows.
