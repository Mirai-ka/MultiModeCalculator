package com.example.calulator;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import net.objecthunter.exp4j.function.Function;

import java.math.BigInteger;
import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MainActivity extends AppCompatActivity {

    private FrameLayout calculatorContainer;
    private TextView tvDisplay, tvExpression;
    private String currentExpression = "";
    private View currentView;

    private static final int MODE_SIMPLE = 0;
    private static final int MODE_ENGINEER = 1;
    private static final int MODE_PROGRAMMER = 2;
    private int currentMode = MODE_SIMPLE;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setTitle("Григорьева - калькулятор");
        setContentView(R.layout.activity_main);

        calculatorContainer = findViewById(R.id.calculatorContainer);
        tvDisplay = findViewById(R.id.tvDisplay);
        tvExpression = findViewById(R.id.tvExpression);

        switchToMode(MODE_SIMPLE); // по умолчанию обычный
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.calculator_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_standard) {
            switchToMode(MODE_SIMPLE);
            return true;
        }
        if (item.getItemId() == R.id.menu_engineer) {
            switchToMode(MODE_ENGINEER);
            return true;
        }
        if (item.getItemId() == R.id.menu_programmer) {
            switchToMode(MODE_PROGRAMMER);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void switchToMode(int mode) {
        currentMode = mode;
        currentExpression = "";
        tvExpression.setText("");
        tvDisplay.setText("0");

        calculatorContainer.removeAllViews();

        int layout = mode == MODE_SIMPLE ? R.layout.calculator_simple :
                mode == MODE_ENGINEER ? R.layout.calculator_engineer :
                        R.layout.calculator_programmer;

        currentView = getLayoutInflater().inflate(layout, calculatorContainer, false);
        calculatorContainer.addView(currentView);
        setupButtons();
    }

    private void setupButtons() {
        View v = currentView;

        // Общие цифры и точка
        int[] digits = {R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot};
        for (int id : digits) {
            View maybe = v.findViewById(id);
            if (maybe instanceof Button) {
                Button b = (Button) maybe;
                b.setOnClickListener(view -> append(((Button) view).getText().toString()));
            }
        }

        // Операторы общие
        clickIfExists(v, R.id.btnAdd, " + ");
        clickIfExists(v, R.id.btnSub, " - ");
        clickIfExists(v, R.id.btnMul, " * ");
        clickIfExists(v, R.id.btnDiv, " / ");
        clickIfExists(v, R.id.btnEquals, null); // = отдельно

        // Режим инженерный
        if (currentMode == MODE_ENGINEER) {
            clickIfExists(v, R.id.btnSin, "sin(");
            clickIfExists(v, R.id.btnCos, "cos(");
            clickIfExists(v, R.id.btnTan, "tan(");
            clickIfExists(v, R.id.btnSqrt, "sqrt(");
            clickIfExists(v, R.id.btnPow, "^");
            clickIfExists(v, R.id.btnLeftParen, "(");
            clickIfExists(v, R.id.btnRightParen, ")");
            clickIfExists(v, R.id.btnPi, "pi");
            View back = v.findViewById(R.id.btnBackspace);
            if (back != null) back.setOnClickListener(vv -> backspace());
            View clear = v.findViewById(R.id.btnClear);
            if (clear != null) clear.setOnClickListener(vv -> clear());
        }

        // Режим программист
        if (currentMode == MODE_PROGRAMMER) {
            // hex buttons A-B: ensure IDs exist in layout
            clickIfExists(v, R.id.btnA, "A");
            clickIfExists(v, R.id.btnB, "B");
            clickIfExists(v, R.id.btnC, "C");
            clickIfExists(v, R.id.btnD, "D");
            clickIfExists(v, R.id.btnE, "E");

            // bitwise and shifts
            View and = v.findViewById(R.id.btnAnd);
            if (and != null) and.setOnClickListener(vv -> append(" & "));
            View or = v.findViewById(R.id.btnOr);
            if (or != null) or.setOnClickListener(vv -> append(" | "));
            View xor = v.findViewById(R.id.btnXor);
            if (xor != null) xor.setOnClickListener(vv -> append(" ^ "));
            View not = v.findViewById(R.id.btnNot);
            if (not != null) not.setOnClickListener(vv -> append("~"));

            View back = v.findViewById(R.id.btnBackspace);
            if (back != null) back.setOnClickListener(vv -> backspace());
            View clear = v.findViewById(R.id.btnClear);
            if (clear != null) clear.setOnClickListener(vv -> clear());
        }

        // Кнопка =
        View eq = v.findViewById(R.id.btnEquals);
        if (eq instanceof Button) ((Button) eq).setOnClickListener(vv -> calculate());
    }

    private void clickIfExists(View parent, int id, String text) {
        View maybe = parent.findViewById(id);
        if (maybe instanceof Button) {
            Button b = (Button) maybe;
            b.setOnClickListener(v -> {
                if (text == null) calculate();
                else append(text);
            });
        }
    }

    private void append(String s) {
        currentExpression += s;
        tvExpression.setText(currentExpression);
        tvDisplay.setText(currentExpression);
    }

    private void backspace() {
        if (!currentExpression.isEmpty()) {
            // удаляем по символу (удобнее для hex и т.д.)
            currentExpression = currentExpression.substring(0, currentExpression.length() - 1);
            updateDisplay();
        }
    }

    private void clear() {
        currentExpression = "";
        updateDisplay();
    }

    private void updateDisplay() {
        tvExpression.setText(currentExpression);
        tvDisplay.setText(currentExpression.isEmpty() ? "0" : currentExpression);
    }

    private void calculate() {
        if (currentMode == MODE_PROGRAMMER) {
            calculateProgrammer();
        } else {
            calculateNormal();
        }
    }

    // --- ENGINEER / SIMPLE using exp4j with pow function ---
    private void calculateNormal() {
        try {
            String expr = currentExpression
                    .replace("×", "*").replace("÷", "/").replace("−", "-")
                    .replace("π", String.valueOf(Math.PI))
                    .replace("pi", String.valueOf(Math.PI));

            // Преобразуем выражения с ^ в pow(a,b) — простой способ: заменяем a^b (числа или скобки/функции) на pow(a,b)
            // Регекс не идеален для всех случаев, но покрывает стандартные a^b и (..)^b и a^(..)
            expr = expandPow(expr);

            // Зарегистрируем pow как функцию и стандартные функции
            Function pow = new Function("pow", 2) {
                @Override
                public double apply(double... args) {
                    return Math.pow(args[0], args[1]);
                }
            };

            Expression e = new ExpressionBuilder(expr)
                    .function(pow)
                    .variables()
                    .build();

            double result = e.evaluate();
            String resultStr = new DecimalFormat("#.############").format(result);

            tvDisplay.setText(resultStr);
            tvExpression.setText(currentExpression + " =");
            currentExpression = resultStr;

        } catch (Exception ex) {
            tvDisplay.setText("Ошибка");
        }
    }

    private String expandPow(String expr) {
        // Простейшая итеративная замена a^b -> pow(a,b)
        // Будем искать операнды слева и справа — аккуратно, но достаточно для наших UI-кнопок.
        Pattern p = Pattern.compile("([^\\s()]+)\\s*\\^\\s*([^\\s()]+)");
        Matcher m = p.matcher(expr);
        String res = expr;
        int safety = 0;
        while (m.find() && safety < 20) {
            String a = m.group(1);
            String b = m.group(2);
            String from = a + "\\s*\\^\\s*" + b;
            // заменить только первый найденный фрагмент
            res = res.replaceFirst(Pattern.quote(m.group(0)), "pow(" + a + "," + b + ")");
            m = p.matcher(res);
            safety++;
        }
        return res;
    }

    // --- PROGRAMMER mode evaluation ---
    private void calculateProgrammer() {
        try {
            String expr = currentExpression.trim();
            if (expr.isEmpty()) {
                tvDisplay.setText("0x0 (0)");
                return;
            }
            BigInteger result = evalProgrammerExpression(expr);
            // Показать в HEX и DEC
            String hex = result.toString(16).toUpperCase();
            if (result.signum() >= 0) hex = "0x" + hex;
            String out = hex + " (" + result.toString() + ")";
            tvDisplay.setText(out);
            tvExpression.setText(currentExpression + " =");
            currentExpression = hex;
        } catch (Exception ex) {
            tvDisplay.setText("Ошибка");
        }
    }

    // Парсер → shunting-yard → evaluate (работаем с HEX-литералами без префикса)
    private BigInteger evalProgrammerExpression(String input) throws Exception {
        // Токенизация: числа (HEX), операторы, скобки
        List<String> tokens = tokenizeProgrammer(input);
        List<String> rpn = toRPN(tokens);
        return evalRPN(rpn);
    }

    private List<String> tokenizeProgrammer(String s) {
        List<String> out = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (int i = 0; i < s.length(); ) {
            char c = s.charAt(i);
            if (Character.isWhitespace(c)) { i++; continue; }
            // operators with two chars: << >>
            if (i + 1 < s.length()) {
                String two = s.substring(i, i + 2);
                if (two.equals("<<") || two.equals(">>")) {
                    out.add(two);
                    i += 2;
                    continue;
                }
            }
            if ("&|^()~".indexOf(c) >= 0) {
                out.add(String.valueOf(c));
                i++;
                continue;
            }
            // hex number (digits and A-F a-f)
            if (Character.digit(c, 16) != -1) {
                cur.setLength(0);
                while (i < s.length() && Character.digit(s.charAt(i), 16) != -1) {
                    cur.append(s.charAt(i));
                    i++;
                }
                out.add(cur.toString());
                continue;
            }
            // unexpected char -> skip
            i++;
        }
        return out;
    }

    private int precedence(String op) {
        switch (op) {
            case "~": return 5; // unary
            case "<<":
            case ">>": return 4;
            case "&": return 3;
            case "^": return 2;
            case "|": return 1;
            default: return 0;
        }
    }

    private boolean isRightAssociative(String op) {
        return op.equals("~"); // unary not is right-assoc (prefix)
    }

    private List<String> toRPN(List<String> tokens) throws Exception {
        List<String> out = new ArrayList<>();
        Deque<String> stack = new ArrayDeque<>();
        for (int i = 0; i < tokens.size(); i++) {
            String t = tokens.get(i);
            if (t.matches("^[0-9A-Fa-f]+$")) {
                out.add(t);
            } else if (t.equals("(")) {
                stack.push(t);
            } else if (t.equals(")")) {
                while (!stack.isEmpty() && !stack.peek().equals("(")) {
                    out.add(stack.pop());
                }
                if (stack.isEmpty() || !stack.peek().equals("(")) throw new Exception("Mismatched parens");
                stack.pop();
            } else { // operator
                String op1 = t;
                // handle unary ~: if "~" or if - could be unary (we don't support unary minus here)
                while (!stack.isEmpty()) {
                    String op2 = stack.peek();
                    if (op2.equals("(")) break;
                    int p1 = precedence(op1), p2 = precedence(op2);
                    if ((isRightAssociative(op1) && p1 < p2) || (!isRightAssociative(op1) && p1 <= p2)) {
                        out.add(stack.pop());
                    } else break;
                }
                stack.push(op1);
            }
        }
        while (!stack.isEmpty()) {
            String s = stack.pop();
            if (s.equals("(") || s.equals(")")) throw new Exception("Mismatched parens");
            out.add(s);
        }
        return out;
    }

    private BigInteger evalRPN(List<String> rpn) throws Exception {
        Deque<BigInteger> st = new ArrayDeque<>();
        for (int i = 0; i < rpn.size(); i++) {
            String t = rpn.get(i);
            if (t.matches("^[0-9A-Fa-f]+$")) {
                BigInteger num = new BigInteger(t, 16);
                st.push(num);
            } else if (t.equals("~")) {
                if (st.isEmpty()) throw new Exception("Bad expr");
                BigInteger a = st.pop();
                BigInteger res = a.not(); // NOTE: not() uses two's complement infinite bits => may produce negative value
                st.push(res);
            } else {
                // binary operators
                if (st.size() < 2) throw new Exception("Bad expr");
                BigInteger b = st.pop();
                BigInteger a = st.pop();
                BigInteger res;
                switch (t) {
                    case "&": res = a.and(b); break;
                    case "|": res = a.or(b); break;
                    case "^": res = a.xor(b); break;
                    case "<<": res = a.shiftLeft(b.intValue()); break;
                    case ">>": res = a.shiftRight(b.intValue()); break;
                    default: throw new Exception("Unknown op " + t);
                }
                st.push(res);
            }
        }
        if (st.size() != 1) throw new Exception("Bad expr");
        return st.pop();
    }
}
