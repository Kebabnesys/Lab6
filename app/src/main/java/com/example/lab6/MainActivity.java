package com.example.lab6;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.lab6.utils.ApiDataReader;
import com.example.lab6.utils.AsyncDataLoader;
import com.example.lab6.utils.Constants;

import java.io.IOException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    private ListView lv_items;
    private TextView status;
    private Switch asyncTask;
    private ArrayAdapter listAdapter;
    private ArrayList<String> factsList;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        this.lv_items = findViewById(R.id.lv_items);
        this.status = findViewById(R.id.status);
        this.asyncTask = findViewById(R.id.asyncTask);

        this.factsList = new ArrayList<>();
        this.listAdapter = new ArrayAdapter<>(getApplicationContext(), android.R.layout.simple_list_item_1, this.factsList);
        this.lv_items.setAdapter(this.listAdapter);
    }
    public void onBtnGetDataClick(View view) {
        this.status.setText(R.string.loading_data);
        if(this.asyncTask.isChecked()){
            getDataByAsyncTask();
            Toast.makeText(this, R.string.msg_using_async_task, Toast.LENGTH_LONG).show();
        }
        else{
            getDataByThread();
            Toast.makeText(this, R.string.msg_using_thread, Toast.LENGTH_LONG).show();
        }
    }
    public void getDataByAsyncTask(){
        new AsyncDataLoader() {
            @Override
            public void onPostExecute(String result) {
                status.setText(getString(R.string.data_loaded) + result);
                factsList.add(result);
                listAdapter.notifyDataSetChanged();
            }
        }.execute(Constants.RANDOM_FACTS_API_URL);
    }
    public void getDataByThread() {
        this.status.setText(R.string.loading_data);
        Runnable getDataAndDisplayRunnable = new Runnable() {
            @Override
            public void run() {
                try {
                    final String result = ApiDataReader.getValuesFromApi(Constants.RANDOM_FACTS_API_URL);
                    Runnable updateUIRunnable = new Runnable() {
                        @Override
                        public void run() {
                            status.setText(getString(R.string.data_loaded) + result);
                            factsList.add(result);
                            listAdapter.notifyDataSetChanged();
                        }
                    };
                    runOnUiThread(updateUIRunnable);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        };
        Thread thread = new Thread(getDataAndDisplayRunnable);
        thread.start();
    }
}