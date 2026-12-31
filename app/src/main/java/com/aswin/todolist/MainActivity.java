
package com.aswin.todolist;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    EditText etTask;
    Button btnAdd;
    ListView listTasks;

    ArrayList<String> tasks = new ArrayList<>();
    TaskAdapter adapter;
    SharedPreferences preferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etTask = findViewById(R.id.etTask);
        btnAdd = findViewById(R.id.btnAdd);
        listTasks = findViewById(R.id.listTasks);

        preferences = getSharedPreferences("TodoData", MODE_PRIVATE);

        Set<String> savedTasks = preferences.getStringSet("tasks", new HashSet<>());
        tasks.addAll(savedTasks);

        adapter = new TaskAdapter();
        listTasks.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> {
            String task = etTask.getText().toString().trim();

            if (task.isEmpty()) {
                Toast.makeText(this, "Enter a task", Toast.LENGTH_SHORT).show();
                return;
            }

            tasks.add(task);
            adapter.notifyDataSetChanged();
            etTask.setText("");
            saveTasks();
        });
    }

    class TaskAdapter extends ArrayAdapter<String> {

        TaskAdapter() {
            super(MainActivity.this, R.layout.task_item, R.id.txtTask, tasks);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {

            View row = getLayoutInflater().inflate(R.layout.task_item, parent, false);

            TextView txtTask = row.findViewById(R.id.txtTask);
            Button btnDeleteTask = row.findViewById(R.id.btnDeleteTask);

            String task = tasks.get(position);
            txtTask.setText(task);

            txtTask.setOnClickListener(v -> {
                if (task.startsWith("✓ ")) {
                    tasks.set(position, task.substring(2));
                } else {
                    tasks.set(position, "✓ " + task);
                }

                notifyDataSetChanged();
                saveTasks();
            });

            btnDeleteTask.setOnClickListener(v -> {
                tasks.remove(position);
                notifyDataSetChanged();
                saveTasks();

                Toast.makeText(MainActivity.this,
                        "Task deleted", Toast.LENGTH_SHORT).show();
            });

            return row;
        }
    }

    private void saveTasks() {
        preferences.edit()
                .putStringSet("tasks", new HashSet<>(tasks))
                .apply();
    }
}
