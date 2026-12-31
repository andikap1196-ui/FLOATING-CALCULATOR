package id.andika.floatingcalculator;

public class Calculator {

    private String input;
    private int pos = -1;
    private int ch;

    public double calculate(String expression) {
        input = expression
            .replace("×","*")
            .replace("÷","/")
            .replace("−","-")
            .replace(" ","");

        pos = -1;
        nextChar();

        double result = parseExpression();

        if (pos < input.length())
            throw new RuntimeException("Invalid expression");

        if (!Double.isFinite(result))
            throw new ArithmeticException("Invalid result");

        return result;
    }

    void nextChar() {
        ch = (++pos < input.length())
            ? input.charAt(pos) : -1;
    }

    boolean eat(int charToEat) {
        while (ch == ' ') nextChar();

        if (ch == charToEat) {
            nextChar();
            return true;
        }
        return false;
    }

    double parseExpression() {
        double x = parseTerm();

        while (true) {
            if (eat('+')) x += parseTerm();
            else if (eat('-')) x -= parseTerm();
            else return x;
        }
    }

    double parseTerm() {
        double x = parseFactor();

        while (true) {
            if (eat('*')) x *= parseFactor();
            else if (eat('/')) {
                double y = parseFactor();
                if (y == 0) throw new ArithmeticException("Division by zero");
                x /= y;
            }
            else return x;
        }
    }

    double parseFactor() {
        if (eat('+')) return parseFactor();
        if (eat('-')) return -parseFactor();

        double x;
        int start = pos;

        if (eat('(')) {
            x = parseExpression();
            if (!eat(')')) throw new RuntimeException("Missing )");
        } else if ((ch >= '0' && ch <= '9') || ch == '.') {
            while ((ch >= '0' && ch <= '9') || ch == '.')
                nextChar();

            x = Double.parseDouble(input.substring(start, pos));
        } else {
            throw new RuntimeException("Invalid expression");
        }

        while (eat('%')) x /= 100.0;

        return x;
    }
}
