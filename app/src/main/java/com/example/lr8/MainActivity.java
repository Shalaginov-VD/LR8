package com.example.lr8;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends AppCompatActivity {

    private Button btnPost;
    private TextView textViewResponse;
    private EditText editPoint;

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

        btnPost = findViewById(R.id.btnPost);
        textViewResponse = findViewById(R.id.response);
        editPoint = findViewById(R.id.editPoint);

        btnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (editPoint.getText().toString().isEmpty()) {
                    Toast.makeText(MainActivity.this, "Отсутствует поле", Toast.LENGTH_SHORT).show();
                    return;
                }
                postData(editPoint.getText().toString());
            }
        });

    }

    private void postData(String point) {
        Retrofit retrofit = new Retrofit.Builder().baseUrl("https://nti.urfu.ru/ege-calc/").addConverterFactory(GsonConverterFactory.create()).build();
        RetrofitAPI retrofitAPI = retrofit.create(RetrofitAPI.class);
        DataModal modal = new DataModal(point);
        Call<DataModal> call = retrofitAPI.createPost(modal);
        call.enqueue(new Callback<DataModal>() {
            @Override
            public void onResponse(Call<DataModal> call, Response<DataModal> response) {
                Toast.makeText(MainActivity.this, "Добавлены данные", Toast.LENGTH_SHORT).show();
                editPoint.setText("");
                DataModal responseFromAPI = response.body();
                String responseString = "Код: " + response.code() + "\nБаллы: " + responseFromAPI.getPoint();
                textViewResponse.setText(responseString);
            }

            @Override
            public void onFailure(Call<DataModal> call, Throwable t) {
                textViewResponse.setText("Ошибка: " + t.getMessage());
            }
        });
    }
}