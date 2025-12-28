package bgc.appnow.expenseanalyzer;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextExpense, editTextIncome;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textExpenseResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextExpense = findViewById(R.id.editTextExpense);
        editTextIncome = findViewById(R.id.editTextIncome);
        btnCalculate = findViewById(R.id.btnCalculateExpense);
        btnCopy = findViewById(R.id.btnCopyExpense);
        btnShare = findViewById(R.id.btnShareExpense);
        btnReset = findViewById(R.id.btnResetExpense);
        resultCard = findViewById(R.id.resultCardExpenseAnalyzer);
        textExpenseResult = findViewById(R.id.textExpenseAnalyzerResult);

        resultCard.setVisibility(View.VISIBLE);
        textExpenseResult.setText("Expense analysis will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateExpenseAnalysis();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void calculateExpenseAnalysis() {
        String expenseStr = editTextExpense.getText().toString().trim();
        String incomeStr = editTextIncome.getText().toString().trim();

        if (expenseStr.isEmpty() || incomeStr.isEmpty()) {
            Toast.makeText(this, "Enter expense and income.", Toast.LENGTH_SHORT).show();
            return;
        }

        double expense, income;
        try {
            expense = Double.parseDouble(expenseStr.replaceAll("[^0-9.\\-]", ""));
            income = Double.parseDouble(incomeStr.replaceAll("[^0-9.\\-]", ""));
            if (income == 0) throw new Exception();
        } catch (Exception e) {
            Toast.makeText(this, "Enter valid numbers (income > 0).", Toast.LENGTH_SHORT).show();
            return;
        }

        double expensePercent = (expense / income) * 100.0;
        double remaining = income - expense;
        double savingsPercent = (remaining / income) * 100.0;

        DecimalFormat df = new DecimalFormat("#.######");
        resultText = "Expense %: " + df.format(expensePercent)
                + "\nRemaining income: " + df.format(remaining)
                + "\nSavings %: " + df.format(savingsPercent);

        textExpenseResult.setText(resultText);
        btnCopy.setVisibility(View.VISIBLE);
        btnShare.setVisibility(View.VISIBLE);
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("ExpenseAnalyzer Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextExpense.setText("");
        editTextIncome.setText("");
        resultText = "";
        textExpenseResult.setText("Expense analysis will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}