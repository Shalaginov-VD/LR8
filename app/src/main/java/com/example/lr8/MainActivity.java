package com.example.lr8;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class MainActivity extends AppCompatActivity {

    private Button btnPost;
    private EditText editRus, editMath, editInform, editSocial, editChemistry, editPhysics, editEng, editGeo;

    protected OkHttpClient client=new OkHttpClient().newBuilder().build();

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
        editRus = findViewById(R.id.editRus);
        editMath = findViewById(R.id.editMath);
        editInform = findViewById(R.id.editInform);
        editSocial = findViewById(R.id.editSocial);
        editChemistry = findViewById(R.id.editChemistry);
        editPhysics = findViewById(R.id.editPhysics);
        editEng = findViewById(R.id.editEng);
        editGeo = findViewById(R.id.editGeo);

        btnPost.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (validate()) {
                OkHttpHandler handler=new OkHttpHandler();
                handler.execute();
                }
            }
        });
    }

    private boolean validate() {
        if (editRus.getText().toString().trim().isEmpty() || editMath.getText().toString().trim().isEmpty()){
            AlertDialog.Builder builder = new AlertDialog.Builder(MainActivity.this);
            builder.setMessage("Отсутствует одно из обязательных полей\n(Русский язык, Математика)");
            builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    dialog.dismiss();
                }
            });
            builder.setCancelable(false);
            builder.show();

            return false;
        }

        List<EditText> allFields = new ArrayList<>();
        allFields.add(editRus);
        allFields.add(editMath);
        allFields.add(editInform);
        allFields.add(editSocial);
        allFields.add(editChemistry);
        allFields.add(editPhysics);
        allFields.add(editEng);
        allFields.add(editGeo);

        for (EditText field : allFields) {
            String text = field.getText().toString().trim();
            if (!text.isEmpty()) {
                int score = Integer.parseInt(text);
                if (score < 0 || score > 100) {
                    Toast pointToast = Toast.makeText(MainActivity.this, "Проверьте корректность введенных данных", Toast.LENGTH_SHORT);
                    pointToast.show();
                    return false;
                }
            }
        }

        return true;
    }

    private int getScore(EditText editText) {
        String text = editText.getText().toString().trim();
        if (text.isEmpty()) {
            return 0;
        }
        return Integer.parseInt(text);
    }

    private String createJsonBody() {
        try {
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("rus", getScore(editRus));
            jsonObject.put("math", getScore(editMath));
            jsonObject.put("inform", getScore(editInform));
            jsonObject.put("social", getScore(editSocial));
            jsonObject.put("chemistry", getScore(editChemistry));
            jsonObject.put("physics", getScore(editPhysics));
            jsonObject.put("eng", getScore(editEng));
            jsonObject.put("geo", getScore(editGeo));

            return jsonObject.toString();
        } catch (JSONException e) {
            e.printStackTrace();
            return "{}";
        }
    }

    public class OkHttpHandler extends AsyncTask<Void,Void,String>{
        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            btnPost.setEnabled(false);
        }

        @Override
        protected String doInBackground(Void ... voids) {
            MediaType JSON = MediaType.parse("application/json; charset=utf-8");
            RequestBody body = RequestBody.create(createJsonBody(), JSON);

            Request.Builder builder=new Request.Builder();

            Request request=builder.url("https://nti.urfu.ru/ege-calc/json")
                    .post(body)
                    .addHeader("Content-Type", "application/json")
                    .build();

            try {
                Response response = client.newCall(request).execute();
                if (response.isSuccessful() && response.body() != null) {
                    return response.body().string();
                } else {
                    return "Ошибка: " + response.code();
                }
            } catch (IOException e) {
                e.printStackTrace();
                return "Ошибка соединения: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            super.onPostExecute(result);
            btnPost.setEnabled(true);

            String formmatedResult = parseResult(result);
            openResultActivity(formmatedResult);
        }
    }

    private String parseResult(String jsonResponse) {
        try {
            JSONArray directions = new JSONArray(jsonResponse);

            if (directions.length() > 0) {
                StringBuilder resultText = new StringBuilder();
                resultText.append("Специальность:\n");

                for (int i = 0; i < directions.length(); i++) {
                    JSONObject direction = directions.getJSONObject(i);

                    if (direction.has("specialty_name")) {
                        String name = direction.getString("specialty_name");
                        resultText.append("\n").append(name).append("\n");
                    }
                }
                return resultText.toString();
            } else {
                return "Нет результатов";
            }
        } catch (JSONException e) {
            return "Ошибка обработки ответа: " + e.getMessage() +"\nОтвет сервера:\n" + jsonResponse;
        }
    }

    private void openResultActivity(String result) {
        Intent intent = new Intent(MainActivity.this, ResultActivity.class);
        intent.putExtra("RESULT", result);
        startActivity(intent);
    }
}