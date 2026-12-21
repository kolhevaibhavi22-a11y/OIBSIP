package com.example.calculator;

import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private LinearLayout rootLayout;
    private WaveView waveView;
    private TextView tvHistory, tvExpression, tvResult;
    private Button btnThemeToggle, btnMoreSci, btnFinance, btnEquals, btnClear;
    private String expression = "";
    private boolean isDarkTheme = false;

    private int[] numIds = {
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9,
            R.id.btnDot, R.id.btnBackspace, R.id.btnBracket, R.id.btnPercent
    };
    private int[] opIds = { R.id.btnMultiply, R.id.btnDivide, R.id.btnSubtract, R.id.btnAdd };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        rootLayout = findViewById(R.id.rootLayout);
        waveView = findViewById(R.id.waveView);
        tvHistory = findViewById(R.id.tvHistory);
        tvExpression = findViewById(R.id.tvExpression);
        tvResult = findViewById(R.id.tvResult);
        btnThemeToggle = findViewById(R.id.btnThemeToggle);
        btnMoreSci = findViewById(R.id.btnMoreSci);
        btnFinance = findViewById(R.id.btnFinance);
        btnEquals = findViewById(R.id.btnEquals);
        btnClear = findViewById(R.id.btnClear);

        // Theme Toggle (Light / Dark)
        btnThemeToggle.setOnClickListener(v -> {
            animateButton(v);
            isDarkTheme = !isDarkTheme;
            applyTheme();
        });

        // Theme-Matched Scientific Popup Menu
        btnMoreSci.setOnClickListener(v -> {
            animateButton(v);
            String[] items = {
                    "sin(", "cos(", "tan(",
                    "log(", "ln(", "√(",
                    "π", "e", "^", "!", "/ (Fraction)", "± (Sign)"
            };
            showThemedDropdown(v, items, choice -> {
                if (choice.startsWith("/")) append("/");
                else if (choice.startsWith("±")) toggleSign();
                else append(choice);
            });
        });

        // Theme-Matched Finance Popup Menu
        btnFinance.setOnClickListener(v -> {
            animateButton(v);
            String[] items = {
                    "Simple Interest (SI)",
                    "Compound Interest (CI)",
                    "GST Calculator"
            };
            showThemedDropdown(v, items, choice -> {
                if (choice.startsWith("Simple")) showInterestDialog(false);
                else if (choice.startsWith("Compound")) showInterestDialog(true);
                else showGstDialog();
            });
        });

        // Digits & Dot
        int[] digitIds = {
                R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
                R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        };
        for (int id : digitIds) {
            findViewById(id).setOnClickListener(v -> {
                animateButton(v);
                append(((Button) v).getText().toString());
            });
        }

        // Operators
        findViewById(R.id.btnAdd).setOnClickListener(v -> { animateButton(v); append("+"); });
        findViewById(R.id.btnSubtract).setOnClickListener(v -> { animateButton(v); append("-"); });
        findViewById(R.id.btnMultiply).setOnClickListener(v -> { animateButton(v); append("×"); });
        findViewById(R.id.btnDivide).setOnClickListener(v -> { animateButton(v); append("÷"); });
        findViewById(R.id.btnPercent).setOnClickListener(v -> { animateButton(v); append("%"); });

        // Smart Bracket Button ()
        findViewById(R.id.btnBracket).setOnClickListener(v -> {
            animateButton(v);
            int open = expression.length() - expression.replace("(", "").length();
            int close = expression.length() - expression.replace(")", "").length();
            if (open > close && !expression.isEmpty() &&
                    (Character.isDigit(expression.charAt(expression.length() - 1)) || expression.endsWith(")"))) {
                append(")");
            } else {
                append("(");
            }
        });

        // Clear -> History purn clear & fakt 0 disel
        btnClear.setOnClickListener(v -> {
            animateButton(v);
            expression = "";
            tvHistory.setText("");
            tvExpression.setText("");
            tvResult.setText("0");
        });

        // Backspace
        findViewById(R.id.btnBackspace).setOnClickListener(v -> {
            animateButton(v);
            if (!expression.isEmpty()) {
                expression = expression.substring(0, expression.length() - 1);
                updateLiveResult();
            }
        });

        // Equals -> Fakt yach click var answer disel ani slow-mo wave chalel
        btnEquals.setOnClickListener(v -> {
            animateButton(v);
            waveView.playResultWave();
            if (!expression.isEmpty()) {
                try {
                    double res = evaluateExpression(expression);
                    String formatted = formatDouble(res);
                    tvHistory.setText("");
                    tvExpression.setText(expression);
                    tvResult.setText("= " + formatted);
                    expression = formatted;
                    tvResult.setAlpha(0.3f);
                    tvResult.animate().alpha(1f).setDuration(450).start();
                } catch (Exception e) {
                    tvResult.setText("Error");
                }
            }
        });
    }

    private interface OnDropdownSelect {
        void onSelect(String value);
    }

    // Custom Theme-Matched Dropdown Popup
    private void showThemedDropdown(View anchor, String[] items, OnDropdownSelect listener) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(16, 16, 16, 16);

        GradientDrawable bg = new GradientDrawable();
        bg.setCornerRadius(28f);
        bg.setColor(Color.parseColor(isDarkTheme ? "#2E2346" : "#7C5CBF"));
        bg.setStroke(3, Color.parseColor(isDarkTheme ? "#5D478B" : "#C4B5FD"));
        container.setBackground(bg);

        PopupWindow popup = new PopupWindow(container, ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT, true);
        popup.setElevation(18f);

        for (String item : items) {
            TextView tv = new TextView(this);
            tv.setText(item);
            tv.setTextColor(Color.WHITE);
            tv.setTextSize(15f);
            tv.setPadding(36, 20, 36, 20);
            tv.setGravity(Gravity.CENTER_VERTICAL);
            tv.setOnClickListener(v -> {
                popup.dismiss();
                listener.onSelect(item);
            });
            container.addView(tv);
        }

        popup.showAsDropDown(anchor, 0, 12);
    }

    private void showInterestDialog(boolean isCompound) {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        EditText etP = new EditText(this); etP.setHint("Principal (₹)");
        EditText etR = new EditText(this); etR.setHint("Rate (% per year)");
        EditText etT = new EditText(this); etT.setHint("Time (Years)");
        etP.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etR.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etT.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etP); layout.addView(etR); layout.addView(etT);

        new AlertDialog.Builder(this)
                .setTitle(isCompound ? "Compound Interest (CI)" : "Simple Interest (SI)")
                .setView(layout)
                .setPositiveButton("Calculate", (d, w) -> {
                    try {
                        double p = Double.parseDouble(etP.getText().toString());
                        double r = Double.parseDouble(etR.getText().toString());
                        double t = Double.parseDouble(etT.getText().toString());
                        double interest, total;
                        if (isCompound) {
                            total = p * Math.pow(1 + (r / 100.0), t);
                            interest = total - p;
                        } else {
                            interest = (p * r * t) / 100.0;
                            total = p + interest;
                        }
                        waveView.playResultWave();
                        tvHistory.setText((isCompound ? "CI" : "SI") + " on ₹" + formatDouble(p) + " @ " + r + "% × " + t + "yr");
                        expression = formatDouble(total);
                        tvExpression.setText("Interest: ₹" + formatDouble(interest));
                        tvResult.setText("= ₹" + formatDouble(total));
                    } catch (Exception e) {
                        tvResult.setText("Error");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showGstDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(50, 20, 50, 10);

        EditText etAmt = new EditText(this); etAmt.setHint("Amount (₹)");
        EditText etRate = new EditText(this); etRate.setHint("GST Rate (e.g., 5, 12, 18)");
        etAmt.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        etRate.setInputType(android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(etAmt); layout.addView(etRate);

        new AlertDialog.Builder(this)
                .setTitle("GST Calculator")
                .setView(layout)
                .setPositiveButton("Add GST", (d, w) -> {
                    try {
                        double amt = Double.parseDouble(etAmt.getText().toString());
                        double rate = Double.parseDouble(etRate.getText().toString());
                        double gst = amt * rate / 100.0;
                        double total = amt + gst;
                        waveView.playResultWave();
                        tvHistory.setText("GST " + rate + "% on ₹" + formatDouble(amt));
                        expression = formatDouble(total);
                        tvExpression.setText("GST: ₹" + formatDouble(gst));
                        tvResult.setText("= ₹" + formatDouble(total));
                    } catch (Exception e) {
                        tvResult.setText("Error");
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void toggleSign() {
        if (expression.startsWith("-")) expression = expression.substring(1);
        else expression = "-" + expression;
        updateLiveResult();
    }

    private void animateButton(View v) {
        v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(65)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f)
                        .setInterpolator(new OvershootInterpolator(2f)).setDuration(110).start())
                .start();
    }

    private void append(String s) {
        expression += s;
        updateLiveResult();
    }

    // Type kartana khali answer disnar nahi; fakta "=" dabla ki disel
    private void updateLiveResult() {
        tvExpression.setText(expression);
        tvResult.setText("");
    }

    private String formatDouble(double val) {
        if (Double.isNaN(val) || Double.isInfinite(val)) return "Error";
        if (Math.abs(val - Math.rint(val)) < 1e-10) {
            return String.format("%d", Math.round(val));
        }
        return String.format("%.6f", val).replaceAll("0*$", "").replaceAll("\\.$", "");
    }

    // 2-Tone Pastel Light & Dark Theme
    private void applyTheme() {
        waveView.applyThemeColors(isDarkTheme);
        if (isDarkTheme) {
            rootLayout.setBackgroundColor(Color.parseColor("#181520"));
            tvHistory.setTextColor(Color.parseColor("#7D7491"));
            tvExpression.setTextColor(Color.parseColor("#B8AED0"));
            tvResult.setTextColor(Color.parseColor("#F5F2FA"));
            btnThemeToggle.setText("☀️ LIGHT");
            btnThemeToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#2E2346")));
            btnThemeToggle.setTextColor(Color.parseColor("#E2D9F3"));
            btnMoreSci.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4C3A75")));
            btnFinance.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#3B2C5C")));

            tintButtons(numIds, "#3B2E58", "#F5F2FA");
            tintButtons(opIds, "#543F80", "#EDE9FE");
            btnClear.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D97706")));
            btnEquals.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#7C3AED")));
        } else {
            rootLayout.setBackgroundColor(Color.parseColor("#F5F3FA"));
            tvHistory.setTextColor(Color.parseColor("#9A8FB8"));
            tvExpression.setTextColor(Color.parseColor("#5E4B8B"));
            tvResult.setTextColor(Color.parseColor("#2E2346"));
            btnThemeToggle.setText("🌙 DARK");
            btnThemeToggle.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E6E0F4")));
            btnThemeToggle.setTextColor(Color.parseColor("#4C3A75"));
            btnMoreSci.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#7C5CBF")));
            btnFinance.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#DDD6FE")));

            tintButtons(numIds, "#FFFFFF", "#2E2346");
            tintButtons(opIds, "#DDD6FE", "#4C1D95");
            btnClear.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#F59E0B")));
            btnEquals.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4C1D95")));
        }
    }

    private void tintButtons(int[] ids, String bgHex, String textHex) {
        for (int id : ids) {
            Button b = findViewById(id);
            b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(bgHex)));
            b.setTextColor(Color.parseColor(textHex));
        }
    }

    private double evaluateExpression(final String raw) {
        String s = raw.replace("×", "*").replace("÷", "/")
                .replace("π", String.valueOf(Math.PI))
                .replace("e", String.valueOf(Math.E))
                .replace("%", "*0.01");

        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < s.length()) ? s.charAt(pos) : -1; }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) { nextChar(); return true; }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < s.length()) throw new RuntimeException("Unexpected: " + (char) ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if (eat('*')) x *= parseFactor();
                    else if (eat('/')) x /= parseFactor();
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if (eat('(')) {
                    x = parseExpression();
                    eat(')');
                } else if (eat('√')) {
                    x = Math.sqrt(parseFactor());
                } else if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(s.substring(startPos, this.pos));
                } else if (ch >= 'a' && ch <= 'z') {
                    while (ch >= 'a' && ch <= 'z') nextChar();
                    String func = s.substring(startPos, this.pos);
                    x = parseFactor();
                    if (func.equals("sin")) x = Math.sin(Math.toRadians(x));
                    else if (func.equals("cos")) x = Math.cos(Math.toRadians(x));
                    else if (func.equals("tan")) x = Math.tan(Math.toRadians(x));
                    else if (func.equals("log")) x = Math.log10(x);
                    else if (func.equals("ln")) x = Math.log(x);
                    else throw new RuntimeException("Unknown func: " + func);
                } else {
                    throw new RuntimeException("Unexpected: " + (char) ch);
                }
                if (eat('^')) x = Math.pow(x, parseFactor());
                if (eat('!')) x = factorial(x);
                return x;
            }
            double factorial(double n) {
                if (n < 0 || n > 170) throw new ArithmeticException("Invalid");
                double r = 1;
                for (int i = 2; i <= (int) n; i++) r *= i;
                return r;
            }
        }.parse();
    }
}
