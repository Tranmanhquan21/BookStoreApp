package com.example.myapplication.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.myapplication.R;
import com.example.myapplication.adapter.SuggestedBookAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.dao.CartDAO;
import com.example.myapplication.model.Book;
import com.example.myapplication.model.CartItem;
import com.google.android.material.button.MaterialButton;
import com.squareup.picasso.Picasso;

import java.io.File;
import java.text.DecimalFormat;

public class BookDetailActivity extends AppCompatActivity {

    private TextView tvTitle, tvAuthor, tvPrice, tvBuyQuantity;
    private ImageView imgBook;
    private ImageButton btnIncrease, btnDecrease, btnBack, btnCart;
    private MaterialButton btnBuyNow, btnAddToCart;

    private BookDAO bookDAO;
    private CartDAO cartDAO;
    private Book book;
    private int quantity = 1; // số lượng mặc định

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_detail);

        initViews();

        bookDAO = new BookDAO(this);
        cartDAO = new CartDAO(this);

        // Nhận bookId từ Intent
        int bookId = getIntent().getIntExtra("bookId", -1);
        book = bookDAO.getBookById(bookId);

        if (book == null) {
            Toast.makeText(this, "Không tìm thấy sách", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        setupBookInfo();
        setupButtons();
        setupSuggestedBooks();
    }

    // ================= INIT VIEW =================
    private void initViews() {
        btnBack = findViewById(R.id.btnBack);
        btnCart = findViewById(R.id.btnCart);
        tvTitle = findViewById(R.id.tvTitle);
        tvAuthor = findViewById(R.id.tvAuthor);
        tvPrice = findViewById(R.id.tvPrice);
        tvBuyQuantity = findViewById(R.id.tvBuyQuantity);
        imgBook = findViewById(R.id.imgBook);
        btnIncrease = findViewById(R.id.btnIncrease);
        btnDecrease = findViewById(R.id.btnDecrease);
        btnBuyNow = findViewById(R.id.btnBuyNow);
        btnAddToCart = findViewById(R.id.btnAddToCart);
    }

    // ================= HIỂN THỊ DỮ LIỆU =================
    private void setupBookInfo() {
        tvTitle.setText(book.getTitle());
        tvAuthor.setText(book.getAuthor());

        DecimalFormat df = new DecimalFormat("#,###");
        tvPrice.setText(df.format(book.getPrice()) + " đ");

        loadBookImage(book.getImage());
        tvBuyQuantity.setText(String.valueOf(quantity));
    }

    private void loadBookImage(String path) {
        if (path != null && !path.isEmpty()) {
            File imgFile = new File(path);
            if (imgFile.exists()) {
                // Trường hợp ảnh là file trong bộ nhớ
                Picasso.get().load(imgFile)
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(imgBook);
            } else if (path.startsWith("http")) {
                // Trường hợp ảnh là URL online
                Picasso.get().load(Uri.parse(path))
                        .placeholder(R.mipmap.ic_launcher)
                        .error(R.mipmap.ic_launcher)
                        .into(imgBook);
            } else {
                // Trường hợp ảnh là tên trong drawable (ví dụ "book1")
                int resId = getResources().getIdentifier(path, "drawable", getPackageName());
                if (resId != 0) {
                    imgBook.setImageResource(resId);
                } else {
                    imgBook.setImageResource(R.mipmap.ic_launcher);
                }
            }
        } else {
            imgBook.setImageResource(R.mipmap.ic_launcher);
        }
    }


    // ================= BUTTONS =================
    private void setupButtons() {
        btnBack.setOnClickListener(v -> onBackPressed());

        btnCart.setOnClickListener(v -> {
            Intent intent = new Intent(BookDetailActivity.this, MainActivity.class);
            intent.putExtra("openFragment", "cart");
            startActivity(intent);
        });

        btnIncrease.setOnClickListener(v -> {
            if (quantity < book.getQuantity()) {
                quantity++;
                tvBuyQuantity.setText(String.valueOf(quantity));
                animateClick(v);
            }
        });

        btnDecrease.setOnClickListener(v -> {
            if (quantity > 1) {
                quantity--;
                tvBuyQuantity.setText(String.valueOf(quantity));
                animateClick(v);
            }
        });

        btnAddToCart.setOnClickListener(v -> {
            CartItem item = createCartItem();
            boolean success = cartDAO.addToCart(item);
            Toast.makeText(this,
                    success ? "Đã thêm vào giỏ hàng" : "Sách đã có trong giỏ",
                    Toast.LENGTH_SHORT).show();
        });

        btnBuyNow.setOnClickListener(v -> {
            CartItem item = createCartItem();
            Intent intent = new Intent(BookDetailActivity.this, CheckoutActivity.class);
            intent.putExtra("buyNowItem", item);
            startActivity(intent);
        });
    }

    // ================= GỢI Ý SÁCH =================
    private void setupSuggestedBooks() {
        RecyclerView rvSuggested = findViewById(R.id.rvSuggestedBooks);
        rvSuggested.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));

        SuggestedBookAdapter adapter = new SuggestedBookAdapter(
                this,
                bookDAO.getSuggestedBooks(book.getId()),
                b -> {
                    Intent intent = new Intent(BookDetailActivity.this, BookDetailActivity.class);
                    intent.putExtra("bookId", b.getId());
                    startActivity(intent);
                }
        );
        rvSuggested.setAdapter(adapter);
    }

    // ================= SUPPORT =================
    private CartItem createCartItem() {
        CartItem item = new CartItem();
        item.setBookId(book.getId());
        item.setTitle(book.getTitle());
        item.setPrice(book.getPrice());
        item.setImage(book.getImage());
        item.setQuantity(quantity);
        item.setSelected(true);
        return item;
    }

    private void animateClick(View v) {
        v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(100)
                .withEndAction(() -> v.animate().scaleX(1f).scaleY(1f).setDuration(100).start())
                .start();
    }
}
