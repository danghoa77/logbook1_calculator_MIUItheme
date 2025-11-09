package com.example.logbook1_calculator;
import android.widget.Toast;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import net.objecthunter.exp4j.Expression;
import net.objecthunter.exp4j.ExpressionBuilder;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    private TextView tvHistory1, tvHistory2, tvHistory3, tvExpression, tvResult;
    private StringBuilder expressionBuilder = new StringBuilder();
    private boolean lastInputWasResult = false;

    private boolean errorState = false;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvHistory1 = findViewById(R.id.tv_history_1);
        tvHistory2 = findViewById(R.id.tv_history_2);
        tvHistory3 = findViewById(R.id.tv_history_3);
        tvExpression = findViewById(R.id.tv_expression);
        tvResult = findViewById(R.id.tv_result);
        setupButtonListeners();
    }

    private void setupButtonListeners() {
        int[] buttonIds = {
                R.id.btn_0, R.id.btn_1, R.id.btn_2, R.id.btn_3, R.id.btn_4,
                R.id.btn_5, R.id.btn_6, R.id.btn_7, R.id.btn_8, R.id.btn_9,
                R.id.btn_dot, R.id.btn_add, R.id.btn_subtract, R.id.btn_multiply,
                R.id.btn_divide, R.id.btn_parentheses_open, R.id.btn_parentheses_close,
                R.id.btn_clear, R.id.btn_delete, R.id.btn_equal
        };

        for (int id : buttonIds) {
            findViewById(id).setOnClickListener(this);
        }
    }

    @Override
    public void onClick(View v) {

        if (errorState) {
            clearCurrentExpressionOnly();
            errorState = false;
        }

        int id = v.getId();
        if (id == R.id.btn_equal) {
            calculateResult();
        } else if (id == R.id.btn_clear) {
            clearAll();
        } else if (id == R.id.btn_delete) {
            if (lastInputWasResult) return;
            deleteLastChar();
        } else {
            String buttonText = ((Button) v).getText().toString();

            if (lastInputWasResult) {
                if (Character.isDigit(buttonText.charAt(0)) || buttonText.equals(",")) {
                    clearCurrentExpressionOnly();
                }
            }
            lastInputWasResult = false;
            appendToExpression(buttonText);
        }
    }

    private void appendToExpression(String text) {
        String textToAppend = text;
        if (text.equals("×")) textToAppend = "*";
        else if (text.equals("÷")) textToAppend = "/";
        else if (text.equals("−")) textToAppend = "-";
        else if (text.equals(",")) textToAppend = ".";

        expressionBuilder.append(textToAppend);
        tvResult.setText(formatExpressionForDisplay(expressionBuilder.toString()));
    }

    private void deleteLastChar() {
        
        if (expressionBuilder.length() > 0) {
            expressionBuilder.deleteCharAt(expressionBuilder.length() - 1);
            tvResult.setText(formatExpressionForDisplay(expressionBuilder.toString()));
        }
    }

    private void clearAll() {
        expressionBuilder.setLength(0);
        tvExpression.setText("");
        tvResult.setText("");
        tvHistory1.setText("");
        tvHistory2.setText("");
        tvHistory3.setText("");
        lastInputWasResult = false;
    }

    private void clearCurrentExpressionOnly() {
        expressionBuilder.setLength(0);
        tvExpression.setText("");
        tvResult.setText("");
    }

    private void calculateResult() {
        String expressionStr = expressionBuilder.toString();
        if (expressionStr.isEmpty()) return;

        if (lastInputWasResult && expressionStr.matches("^-?[0-9.]+$")) {
            tvExpression.setText(formatExpressionForDisplay(expressionStr));
            tvResult.setText(formatExpressionForDisplay(expressionStr));
            return;
        }

        try {
            Expression expression = new ExpressionBuilder(expressionStr).build();
            double result = expression.evaluate();


            tvExpression.setText(formatExpressionForDisplay(expressionStr));

            DecimalFormat df = new DecimalFormat("#.##########");
            String resultStr = df.format(result).replace(',', '.');

            
            tvResult.setText(resultStr.replace('.', ','));
            addHistoryLine(formatExpressionForDisplay(expressionStr) + " = " + resultStr.replace('.', ','));
            expressionBuilder.setLength(0);
            expressionBuilder.append(resultStr);
            lastInputWasResult = true;

        } catch (ArithmeticException e) {
            showError("Divide by 0 error");
        } catch (Exception e) {
            showError("Error expression");
        }
    }


    private void addHistoryLine(String newLine) {
        tvHistory1.setText(tvHistory2.getText());
        tvHistory2.setText(tvHistory3.getText());
        tvHistory3.setText(newLine);
    }

    private void showError(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
        lastInputWasResult = true;
        errorState = true;
    }



    private String formatExpressionForDisplay(String expression) {
        return expression.replace('*', '×')
                .replace('/', '÷')
                .replace('-', '−')
                .replace('.', ',');
    }
}
