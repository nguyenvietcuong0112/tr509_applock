package com.app.lockit.smartlock;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.app.lockit.smartlock.activity.MainActivity;
import com.app.lockit.smartlock.activity.ThemePreviewActivity;

public class ThemeFragment extends Fragment {

    private View view;
    private View tabColor, tabImage;
    private ImageView imgTabColor, imgTabImage;
    private TextView txtTabColor, txtTabImage;
    private GridLayout gridColors, gridImages;
    private PinCodeManager pinCodeManager;
    private boolean isShowingImages = false;

    // Expanded Palette matching the image
    private final int[] colors = {
            Color.parseColor("#4dabf7"), // Blue
            Color.parseColor("#ffa94d"), // Orange
            Color.parseColor("#9775fa"), // Purple
            Color.parseColor("#ff8787"), // Pink
            Color.parseColor("#fd7e14"), // Deep Orange
            Color.parseColor("#66d9e8"), // Cyan
            Color.parseColor("#be4bdb"), // Violet
            Color.parseColor("#ebb44d"), // Tan
            Color.parseColor("#faa2c1"), // Soft Pink
            Color.parseColor("#343a40"), // Charcoal
            Color.parseColor("#51cf66"), // Green
            Color.parseColor("#a61e4d") // Maroon
    };

    // User provided images
    private final int[] images = {
            R.drawable.image1,
            R.drawable.image2,
            R.drawable.image3,
            R.drawable.image4,
            R.drawable.image5,
            R.drawable.image6,
            R.drawable.image7,
            R.drawable.image8,
            R.drawable.image9,
            R.drawable.image10,
            R.drawable.image11,
            R.drawable.image12
    };

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        view = inflater.inflate(R.layout.fragment_theme, container, false);
        pinCodeManager = new PinCodeManager(requireContext());

        initViews();
        setupTabs();
        populateColors();
        populateImages();

        updateTabUI();

        return view;
    }

    private void initViews() {
        tabColor = view.findViewById(R.id.tabColor);
        tabImage = view.findViewById(R.id.tabImage);
        imgTabColor = view.findViewById(R.id.imgTabColor);
        imgTabImage = view.findViewById(R.id.imgTabImage);
        txtTabColor = view.findViewById(R.id.txtTabColor);
        txtTabImage = view.findViewById(R.id.txtTabImage);
        gridColors = view.findViewById(R.id.gridColors);
        gridImages = view.findViewById(R.id.gridImages);
    }

    private void setupTabs() {
        tabColor.setOnClickListener(v -> {
            if (isShowingImages) {
                isShowingImages = false;
                updateTabUI();
            }
        });

        tabImage.setOnClickListener(v -> {
            if (!isShowingImages) {
                isShowingImages = true;
                updateTabUI();
            }
        });
    }

    private void updateTabUI() {
        if (!isShowingImages) {
            // Colors active
            tabColor.setBackgroundResource(R.drawable.bg_button_blue);
            imgTabColor.setColorFilter(Color.WHITE);
            txtTabColor.setTextColor(Color.WHITE);
            gridColors.setVisibility(View.VISIBLE);

            tabImage.setBackgroundResource(R.drawable.bg_button_gray);
            imgTabImage.setColorFilter(Color.parseColor("#999999"));
            txtTabImage.setTextColor(Color.parseColor("#999999"));
            gridImages.setVisibility(View.GONE);
        } else {
            // Images active
            tabColor.setBackgroundResource(R.drawable.bg_button_gray);
            imgTabColor.setColorFilter(Color.parseColor("#999999"));
            txtTabColor.setTextColor(Color.parseColor("#999999"));
            gridColors.setVisibility(View.GONE);

            tabImage.setBackgroundResource(R.drawable.bg_button_blue);
            imgTabImage.setColorFilter(Color.WHITE);
            txtTabImage.setTextColor(Color.WHITE);
            gridImages.setVisibility(View.VISIBLE);
        }
    }

    private void populateColors() {
        gridColors.removeAllViews();
        for (int color : colors) {
            View itemView = createThemeItem(color, false);
            gridColors.addView(itemView);
        }
    }

    private void populateImages() {
        gridImages.removeAllViews();
        for (int resId : images) {
            View itemView = createThemeItem(resId, true);
            gridImages.addView(itemView);
        }
    }

    private View createThemeItem(int value, boolean isImage) {
        View itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_theme, gridColors, false);

        ImageView imgBackground = itemView.findViewById(R.id.imgThemeBackground);
        if (isImage) {
            imgBackground.setImageResource(value);
        } else {
            imgBackground.setBackgroundColor(value);
        }

        itemView.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ThemePreviewActivity.class);
            intent.putExtra(ThemePreviewActivity.EXTRA_IS_IMAGE, isImage);
            intent.putExtra(ThemePreviewActivity.EXTRA_THEME_VALUE, value);
            if (getActivity() != null) {
                getActivity().startActivityForResult(intent, MainActivity.REQUEST_THEME);
            }
        });

        // Add proper margins for grid
        GridLayout.LayoutParams params = (GridLayout.LayoutParams) itemView.getLayoutParams();
        int margin = dpToPx(4);
        params.setMargins(margin, margin, margin, margin);
        // Set width to 0 and weight to 1 to evenly distribute 3 columns
        params.width = 0;
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        itemView.setLayoutParams(params);

        return itemView;
    }

    private void highlightSelection() {
        // Future: Add checkmark to selected item
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }
}
