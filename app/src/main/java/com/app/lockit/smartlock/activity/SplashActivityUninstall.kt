package com.app.lockit.smartlock.activity;

import android.content.Intent;

import com.app.lockit.smartlock.R;
import com.app.lockit.smartlock.base.BaseActivity;
import com.app.lockit.smartlock.databinding.ActivitySplashBinding;
import com.app.lockit.smartlock.utils.SystemUtil;
import com.mallegan.ads.callback.AdCallback;
import com.mallegan.ads.util.AppOpenManager;
import com.mallegan.ads.util.ConsentHelper;


public class SplashActivityUninstall extends BaseActivity {
    ActivitySplashBinding binding;

    @Override
    public void bind() {
        SystemUtil.setLocale(this);
        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ConsentHelper consentHelper = ConsentHelper.getInstance(this);
        if (!consentHelper.canLoadAndShowAds()) {
            consentHelper.reset();
        }
        consentHelper.obtainConsentAndShow(this, this::loadAds);
    }

    private void loadAds() {
        new Thread(() -> {
            for (int progress = 0; progress <= 99; progress++) {
                final int currentProgress = progress;

                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
                if (currentProgress == 99) {
                    runOnUiThread(() -> {
                        AppOpenManager.getInstance().loadOpenAppAdSplash(
                                SplashActivityUninstall.this,
                                getString(R.string.open_splash_uninstall),
                                1000,
                                60000,
                                true,
                                new AdCallback() {
                                    @Override
                                    public void onNextAction() {
                                        super.onNextAction();
                                        Intent intent = new Intent(SplashActivityUninstall.this, UninstallActivity.class);
                                        startActivity(intent);
                                        finish();
                                    }
                                }
                        );

                    });
                }
            }
        }).start();
    }


    @Override
    public void onBackPressed() {

    }

}
