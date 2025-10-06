package com.example.myapplication.ui;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.R;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.dao.CategoryDAO;
import com.example.myapplication.model.Book;
import com.example.myapplication.model.Category;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.List;

public class AddBookActivity extends AppCompatActivity {

    private static final int PICK_IMAGE_REQUEST = 1;

    EditText etTitle, etAuthor, etPrice, etQuantity;
    ImageView imgBook;
    Button btnChooseImage, btnAddBook;
    Spinner spinnerCategory;
    ImageButton btnBack;

    Uri imageUri;
    BookDAO bookDAO;
    Book editingBook; // nếu != null thì đang sửa
    List<Category> categories;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etPrice = findViewById(R.id.etPrice);
        etQuantity = findViewById(R.id.etQuantity);
        imgBook = findViewById(R.id.imgBook);
        btnChooseImage = findViewById(R.id.btnChooseImage);
        btnAddBook = findViewById(R.id.btnAddBook);
        btnBack = findViewById(R.id.btnBackAddBook);
        spinnerCategory = findViewById(R.id.spinnerCategory);

        bookDAO = new BookDAO(this);

        btnBack.setOnClickListener(v -> onBackPressed());

        // Load category vào spinner
        CategoryDAO categoryDAO = new CategoryDAO(this);
        categories = categoryDAO.getAllCategories();
        ArrayAdapter<Category> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                categories
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);

        // Nhận dữ liệu nếu đang sửa
        editingBook = (Book) getIntent().getSerializableExtra("editBook");
        if (editingBook != null) {
            fillBookData(editingBook);
            btnAddBook.setText("Cập nhật sách");
        }

        btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            startActivityForResult(Intent.createChooser(intent, "Chọn ảnh sách"), PICK_IMAGE_REQUEST);
        });

        btnAddBook.setOnClickListener(v -> {
            if (editingBook != null) {
                updateBook();
            } else {
                addBook();
            }
        });
    }

    private void fillBookData(Book book) {
        etTitle.setText(book.getTitle());
        etAuthor.setText(book.getAuthor());
        etPrice.setText(String.valueOf(book.getPrice()));
        etQuantity.setText(String.valueOf(book.getQuantity()));
        if (book.getImage() != null && !book.getImage().isEmpty()) {
            File imgFile = new File(book.getImage());
            if (imgFile.exists()) {
                imgBook.setImageBitmap(BitmapFactory.decodeFile(book.getImage()));
            }
        }
        // Set spinnerCategory về đúng categoryId
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).getId() == book.getCategoryId()) {
                spinnerCategory.setSelection(i);
                break;
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if(requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null){
            imageUri = data.getData();
            imgBook.setImageURI(imageUri);
        }
    }

    private String saveImageToInternalStorage(Uri uri){
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            String filename = "book_" + System.currentTimeMillis() + ".jpg";
            File file = new File(getFilesDir(), filename);
            FileOutputStream fos = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, fos);
            fos.close();
            return file.getAbsolutePath();
        } catch (Exception e){
            e.printStackTrace();
            return null;
        }
    }

    private void addBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int quantity;
        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá tiền và số lượng phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        String imagePath = "";
        if (imageUri != null) {
            String savedPath = saveImageToInternalStorage(imageUri);
            if (savedPath != null) imagePath = savedPath;
        }

        Category selectedCategory = (Category) spinnerCategory.getSelectedItem();
        int categoryId = selectedCategory.getId();

        Book book = new Book(title, author, price, quantity, imagePath, categoryId);
        if (bookDAO.addBook(book)) {
            Toast.makeText(this, "Thêm sách thành công", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Thêm sách thất bại", Toast.LENGTH_SHORT).show();
        }
    }

    private void updateBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        if (title.isEmpty() || author.isEmpty() || priceStr.isEmpty() || quantityStr.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;
        int quantity;
        try {
            price = Double.parseDouble(priceStr);
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Giá tiền và số lượng phải là số hợp lệ", Toast.LENGTH_SHORT).show();
            return;
        }

        String imagePath = editingBook.getImage(); // giữ ảnh cũ
        if (imageUri != null) {
            String savedPath = saveImageToInternalStorage(imageUri);
            if (savedPath != null) imagePath = savedPath;
        }

        Category selectedCategory = (Category) spinnerCategory.getSelectedItem();
        int categoryId = selectedCategory.getId();

        editingBook.setTitle(title);
        editingBook.setAuthor(author);
        editingBook.setPrice(price);
        editingBook.setQuantity(quantity);
        editingBook.setImage(imagePath);
        editingBook.setCategoryId(categoryId);

        boolean updated = bookDAO.updateBook(editingBook);
        if (updated) {
            Toast.makeText(this, "Cập nhật thành công", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Cập nhật thất bại", Toast.LENGTH_SHORT).show();
        }
    }
}
