package com.example.finalexam;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
public class MainActivity extends AppCompatActivity {
    public static final String EXTRA_PRODUCT_ID = "product_id";
    DatabaseHelper db;
    SharedPreferences pref;
    ProductAdapter adapter;
    List<Product> productList = new ArrayList<>();
    TextView tvShopName, tvOwnerInfo, tvTransactionDate, tvEmpty;
    String transactionDate = DateUtil.today();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DatabaseHelper(this);
        pref = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        String email = pref.getString("email", null);
        if (email == null) {
            goToLogin();
            return;
        }
        tvShopName = findViewById(R.id.tvShopName);
        tvOwnerInfo = findViewById(R.id.tvOwnerInfo);
        tvTransactionDate = findViewById(R.id.tvTransactionDate);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvShopName.setText(pref.getString("shop_name", ""));
        tvOwnerInfo.setText("Owner: " + pref.getString("owner_name", "") + " (" + email + ")");
        RecyclerView recycler = findViewById(R.id.recyclerProducts);
        recycler.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ProductAdapter(productList, product -> {
            Intent intent = new Intent(MainActivity.this, EditProductActivity.class);
            intent.putExtra(EXTRA_PRODUCT_ID, product.id);
            startActivity(intent);
        });
        recycler.setAdapter(adapter);
        Button btnLogout = findViewById(R.id.btnLogout);
        Button btnAddProduct = findViewById(R.id.btnAddProduct);
        Button btnChangeDate = findViewById(R.id.btnChangeTransactionDate);
        Button btnToday = findViewById(R.id.btnToday);
        btnLogout.setOnClickListener(view -> {
            pref.edit().clear().apply();
            goToLogin();
        });
        btnAddProduct.setOnClickListener(view -> {
            startActivity(new Intent(MainActivity.this, AddProductActivity.class));
        });
        btnChangeDate.setOnClickListener(view -> showDatePicker());
        btnToday.setOnClickListener(view -> {
            transactionDate = DateUtil.today();
            loadProducts();
        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (pref != null && pref.getString("email", null) != null) {
            loadProducts();
        }
    }
    private void loadProducts() {
        String email = pref.getString("email", "");
        tvTransactionDate.setText(DateUtil.toDisplay(transactionDate));
        productList = db.getProducts(email, transactionDate);
        adapter.setProductList(productList);
        if (productList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            tvEmpty.setVisibility(View.GONE);
        }
    }
    private void showDatePicker() {
        Calendar calendar = DateUtil.toCalendar(transactionDate);
        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, year, month, day) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, day);
                    transactionDate = DateUtil.formatDate(picked.getTime());
                    loadProducts();
                    Toast.makeText(this,
                            "Transaction date: " + DateUtil.toDisplay(transactionDate),
                            Toast.LENGTH_SHORT).show();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }
    private void goToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
