package com.example.finalexam;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;
public class DatabaseHelper extends SQLiteOpenHelper {
    public DatabaseHelper(Context context) {
        super(context, "shop.db", null, 1);
    }
    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "shop_name TEXT, owner_name TEXT, email TEXT UNIQUE, password TEXT)");
        db.execSQL("CREATE TABLE products (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "owner_email TEXT, name TEXT, type TEXT, quantity INTEGER, price REAL, image_uri TEXT)");
        db.execSQL("CREATE TABLE discounts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "product_id INTEGER, percent REAL, start_date TEXT, end_date TEXT)");
    }
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS users");
        db.execSQL("DROP TABLE IF EXISTS products");
        db.execSQL("DROP TABLE IF EXISTS discounts");
        onCreate(db);
    }
    public boolean registerUser(String shopName, String ownerName, String email, String password) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("shop_name", shopName);
        values.put("owner_name", ownerName);
        values.put("email", email);
        values.put("password", password);
        long result = db.insert("users", null, values);
        return result != -1;
    }
    public ShopUser checkLogin(String email, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("users", null,
                "email = ? AND password = ?",
                new String[]{email, password}, null, null, null);
        ShopUser user = null;
        if (cursor.moveToFirst()) {
            user = new ShopUser();
            user.id = cursor.getLong(0);
            user.shopName = cursor.getString(1);
            user.ownerName = cursor.getString(2);
            user.email = cursor.getString(3);
            user.password = cursor.getString(4);
        }
        cursor.close();
        return user;
    }
    public long addProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("owner_email", product.ownerEmail);
        values.put("name", product.name);
        values.put("type", product.type);
        values.put("quantity", product.quantity);
        values.put("price", product.price);
        values.put("image_uri", product.imageUri);
        long id = db.insert("products", null, values);
        if (id != -1 && product.discountPercent > 0) {
            saveDiscount(id, product);
        }
        return id;
    }
    public boolean updateProduct(Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("owner_email", product.ownerEmail);
        values.put("name", product.name);
        values.put("type", product.type);
        values.put("quantity", product.quantity);
        values.put("price", product.price);
        values.put("image_uri", product.imageUri);
        int result = db.update("products", values, "id = ?",
                new String[]{String.valueOf(product.id)});
        if (result > 0) {
            deleteDiscount(product.id);
            if (product.discountPercent > 0) {
                saveDiscount(product.id, product);
            }
        }
        return result > 0;
    }
    public boolean deleteProduct(long productId) {
        SQLiteDatabase db = getWritableDatabase();
        deleteDiscount(productId);
        int result = db.delete("products", "id = ?",
                new String[]{String.valueOf(productId)});
        return result > 0;
    }
    public Product getProduct(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("products", null, "id = ?",
                new String[]{String.valueOf(id)}, null, null, null);
        Product product = null;
        if (cursor.moveToFirst()) {
            product = readProduct(cursor);
        }
        cursor.close();
        if (product != null) {
            loadDiscount(product, DateUtil.today());
        }
        return product;
    }
    public List<Product> getProducts(String email, String transactionDate) {
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("products", null, "owner_email = ?",
                new String[]{email}, null, null, null);
        while (cursor.moveToNext()) {
            list.add(readProduct(cursor));
        }
        cursor.close();
        for (Product product : list) {
            loadDiscount(product, transactionDate);
        }
        return list;
    }
    private Product readProduct(Cursor cursor) {
        Product product = new Product();
        product.id = cursor.getLong(cursor.getColumnIndexOrThrow("id"));
        product.ownerEmail = cursor.getString(cursor.getColumnIndexOrThrow("owner_email"));
        product.name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
        product.type = cursor.getString(cursor.getColumnIndexOrThrow("type"));
        product.quantity = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
        product.price = cursor.getDouble(cursor.getColumnIndexOrThrow("price"));
        product.imageUri = cursor.getString(cursor.getColumnIndexOrThrow("image_uri"));
        return product;
    }
    private void saveDiscount(long productId, Product product) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("product_id", productId);
        values.put("percent", product.discountPercent);
        values.put("start_date", product.discountStartDate);
        values.put("end_date", product.discountEndDate);
        db.insert("discounts", null, values);
    }
    private void deleteDiscount(long productId) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("discounts", "product_id = ?",
                new String[]{String.valueOf(productId)});
    }
    private void loadDiscount(Product product, String transactionDate) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.query("discounts", null, "product_id = ?",
                new String[]{String.valueOf(product.id)}, null, null, null);
        if (cursor.moveToFirst()) {
            product.discountPercent = cursor.getDouble(cursor.getColumnIndexOrThrow("percent"));
            product.discountStartDate = cursor.getString(cursor.getColumnIndexOrThrow("start_date"));
            product.discountEndDate = cursor.getString(cursor.getColumnIndexOrThrow("end_date"));
            product.discountActive = DateUtil.isInRange(transactionDate,
                    product.discountStartDate, product.discountEndDate);
        }
        cursor.close();
    }
}
