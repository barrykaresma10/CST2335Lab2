package com.example.cst2335lab2;

import android.os.Bundle;
import android.graphics.Color;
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

public class MainActivity extends AppCompatActivity {

    private final ArrayList<ToDoItem> tasks = new ArrayList<>();
    private ToDoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        EditText taskInput = findViewById(R.id.taskInput);
        Switch urgentSwitch = findViewById(R.id.urgentSwitch);
        Button addButton = findViewById(R.id.addButton);
        ListView taskList = findViewById(R.id.taskList);

        adapter = new ToDoAdapter();
        taskList.setAdapter(adapter);

        addButton.setOnClickListener(v -> {

            String task = taskInput.getText().toString().trim();

            if (!task.isEmpty()) {

                tasks.add(new ToDoItem(
                        task,
                        urgentSwitch.isChecked()
                ));

                adapter.notifyDataSetChanged();

                taskInput.setText("");
            }
        });

        taskList.setOnItemLongClickListener(
                (parent, view, position, id) -> {

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle(R.string.delete_title)
                            .setMessage(getString(
                                    R.string.delete_message,
                                    position
                            ))
                            .setPositiveButton(
                                    R.string.yes,
                                    (dialog, which) -> {
                                        tasks.remove(position);
                                        adapter.notifyDataSetChanged();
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
            return position;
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