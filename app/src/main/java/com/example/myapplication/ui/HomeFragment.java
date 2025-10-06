package com.example.myapplication.ui;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.widget.ViewPager2;

import com.example.myapplication.R;
import com.example.myapplication.adapter.BannerAdapter;
import com.example.myapplication.adapter.BookHomeAdapter;
import com.example.myapplication.adapter.FlashSaleAdapter;
import com.example.myapplication.adapter.MenuAdapter;
import com.example.myapplication.dao.BookDAO;
import com.example.myapplication.model.Book;
import com.example.myapplication.model.MenuItemModel;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class HomeFragment extends Fragment {

    private static final String PREF_NAME = "BannerPrefs";
    private int clickedBannerPos = -1;
    private TextView tvCountdown;
    private CountDownTimer countDownTimer;

    private List<Object> bannerList;
    private BannerAdapter bannerAdapter;

    private RecyclerView rvFlashSale, recyclerMenu, rvSearchResult;
    private FlashSaleAdapter flashSaleAdapter;
    private MenuAdapter menuAdapter;
    private BookHomeAdapter searchAdapter;

    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private ImageView ivCart;

    private BookDAO bookDAO;
    private List<Book> flashSaleBooks;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Launcher chọn ảnh cho banner
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                        Uri imageUri = result.getData().getData();
                        if (clickedBannerPos != -1) {
                            bannerList.set(clickedBannerPos, imageUri);
                            bannerAdapter.notifyItemChanged(clickedBannerPos);

                            SharedPreferences prefs = requireContext()
                                    .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
                            prefs.edit()
                                    .putString("banner_" + clickedBannerPos, imageUri.toString())
                                    .apply();
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.activity_home, container, false);

        // Flash Sale RecyclerView ngang
        rvFlashSale = view.findViewById(R.id.rvFlashSale);
        LinearLayoutManager flashSaleLayoutManager = new LinearLayoutManager(getContext(),
                LinearLayoutManager.HORIZONTAL, false);
        rvFlashSale.setLayoutManager(flashSaleLayoutManager);

        tvCountdown = view.findViewById(R.id.tvCountdown);

        // Menu RecyclerView
        recyclerMenu = view.findViewById(R.id.recyclerMenu);
        recyclerMenu.setLayoutManager(new GridLayoutManager(getContext(), 4));
        menuAdapter = new MenuAdapter(getMenuList());
        recyclerMenu.setAdapter(menuAdapter);

        // Banner
        ViewPager2 viewPagerBanner = view.findViewById(R.id.viewPagerBannet);
        bannerList = new ArrayList<>();
        bannerList.add(R.drawable.panner);
        bannerList.add(R.drawable.panner2);
        bannerList.add(R.drawable.panner3);

        bannerAdapter = new BannerAdapter(requireContext(), bannerList);
        viewPagerBanner.setAdapter(bannerAdapter);

        // Book DAO
        bookDAO = new BookDAO(getContext());
        flashSaleBooks = new ArrayList<>(bookDAO.getAllBooks());
        Collections.shuffle(flashSaleBooks); // trộn ngẫu nhiên

        // Adapter Flash Sale
        flashSaleAdapter = new FlashSaleAdapter(getContext(), flashSaleBooks);
        rvFlashSale.setAdapter(flashSaleAdapter);

        // Search
        EditText etSearch = view.findViewById(R.id.etSearch);
        rvSearchResult = view.findViewById(R.id.rvSearchResult);
        rvSearchResult.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvSearchResult.setVisibility(View.GONE);
        ivCart = view.findViewById(R.id.ivCart);
        searchAdapter = new BookHomeAdapter(getContext(), new ArrayList<>(), book -> {
            Intent intent = new Intent(getContext(), BookDetailActivity.class);
            intent.putExtra("bookId", book.getId());
            startActivity(intent);
        });
        rvSearchResult.setAdapter(searchAdapter);

        ivCart.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectCartTab();
            }
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String keyword = s.toString().trim();
                if (keyword.isEmpty()) {
                    rvFlashSale.setVisibility(View.VISIBLE);
                    rvSearchResult.setVisibility(View.GONE);
                } else {
                    List<Book> results = bookDAO.searchBooks(keyword);
                    searchAdapter.updateList(results);
                    rvFlashSale.setVisibility(View.GONE);
                    rvSearchResult.setVisibility(View.VISIBLE);
                }
            }
        });

        // Menu click listener
        menuAdapter.setOnMenuClickListener(item -> {
            String title = item.getTitle();
            if (title.equals("Flash Sale")) {
                startActivity(new Intent(getContext(), FlashSaleActivity.class));
            } else if (title.equals("Sách Mới")) {
                startActivity(new Intent(getContext(), SachMoiActivity.class));
            } else if (title.equals("Manga")) {
                startActivity(new Intent(getContext(), MangaActivity.class));
            } else if (title.equals("Danh Mục")) {
                startActivity(new Intent(getContext(), ProductByCategoryActivity.class));
            }
        });

        // Layout Flash Sale phía trên RecyclerView cũng mở FlashSaleActivity khi click
        LinearLayout layoutFlashSale = view.findViewById(R.id.layoutFlashSale);
        layoutFlashSale.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), FlashSaleActivity.class);
            startActivity(intent);
        });

        // Click banner → chọn ảnh
        bannerAdapter.setOnBannerClickListener(position -> {
            clickedBannerPos = position;
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imagePickerLauncher.launch(intent);
        });

        // Auto scroll banner
        Handler handler = new Handler();
        Runnable runnable = new Runnable() {
            @Override
            public void run() {
                if (!bannerList.isEmpty()) {
                    int next = (viewPagerBanner.getCurrentItem() + 1) % bannerList.size();
                    viewPagerBanner.setCurrentItem(next, true);
                    handler.postDelayed(this, 3000);
                }
            }
        };
        handler.postDelayed(runnable, 3000);

        // 🔹 Bắt đầu countdown khung Flash Sale 3 tiếng
        startFlashSaleCountdown();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (flashSaleBooks != null && flashSaleAdapter != null) {
            flashSaleBooks.clear();
            flashSaleBooks.addAll(bookDAO.getAllBooks());
            Collections.shuffle(flashSaleBooks);
            flashSaleAdapter.notifyDataSetChanged();
        }
    }

    // 🔹 Tính thời gian còn lại của khung 3 tiếng và tạo CountDownTimer
    private void startFlashSaleCountdown() {
        // Hủy timer cũ nếu có
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        Calendar calendar = Calendar.getInstance();
        long now = System.currentTimeMillis();

        int currentHour = calendar.get(Calendar.HOUR_OF_DAY);
        int startBlock = (currentHour / 3) * 3;

        calendar.set(Calendar.HOUR_OF_DAY, startBlock + 3);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= now) {
            calendar.add(Calendar.HOUR_OF_DAY, 3);
        }

        long millisUntilNextBlock = calendar.getTimeInMillis() - now;

        countDownTimer = new CountDownTimer(millisUntilNextBlock, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int hours = (int) (millisUntilFinished / 1000) / 3600;
                int minutes = (int) ((millisUntilFinished / 1000) % 3600) / 60;
                int seconds = (int) (millisUntilFinished / 1000) % 60;
                String time = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds);
                tvCountdown.setText(time);
            }

            @Override
            public void onFinish() {
                tvCountdown.setText("00:00:00");
                startFlashSaleCountdown(); // 🔁 Tự khởi động lại cho khung mới
            }
        };

        countDownTimer.start();
    }

    private List<MenuItemModel> getMenuList() {
        List<MenuItemModel> list = new ArrayList<>();
        list.add(new MenuItemModel(R.drawable.flashsale, "Flash Sale"));
        list.add(new MenuItemModel(R.drawable.sachmoi, "Sách Mới"));
        list.add(new MenuItemModel(R.drawable.discount, "Mã Giảm Giá"));
        list.add(new MenuItemModel(R.drawable.bansi, "Bán Sỉ"));
        list.add(new MenuItemModel(R.drawable.manga, "Manga"));
        list.add(new MenuItemModel(R.drawable.books, "Alpha Books"));
        list.add(new MenuItemModel(R.drawable.sbook, "SBooks"));
        list.add(new MenuItemModel(R.drawable.vanhoc, "Danh Mục"));
        return list;
    }
}
