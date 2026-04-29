package com.app.lockit.smartlock.utils;

import android.content.Context;
import android.content.Intent;

import com.app.lockit.smartlock.R;
import com.app.lockit.smartlock.activity.ActivityFullCallback;
import com.app.lockit.smartlock.base.BaseActivity;
import com.app.lockit.smartlock.databinding.ActivityNativeFullBinding;


public class LoadNativeFull extends BaseActivity {
    ActivityNativeFullBinding binding;
    public static final String EXTRA_NATIVE_AD_ID = "extra_native_ad_id";

    private static ActivityFullCallback callback;

    public static void open(Context context,String id, ActivityFullCallback cb) {
        callback = cb;
        Intent intent = new Intent(context, LoadNativeFull.class);
        intent.putExtra(EXTRA_NATIVE_AD_ID,id);
        context.startActivity(intent);
    }

    @Override
    public void bind() {
        SystemConfiguration.setStatusBarColor(this, R.color.transparent, SystemConfiguration.IconColor.ICON_DARK);
        binding = ActivityNativeFullBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        String adId;
        if (getIntent().hasExtra(EXTRA_NATIVE_AD_ID)) {
            adId = getIntent().getStringExtra(EXTRA_NATIVE_AD_ID);
        } else {
            adId = getString(Integer.parseInt(""));
        }

        loadNativeFull(adId);
    }

    private void loadNativeFull(String adId) {

    }
    int count = 0;

    @Override
    protected void onResume() {
        super.onResume();
        count++;
        if (count >= 2) {
            if (callback != null) {
                callback.onResultFromActivityFull();
            }
            finish();
        }
    }

}
