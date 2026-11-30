package com.example.cst2335lab2;

import android.os.Bundle;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.view.LayoutInflater;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;
import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "Lab5Database";

    private final ArrayList<ToDoItem> tasks = new ArrayList<>();

    private ToDoAdapter adapter;
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText taskInput = findViewById(R.id.taskInput);
        Switch urgentSwitch = findViewById(R.id.urgentSwitch);
        Button addButton = findViewById(R.id.addButton);
        ListView taskList = findViewById(R.id.taskList);

        dbHelper = new DatabaseHelper(this);
        db = dbHelper.getWritableDatabase();

        loadTasksFromDatabase();

        adapter = new ToDoAdapter();
        taskList.setAdapter(adapter);

        addButton.setOnClickListener(v -> {

            String task = taskInput.getText().toString().trim();

            if (!task.isEmpty()) {

                boolean urgent = urgentSwitch.isChecked();

                ContentValues values = new ContentValues();

                values.put(DatabaseHelper.COL_TASK, task);
                values.put(DatabaseHelper.COL_URGENT,
                        urgent ? 1 : 0);

                long id = db.insert(
                        DatabaseHelper.TABLE_NAME,
                        null,
                        values
                );

                if (id != -1) {

                    tasks.add(new ToDoItem(id, task, urgent));

                    adapter.notifyDataSetChanged();

                    taskInput.setText("");

                } else {
                    Log.e(TAG, "Failed to insert task");
                }
            }
        });

        taskList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    ToDoItem selectedTask = tasks.get(position);

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.delete_title)
                            .setMessage(getString(
                                    R.string.delete_message,
                                    position
                            ))
                            .setPositiveButton(
                                    R.string.yes,
                                    (dialog, which) -> {

                                        int deletedRows = db.delete(
                                                DatabaseHelper.TABLE_NAME,
                                                DatabaseHelper.COL_ID + " = ?",
                                                new String[]{
                                                        String.valueOf(
                                                                selectedTask.getId()
                                                        )
                                                }
                                        );

                                        if (deletedRows > 0) {

                                            tasks.remove(selectedTask);

                                            adapter.notifyDataSetChanged();

                                        } else {
                                            Log.e(TAG,
                                                    "Failed to delete task");
                                        }
                                    }
                            )
                            .setNegativeButton(
                                    R.string.no,
                                    (dialog, which) -> dialog.dismiss()
                            )
                            .show();

                    return true;
                });
    }

    private void loadTasksFromDatabase() {

        tasks.clear();

        try (Cursor cursor = db.query(
                DatabaseHelper.TABLE_NAME,
                null,
                null,
                null,
                null,
                null,
                DatabaseHelper.COL_ID + " ASC"
        )) {

            printCursor(cursor);

            int idIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_ID);

            int taskIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_TASK);

            int urgentIndex = cursor.getColumnIndexOrThrow(
                    DatabaseHelper.COL_URGENT);

            cursor.moveToPosition(-1);

            while (cursor.moveToNext()) {

                long id = cursor.getLong(idIndex);

                String task = cursor.getString(taskIndex);

                boolean urgent = cursor.getInt(urgentIndex) == 1;

                tasks.add(new ToDoItem(id, task, urgent));
            }
        }
    }

    public void printCursor(Cursor c) {

        Log.d(TAG, "Database version: " + db.getVersion());

        Log.d(TAG, "Number of columns: " + c.getColumnCount());

        Log.d(TAG, "Column names: "
                + Arrays.toString(c.getColumnNames()));

        Log.d(TAG, "Number of results: " + c.getCount());

        int originalPosition = c.getPosition();

        c.moveToPosition(-1);

        while (c.moveToNext()) {

            StringBuilder row = new StringBuilder();

            row.append("Row ")
                    .append(c.getPosition())
                    .append(": ");

            for (int i = 0; i < c.getColumnCount(); i++) {

                row.append(c.getColumnName(i))
                        .append("=")
                        .append(c.getString(i));

                if (i < c.getColumnCount() - 1) {
                    row.append(", ");
                }
            }

            Log.d(TAG, row.toString());
        }

        c.moveToPosition(originalPosition);
    }

    @Override
    protected void onDestroy() {

        if (dbHelper != null) {
            dbHelper.close();
        }

        super.onDestroy();
    }

    private class ToDoAdapter extends BaseAdapter {

        @Override
        public int getCount() {
            return tasks.size();
        }

        @Override
        public ToDoItem getItem(int position) {
            return tasks.get(position);
        }

        @Override
        public long getItemId(int position) {
            return getItem(position).getId();
        }

        @Override
        public View getView(
                int position,
                View convertView,
                ViewGroup parent) {

            if (convertView == null) {

                convertView = LayoutInflater
                        .from(MainActivity.this)
                        .inflate(
                                R.layout.task_row,
                                parent,
                                false
                        );
            }

            TextView taskText =
                    convertView.findViewById(R.id.taskText);

            ToDoItem item = getItem(position);

            taskText.setText(item.getTask());

            if (item.isUrgent()) {

                convertView.setBackgroundColor(Color.RED);
                taskText.setTextColor(Color.WHITE);

            } else {

                convertView.setBackgroundColor(Color.WHITE);
                taskText.setTextColor(Color.BLACK);
            }

            return convertView;
        }
    }
}
