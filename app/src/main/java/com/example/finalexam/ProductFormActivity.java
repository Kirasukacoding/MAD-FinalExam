package com.example.finalexam;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;
abstract class ProductFormActivity extends AppCompatActivity {
    EditText etName, etQuantity, etPrice, etDiscount;
    Spinner spinnerType;
    ImageView imgProduct;
    CheckBox cbTimed;
    LinearLayout layoutDates;
    Button btnStartDate, btnEndDate, btnDelete;
    DatabaseHelper db;
    String imageUri = null;
    String startDate = null;
    String endDate = null;
    Product oldProduct = null;
    String[] types = {"Fruit", "Vegetable", "Dairy", "Drink", "Bakery", "Snack", "Other"};
    ActivityResultLauncher<String[]> pickImage = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception e) {
                    }
                    imageUri = uri.toString();
                    showImage();
                }
            });
    abstract boolean isEdit();
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_form);
        db = new DatabaseHelper(this);
        TextView tvTitle = findViewById(R.id.tvFormTitle);
        etName = findViewById(R.id.etProductName);
        spinnerType = findViewById(R.id.spinnerType);
        etQuantity = findViewById(R.id.etQuantity);
        etPrice = findViewById(R.id.etPrice);
        imgProduct = findViewById(R.id.imgProduct);
        etDiscount = findViewById(R.id.etDiscountPercent);
        cbTimed = findViewById(R.id.cbTimedDiscount);
        layoutDates = findViewById(R.id.layoutDiscountDates);
        btnStartDate = findViewById(R.id.btnStartDate);
        btnEndDate = findViewById(R.id.btnEndDate);
        btnDelete = findViewById(R.id.btnDeleteProduct);
        Button btnPick = findViewById(R.id.btnPickImage);
        Button btnSave = findViewById(R.id.btnSaveProduct);
        spinnerType.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, types));
        if (isEdit()) {
            tvTitle.setText("Edit Product");
            btnSave.setText("Save");
        }
        btnPick.setOnClickListener(view -> {
            pickImage.launch(new String[]{"image/*"});
        });
        cbTimed.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                layoutDates.setVisibility(View.VISIBLE);
                if (startDate == null) {
                    startDate = DateUtil.today();
                }
            } else {
                layoutDates.setVisibility(View.GONE);
            }
            updateDateButtons();
        });
        btnStartDate.setOnClickListener(view -> pickDate(true));
        btnEndDate.setOnClickListener(view -> pickDate(false));
        btnSave.setOnClickListener(view -> saveProduct());
        if (isEdit()) {
            long id = getIntent().getLongExtra(MainActivity.EXTRA_PRODUCT_ID, -1);
            oldProduct = db.getProduct(id);
            if (oldProduct == null) {
                Toast.makeText(this, "Product not found", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            fillForm(oldProduct);
            btnDelete.setVisibility(View.VISIBLE);
            btnDelete.setOnClickListener(view -> deleteProduct());
        }
        updateDateButtons();
    }
    private void fillForm(Product product) {
        etName.setText(product.name);
        for (int i = 0; i < types.length; i++) {
            if (types[i].equals(product.type)) {
                spinnerType.setSelection(i);
            }
        }
        etQuantity.setText(String.valueOf(product.quantity));
        if (product.price == (long) product.price) {
            etPrice.setText(String.valueOf((long) product.price));
        } else {
            etPrice.setText(String.valueOf(product.price));
        }
        imageUri = product.imageUri;
        showImage();
        if (product.discountPercent > 0) {
            if (product.discountPercent == (int) product.discountPercent) {
                etDiscount.setText(String.valueOf((int) product.discountPercent));
            } else {
                etDiscount.setText(String.valueOf(product.discountPercent));
            }
            startDate = product.discountStartDate;
            endDate = product.discountEndDate;
            if (startDate != null || endDate != null) {
                cbTimed.setChecked(true);
                layoutDates.setVisibility(View.VISIBLE);
            }
        }
    }
    private void saveProduct() {
        String name = etName.getText().toString().trim();
        String type = spinnerType.getSelectedItem().toString();
        String quantityText = etQuantity.getText().toString().trim();
        String priceText = etPrice.getText().toString().trim();
        String discountText = etDiscount.getText().toString().trim();
        if (name.isEmpty()) {
            etName.setError("Product name cannot be empty");
            return;
        }
        int quantity = 0;
        try {
            quantity = Integer.parseInt(quantityText);
        } catch (Exception e) {
            etQuantity.setError("Quantity must be a number");
            return;
        }
        if (quantity < 0) {
            etQuantity.setError("Quantity cannot be negative");
            return;
        }
        double price = 0;
        try {
            price = Double.parseDouble(priceText);
        } catch (Exception e) {
            etPrice.setError("Price must be a number");
            return;
        }
        if (price <= 0) {
            etPrice.setError("Price must be greater than 0");
            return;
        }
        double discount = 0;
        String discountStart = null;
        String discountEnd = null;
        if (!discountText.isEmpty()) {
            try {
                discount = Double.parseDouble(discountText);
            } catch (Exception e) {
                etDiscount.setError("Discount must be a number");
                return;
            }
            if (discount < 0 || discount > 100) {
                etDiscount.setError("Discount must be 0-100");
                return;
            }
            if (discount > 0 && cbTimed.isChecked()) {
                discountStart = startDate;
                discountEnd = endDate;
                if (discountStart == null) {
                    Toast.makeText(this, "Please select start date", Toast.LENGTH_SHORT).show();
                    return;
                }
                if (discountEnd != null && discountEnd.compareTo(discountStart) < 0) {
                    Toast.makeText(this, "End date is before start date", Toast.LENGTH_SHORT).show();
                    return;
                }
            }
        }
        SharedPreferences pref = getSharedPreferences("shop_prefs", MODE_PRIVATE);
        String email = pref.getString("email", "");
        Product product = new Product();
        product.ownerEmail = email;
        product.name = name;
        product.type = type;
        product.quantity = quantity;
        product.price = price;
        product.imageUri = imageUri;
        product.discountPercent = discount;
        product.discountStartDate = discountStart;
        product.discountEndDate = discountEnd;
        if (isEdit()) {
            product.id = oldProduct.id;
            boolean result = db.updateProduct(product);
            if (result) {
                Toast.makeText(this, "Product updated", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update product", Toast.LENGTH_SHORT).show();
            }
        } else {
            long result = db.addProduct(product);
            if (result != -1) {
                Toast.makeText(this, "Product added", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to add product", Toast.LENGTH_SHORT).show();
            }
        }
    }
    private void deleteProduct() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Product")
                .setMessage("Delete product " + oldProduct.name + "?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    db.deleteProduct(oldProduct.id);
                    Toast.makeText(this, "Product deleted", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
    private void pickDate(boolean isStart) {
        String current = isStart ? startDate : endDate;
        Calendar calendar = DateUtil.toCalendar(current);
        new DatePickerDialog(this,
                (view, year, month, day) -> {
                    Calendar picked = Calendar.getInstance();
                    picked.set(year, month, day);
                    String date = DateUtil.formatDate(picked.getTime());
                    if (isStart) {
                        startDate = date;
                    } else {
                        endDate = date;
                    }
                    updateDateButtons();
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)).show();
    }
    private void updateDateButtons() {
        if (startDate == null) {
            btnStartDate.setText("Start Date");
        } else {
            btnStartDate.setText("Start: " + DateUtil.toDisplay(startDate));
        }
        if (endDate == null) {
            btnEndDate.setText("End Date");
        } else {
            btnEndDate.setText("End: " + DateUtil.toDisplay(endDate));
        }
    }
    private void showImage() {
        if (imageUri != null && !imageUri.isEmpty()) {
            try {
                imgProduct.setImageURI(Uri.parse(imageUri));
                return;
            } catch (Exception e) {
            }
        }
        imgProduct.setImageResource(R.drawable.ic_product_placeholder);
    }
}
