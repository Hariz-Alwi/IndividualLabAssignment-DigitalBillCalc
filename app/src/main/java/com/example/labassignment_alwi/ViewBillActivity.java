package com.example.labassignment_alwi;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class ViewBillActivity extends AppCompatActivity {

    TextView textViewMonth, textViewUnit, textViewRebate, textViewTotalCharge, textViewFinalCost;
    Button buttonBack;
    DataHelper dbHelper;
    protected Cursor cursor;
    String id;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_view_bill);

        dbHelper = new DataHelper(this);
        id = getIntent().getStringExtra("id");

        textViewMonth = findViewById(R.id.textViewMonth);
        textViewUnit = findViewById(R.id.textViewUnit);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewTotalCharge = findViewById(R.id.textViewTotalCharge);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);
        buttonBack = findViewById(R.id.buttonBack);

        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bills WHERE id = '" + id + "'", null);
        cursor.moveToFirst();

        if (cursor.getCount() > 0) {
            textViewMonth.setText("Month: " + cursor.getString(1));
            textViewUnit.setText("Unit Used: " + cursor.getInt(2) + " kWh");
            textViewRebate.setText("Rebate: " + cursor.getDouble(3) + "%");
            textViewTotalCharge.setText(String.format("Total Charges: RM %.2f", cursor.getDouble(4)));
            textViewFinalCost.setText(String.format("Final Cost: RM %.2f", cursor.getDouble(5)));
        }

        buttonBack.setOnClickListener(v -> finish());
    }
}