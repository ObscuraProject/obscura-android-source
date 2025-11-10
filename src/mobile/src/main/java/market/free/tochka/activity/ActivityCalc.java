package market.free.tochka.activity;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.text.DecimalFormat;

import market.free.tochka.config.Config;
import market.free.tochka.config.ConfigKeys;
import market.free.tochka.R;

import static market.free.tochka.config.Config.endResult;
import static market.free.tochka.tools.FileSystem.readIntConfig;
import static market.free.tochka.tools.FileSystem.readStringConfig;
import static market.free.tochka.tools.FileSystem.writeIntConfig;
import static market.free.tochka.tools.FileSystem.writeStringConfig;
import static market.free.tochka.tools.UIHelper.setupNonScreenShot;

/**
 * Security block activity
 */
public class ActivityCalc extends AppCompatActivity {

    private static final char ADDITION = '+';
    private static final char SUBTRACTION = '-';
    private static final char MULTIPLICATION = '*';
    private static final char DIVISION = '/';
    Button buttonDot, buttonZero, buttonOne, buttonTwo, buttonThree, buttonFour, buttonFive, buttonSix, buttonSeven, buttonEight, buttonNine, buttonAdd, buttonSubtract, buttonMultiply, buttonDivide, buttonEqual, buttonClear;
    EditText editText;
    TextView infoTextView;
    private char CURRENT_ACTION;

    private double valueOne = Double.NaN;
    private double valueTwo;

    private DecimalFormat decimalFormat;

    private Context cnt;

    private String pass = String.valueOf(Config.startResult);
    private String erasePass = String.valueOf(endResult);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setupNonScreenShot(this);

        setContentView(R.layout.activity_calc);

        cnt = getApplicationContext();

        String keyReadPass = "profile_mascaradePass";
        if (readStringConfig(cnt, keyReadPass).length() > 0) {
            pass = readStringConfig(cnt, keyReadPass);
        }

        String keyReadErase = "profile_mascaradePassErase";
        if (readStringConfig(cnt, keyReadErase).length() > 0) {
            erasePass = readStringConfig(cnt, keyReadErase);
        }

        if (readIntConfig(cnt, ConfigKeys.needCalc) == 0) {
            goToStart();
        } else {
            buttonDot = findViewById(R.id.calcbuttonDot);
            buttonZero = findViewById(R.id.calcbuttonZero);
            buttonOne = findViewById(R.id.calcbuttonOne);
            buttonTwo = findViewById(R.id.calcbuttonTwo);
            buttonThree = findViewById(R.id.calcbuttonThree);
            buttonFour = findViewById(R.id.calcbuttonFour);
            buttonFive = findViewById(R.id.calcbuttonFive);
            buttonSix = findViewById(R.id.calcbuttonSix);
            buttonSeven = findViewById(R.id.calcbuttonSeven);
            buttonEight = findViewById(R.id.calcbuttonEight);
            buttonNine = findViewById(R.id.calcbuttonNine);
            buttonAdd = findViewById(R.id.calcbuttonAdd);
            buttonSubtract = findViewById(R.id.calcbuttonSubtract);
            buttonMultiply = findViewById(R.id.calcbuttonMultiply);
            buttonDivide = findViewById(R.id.calcbuttonDivide);
            buttonEqual = findViewById(R.id.calcbuttonEqual);
            buttonClear = findViewById(R.id.calcbuttonClear);

            editText = findViewById(R.id.calceditText);
            infoTextView = findViewById(R.id.calcinfoTextView);

            decimalFormat = new DecimalFormat("#.##########");

            buttonDot.setOnClickListener((View v) -> editText.setText(editText.getText() + "."));

            buttonZero.setOnClickListener((View v) -> editText.setText(editText.getText() + "0"));

            buttonOne.setOnClickListener((View v) -> editText.setText(editText.getText() + "1"));

            buttonTwo.setOnClickListener((View v) -> editText.setText(editText.getText() + "2"));

            buttonThree.setOnClickListener((View v) -> editText.setText(editText.getText() + "3"));

            buttonFour.setOnClickListener((View v) -> editText.setText(editText.getText() + "4"));

            buttonFive.setOnClickListener((View v) -> editText.setText(editText.getText() + "5"));

            buttonSix.setOnClickListener((View v) -> editText.setText(editText.getText() + "6"));

            buttonSeven.setOnClickListener((View v) -> editText.setText(editText.getText() + "7"));

            buttonEight.setOnClickListener((View v) -> editText.setText(editText.getText() + "8"));

            buttonNine.setOnClickListener((View v) -> editText.setText(editText.getText() + "9"));

            buttonAdd.setOnClickListener((View v) -> {
                computeCalculation();
                CURRENT_ACTION = ADDITION;
                infoTextView.setText(decimalFormat.format(valueOne) + "+");
                editText.setText(null);
            });

            buttonSubtract.setOnClickListener((View v) -> {
                computeCalculation();
                CURRENT_ACTION = SUBTRACTION;
                infoTextView.setText(decimalFormat.format(valueOne) + "-");
                editText.setText(null);
            });

            buttonMultiply.setOnClickListener((View v) -> {
                computeCalculation();
                CURRENT_ACTION = MULTIPLICATION;
                infoTextView.setText(decimalFormat.format(valueOne) + "*");
                editText.setText(null);
            });

            buttonDivide.setOnClickListener((View v) -> {
                computeCalculation();
                CURRENT_ACTION = DIVISION;
                infoTextView.setText(decimalFormat.format(valueOne) + "/");
                editText.setText(null);
            });

            buttonEqual.setOnClickListener((View v) -> {
                computeCalculation();
                infoTextView.setText(infoTextView.getText().toString() + decimalFormat.format(valueTwo) + " = " + decimalFormat.format(valueOne));
                valueOne = Double.NaN;
                CURRENT_ACTION = '0';
            });

            buttonClear.setOnClickListener((View v) -> {
                if (editText.getText().length() > 0) {
                    CharSequence currentText = editText.getText();
                    editText.setText(currentText.subSequence(0, currentText.length() - 1));
                } else {
                    valueOne = Double.NaN;
                    valueTwo = Double.NaN;
                    editText.setText(ConfigKeys.stringNull);
                    infoTextView.setText(ConfigKeys.stringNull);
                }
            });
        }

        overridePendingTransition(R.anim.fadeout, R.anim.fadein);
    }

    private void computeCalculation() {
        if (!Double.isNaN(valueOne)) {
            valueTwo = Double.parseDouble(editText.getText().toString());
            editText.setText(null);

            if (CURRENT_ACTION == ADDITION)
                valueOne = this.valueOne + valueTwo;
            else if (CURRENT_ACTION == SUBTRACTION)
                valueOne = this.valueOne - valueTwo;
            else if (CURRENT_ACTION == MULTIPLICATION)
                valueOne = this.valueOne * valueTwo;
            else if (CURRENT_ACTION == DIVISION)
                valueOne = this.valueOne / valueTwo;
        } else {
            try {
                valueOne = Double.parseDouble(editText.getText().toString());
            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        String keyDead = "dead";
        if (readIntConfig(cnt, keyDead) == 0) {
            if (valueOne == Integer.parseInt(pass)) {
                goToStart();
            }
        }

        if (valueOne == Integer.parseInt(erasePass)) {
            Context cnt = getApplicationContext();

            writeStringConfig(cnt, ConfigKeys.token, ConfigKeys.stringNull);
            writeIntConfig(cnt, keyDead, 1);

            finish();
        }
    }

    private void goToStart() {
        Intent intentApp = new Intent(this, ActivityStart.class);
        intentApp.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intentApp);
        finish();
    }

}