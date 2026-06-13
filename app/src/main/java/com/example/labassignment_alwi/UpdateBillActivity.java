package com.example.labassignment_alwi;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class UpdateBillActivity extends AppCompatActivity {

    Spinner spinnerMonthUpdate, spinnerRebateUpdate;
    EditText editTextUnitUpdate;
    TextView textViewTotalChargeUpdate, textViewFinalCostUpdate;
    Button buttonCalculateUpdate, buttonUpdate, buttonBack;

    DataHelper dbHelper;
    protected Cursor cursor;
    String id;
    double totalCharge = 0;
    double finalCost = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_bill);

        dbHelper = new DataHelper(this);
        id = getIntent().getStringExtra("id");

        spinnerMonthUpdate = findViewById(R.id.spinnerMonthUpdate);
        spinnerRebateUpdate = findViewById(R.id.spinnerRebateUpdate);
        editTextUnitUpdate = findViewById(R.id.editTextUnitUpdate);
        textViewTotalChargeUpdate = findViewById(R.id.textViewTotalChargeUpdate);
        textViewFinalCostUpdate = findViewById(R.id.textViewFinalCostUpdate);
        buttonCalculateUpdate = findViewById(R.id.buttonCalculateUpdate);
        buttonUpdate = findViewById(R.id.buttonUpdate);
        buttonBack = findViewById(R.id.buttonBack);

        setupSpinner();
        loadData();

        buttonCalculateUpdate.setOnClickListener(v -> calculateBill());
        buttonUpdate.setOnClickListener(v -> updateBill());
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
        spinnerMonthUpdate.setAdapter(monthAdapter);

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
        spinnerRebateUpdate.setAdapter(rebateAdapter);
    }

    private void loadData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        cursor = db.rawQuery("SELECT * FROM bills WHERE id = '" + id + "'", null);
        cursor.moveToFirst();

        if (cursor.getCount() > 0) {
            setSpinnerValue(spinnerMonthUpdate, cursor.getString(1));
            editTextUnitUpdate.setText(String.valueOf(cursor.getInt(2)));
            setSpinnerValue(spinnerRebateUpdate, String.valueOf((int) cursor.getDouble(3)));

            totalCharge = cursor.getDouble(4);
            finalCost = cursor.getDouble(5);

            textViewTotalChargeUpdate.setText(String.format("Total Charges: RM %.2f", totalCharge));
            textViewFinalCostUpdate.setText(String.format("Final Cost: RM %.2f", finalCost));
        }
    }

    private void setSpinnerValue(Spinner spinner, String value) {
        for (int i = 0; i < spinner.getCount(); i++) {
            if (spinner.getItemAtPosition(i).toString().equals(value)) {
                spinner.setSelection(i);
                break;
            }
        }
    }

    private boolean calculateBill() {
        String unitText = editTextUnitUpdate.getText().toString();

        if (unitText.isEmpty()) {
            editTextUnitUpdate.setError("Please enter electricity unit");
            return false;
        }

        int unit = Integer.parseInt(unitText);

        if (unit < 1 || unit > 1000) {
            editTextUnitUpdate.setError("Unit must be between 1 and 1000 kWh");
            return false;
        }

        double rebate = Double.parseDouble(spinnerRebateUpdate.getSelectedItem().toString());

        totalCharge = calculateTotalCharge(unit);
        finalCost = totalCharge - (totalCharge * rebate / 100);

        textViewTotalChargeUpdate.setText(String.format("Total Charges: RM %.2f", totalCharge));
        textViewFinalCostUpdate.setText(String.format("Final Cost: RM %.2f", finalCost));

        return true;
    }

    private void updateBill() {
        if (!calculateBill()) {
            return;
        }

        String month = spinnerMonthUpdate.getSelectedItem().toString();
        int unit = Integer.parseInt(editTextUnitUpdate.getText().toString());
        double rebate = Double.parseDouble(spinnerRebateUpdate.getSelectedItem().toString());

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        db.execSQL("UPDATE bills SET " +
                "month = '" + month + "', " +
                "unit = '" + unit + "', " +
                "rebate = '" + rebate + "', " +
                "total_charge = '" + totalCharge + "', " +
                "final_cost = '" + finalCost + "' " +
                "WHERE id = '" + id + "'");

        Toast.makeText(this, "Data successfully updated", Toast.LENGTH_SHORT).show();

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