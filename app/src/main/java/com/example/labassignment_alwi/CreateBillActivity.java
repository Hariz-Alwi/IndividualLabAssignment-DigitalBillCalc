package com.example.labassignment_alwi;

import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class CreateBillActivity extends AppCompatActivity {

    Spinner spinnerMonth, spinnerRebate;
    EditText editTextUnit;
    TextView textViewTotalCharge, textViewFinalCost;
    Button buttonCalculate, buttonSave, buttonBack;

    DataHelper dbHelper;
    double totalCharge = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_bill);

        dbHelper = new DataHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        spinnerRebate = findViewById(R.id.spinnerRebate);
        editTextUnit = findViewById(R.id.editTextUnit);
        textViewTotalCharge = findViewById(R.id.textViewTotalCharge);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonSave = findViewById(R.id.buttonSave);
        buttonBack = findViewById(R.id.buttonBack);

        setupSpinner();

        buttonCalculate.setOnClickListener(v -> calculateBill());
        buttonSave.setOnClickListener(v -> saveBill());
        buttonBack.setOnClickListener(v -> finish());
    }

    private void setupSpinner() {
        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};

        String[] rebates = {"0", "1", "2", "3", "4", "5"};

        ArrayAdapter<String> monthAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                months) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Color.BLACK);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(Color.WHITE);
                return view;
            }
        };

        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);
        ArrayAdapter<String> rebateAdapter = new ArrayAdapter<String>(
                this,
                android.R.layout.simple_spinner_item,
                rebates) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Color.BLACK);
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                view.setTextColor(Color.WHITE);
                return view;
            }
        };

        rebateAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRebate.setAdapter(rebateAdapter);
    }

    private boolean calculateBill() {
        String unitText = editTextUnit.getText().toString();

        if (unitText.isEmpty()) {
            editTextUnit.setError("Please enter electricity unit");
            return false;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            editTextUnit.setError("Unit must be between 1 and 1000 kWh");
            return false;
        }

        double rebate = Double.parseDouble(spinnerRebate.getSelectedItem().toString());

        totalCharge = calculateTotalCharge(unit);
        finalCost = totalCharge - (totalCharge * rebate / 100);

        textViewTotalCharge.setText(String.format("Total Charges: RM %.2f", totalCharge));
        textViewFinalCost.setText(String.format("Final Cost: RM %.2f", finalCost));

        return true;
    }

    private void saveBill() {
        if (!calculateBill()) {
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        int unit = Integer.parseInt(editTextUnit.getText().toString());
        double rebate = Double.parseDouble(spinnerRebate.getSelectedItem().toString());

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL("INSERT INTO bills(month, unit, rebate, total_charge, final_cost) VALUES('" +
                month + "','" +
                unit + "','" +
                rebate + "','" +
                totalCharge + "','" +
                finalCost + "')");

        Toast.makeText(this, "Data successfully added", Toast.LENGTH_SHORT).show();

        MainActivity.ma.RefreshList();
        finish();
    }

    private double calculateTotalCharge(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }
}