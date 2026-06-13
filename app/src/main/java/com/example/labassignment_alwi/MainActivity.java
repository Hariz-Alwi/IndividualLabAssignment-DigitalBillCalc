package com.example.labassignment_alwi;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    String[] billList;
    String[] billIds;
    ListView listViewBill;
    Button buttonAdd, buttonAbout;
    protected Cursor cursor;
    DataHelper dbHelper;
    public static MainActivity ma;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ma = this;
        dbHelper = new DataHelper(this);

        listViewBill = findViewById(R.id.listViewBill);
        buttonAdd = findViewById(R.id.buttonAdd);
        buttonAbout = findViewById(R.id.buttonAbout);

        buttonAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CreateBillActivity.class);
            startActivity(intent);
        });

        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });

        RefreshList();
    }

    public void RefreshList() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        cursor = db.rawQuery("SELECT * FROM bills", null);

        billList = new String[cursor.getCount()];
        billIds = new String[cursor.getCount()];

        cursor.moveToFirst();

        for (int i = 0; i < cursor.getCount(); i++) {
            cursor.moveToPosition(i);

            billIds[i] = cursor.getString(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            billList[i] = "Bill " + (i + 1) + "\nMonth: " + month + "\nFinal Cost: RM " + String.format("%.2f", finalCost);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, billList) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View view = super.getView(position, convertView, parent);

                TextView textView = view.findViewById(android.R.id.text1);
                textView.setTextColor(Color.BLACK);

                return view;
            }
        };

        listViewBill.setAdapter(adapter);

        listViewBill.setOnItemClickListener((parent, view, position, id) -> {
            final String selectedId = billIds[position];

            final CharSequence[] dialogItem = {"View Bill", "Update Bill", "Delete Bill"};

            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setTitle("Selection");

            builder.setItems(dialogItem, new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface dialog, int item) {
                    switch (item) {
                        case 0:
                            Intent viewIntent = new Intent(getApplicationContext(), ViewBillActivity.class);
                            viewIntent.putExtra("id", selectedId);
                            startActivity(viewIntent);
                            break;

                        case 1:
                            Intent updateIntent = new Intent(getApplicationContext(), UpdateBillActivity.class);
                            updateIntent.putExtra("id", selectedId);
                            startActivity(updateIntent);
                            break;

                        case 2:
                            SQLiteDatabase db = dbHelper.getWritableDatabase();
                            db.execSQL("DELETE FROM bills WHERE id = '" + selectedId + "'");
                            Toast.makeText(getApplicationContext(), "Data successfully deleted", Toast.LENGTH_SHORT).show();
                            RefreshList();
                            break;
                    }
                }
            });

            builder.create().show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        RefreshList();
    }
}