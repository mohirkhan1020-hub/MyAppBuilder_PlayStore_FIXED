package com.myappbuilder.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class CodeDiagnosticsEngine {

    public static class CodeIssue {
        public final int lineNumber;
        public final String severity;
        public final String message;

        public CodeIssue(int lineNumber, String severity, String message) {
            this.lineNumber = lineNumber;
            this.severity = severity;
            this.message = message;
        }

        @Override
        public String toString() {
            return "[" + severity + "] Line " + lineNumber + ": " + message;
        }
    }

    public static String autoFixAndFormat(String fileName, String code) {
        if (code == null) return "";
        String[] lines = code.split("\n", -1);
        StringBuilder out = new StringBuilder();
        int indent = 0;

        for (int i = 0; i < lines.length; i++) {
            String trimmed = lines[i].trim();
            if (trimmed.isEmpty()) {
                out.append("\n");
                continue;
            }

            if (trimmed.startsWith("}")) indent = Math.max(0, indent - 1);

            if (fileName.endsWith(".java")) {
                // Fix broken HTML-stripped generics
                trimmed = trimmed.replaceAll("^([A-Za-z0-9_]+)>", "$1<Object>");
                boolean isComment = trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("@");
                boolean isBlock = trimmed.endsWith("{") || trimmed.endsWith("}") || trimmed.endsWith(";") || trimmed.endsWith(":") || trimmed.endsWith(",");
                boolean isHeader = trimmed.startsWith("if") || trimmed.startsWith("else") || trimmed.startsWith("for") || trimmed.startsWith("while") || trimmed.startsWith("switch") || trimmed.startsWith("try") || trimmed.startsWith("catch") || trimmed.startsWith("public ") || trimmed.startsWith("private ") || trimmed.startsWith("protected ");
                if (!isComment && !isBlock && !isHeader) {
                    trimmed = trimmed + ";";
                }
            }

            for (int s = 0; s < indent; s++) out.append("    ");
            out.append(trimmed).append("\n");

            if (trimmed.endsWith("{")) indent++;
        }
        return out.toString().trim();
    }

    public static List<CodeIssue> analyzeCode(String fileName, String code) {
        List<CodeIssue> issues = new ArrayList<>();
        if (code == null || code.trim().isEmpty()) {
            issues.add(new CodeIssue(1, "WARNING", "File is empty."));
            return issues;
        }
        String[] lines = code.split("\n", -1);
        if (fileName.endsWith(".java")) analyzeJava(lines, issues);
        else if (fileName.endsWith(".xml")) analyzeXml(lines, issues);
        else if (fileName.endsWith(".gradle")) analyzeBraces(lines, issues);
        return issues;
    }

    private static void analyzeJava(String[] lines, List<CodeIssue> issues) {
        boolean hasPackage = false;
        boolean hasClass = false;
        for (int i = 0; i < lines.length; i++) {
            int lineNum = i + 1;
            String trimmed = lines[i].trim();
            if (trimmed.isEmpty() || trimmed.startsWith("//") || trimmed.startsWith("/*") || trimmed.startsWith("*") || trimmed.startsWith("@")) continue;
            if (trimmed.startsWith("package ")) hasPackage = true;
            if (trimmed.contains("class ") || trimmed.contains("interface ") || trimmed.contains("enum ")) hasClass = true;
            if (trimmed.matches("^[A-Za-z0-9_]+>.*")) {
                issues.add(new CodeIssue(lineNum, "ERROR", "Syntax error: Missing opening '<' in generic type."));
            }
            boolean isBlock = trimmed.endsWith("{") || trimmed.endsWith("}") || trimmed.endsWith(";") || trimmed.endsWith(":") || trimmed.endsWith(",");
            boolean isHeader = trimmed.startsWith("if") || trimmed.startsWith("else") || trimmed.startsWith("for") || trimmed.startsWith("while") || trimmed.startsWith("switch") || trimmed.startsWith("try") || trimmed.startsWith("catch") || trimmed.startsWith("public ") || trimmed.startsWith("private ") || trimmed.startsWith("protected ");
            if (!isBlock && !isHeader) {
                issues.add(new CodeIssue(lineNum, "ERROR", "';' expected at end of statement (Tap Auto-Fix)."));
            }
        }
        if (!hasPackage) issues.add(new CodeIssue(1, "WARNING", "Missing 'package' declaration."));
        if (!hasClass) issues.add(new CodeIssue(1, "ERROR", "No 'class' or 'interface' definition found."));
        analyzeBraces(lines, issues);
    }

    private static void analyzeXml(String[] lines, List<CodeIssue> issues) {
        for (int i = 0; i < lines.length; i++) {
            int open = 0, close = 0;
            for (char c : lines[i].toCharArray()) {
                if (c == '<') open++;
                if (c == '>') close++;
            }
            if (open != close) issues.add(new CodeIssue(i + 1, "ERROR", "Unclosed XML tag bracket."));
        }
    }

    private static void analyzeBraces(String[] lines, List<CodeIssue> issues) {
        Stack<Integer> curly = new Stack<>();
        Stack<Integer> paren = new Stack<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            boolean inStr = false;
            for (int j = 0; j < line.length(); j++) {
                char c = line.charAt(j);
                if (c == '"' && (j == 0 || line.charAt(j - 1) != '\\')) inStr = !inStr;
                if (inStr) continue;
                if (c == '{') curly.push(i + 1);
                else if (c == '}') {
                    if (curly.isEmpty()) issues.add(new CodeIssue(i + 1, "ERROR", "Unexpected '}'."));
                    else curly.pop();
                } else if (c == '(') paren.push(i + 1);
                else if (c == ')') {
                    if (paren.isEmpty()) issues.add(new CodeIssue(i + 1, "ERROR", "Unexpected ')'."));
                    else paren.pop();
                }
            }
        }
        while (!curly.isEmpty()) issues.add(new CodeIssue(curly.pop(), "ERROR", "Unclosed '{'."));
        while (!paren.isEmpty()) issues.add(new CodeIssue(paren.pop(), "ERROR", "Unclosed '('."));
    }
}
