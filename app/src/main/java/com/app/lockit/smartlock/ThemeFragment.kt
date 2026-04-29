package com.app.lockit.smartlock

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.app.lockit.smartlock.activity.MainActivity
import com.app.lockit.smartlock.activity.ThemePreviewActivity

class ThemeFragment : Fragment() {
    private lateinit var root: View
    private lateinit var tabColor: View
    private lateinit var tabImage: View
    private lateinit var imgTabColor: ImageView
    private lateinit var imgTabImage: ImageView
    private lateinit var txtTabColor: TextView
    private lateinit var txtTabImage: TextView
    private lateinit var gridColors: GridLayout
    private lateinit var gridImages: GridLayout
    private var isShowingImages = false

    private val colors = intArrayOf(
        Color.parseColor("#4dabf7"),
        Color.parseColor("#ffa94d"),
        Color.parseColor("#9775fa"),
        Color.parseColor("#ff8787"),
        Color.parseColor("#fd7e14"),
        Color.parseColor("#66d9e8"),
        Color.parseColor("#be4bdb"),
        Color.parseColor("#ebb44d"),
        Color.parseColor("#faa2c1"),
        Color.parseColor("#343a40"),
        Color.parseColor("#51cf66"),
        Color.parseColor("#a61e4d")
    )
    private val images = intArrayOf(
        R.drawable.image1, R.drawable.image2, R.drawable.image3, R.drawable.image4,
        R.drawable.image5, R.drawable.image6, R.drawable.image7, R.drawable.image8,
        R.drawable.image9, R.drawable.image10, R.drawable.image11, R.drawable.image12
    )

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        root = inflater.inflate(R.layout.fragment_theme, container, false)
        initViews()
        setupTabs()
        populateColors()
        populateImages()
        updateTabUI()
        return root
    }

    private fun initViews() {
        tabColor = root.findViewById(R.id.tabColor)
        tabImage = root.findViewById(R.id.tabImage)
        imgTabColor = root.findViewById(R.id.imgTabColor)
        imgTabImage = root.findViewById(R.id.imgTabImage)
        txtTabColor = root.findViewById(R.id.txtTabColor)
        txtTabImage = root.findViewById(R.id.txtTabImage)
        gridColors = root.findViewById(R.id.gridColors)
        gridImages = root.findViewById(R.id.gridImages)
    }

    private fun setupTabs() {
        tabColor.setOnClickListener {
            if (isShowingImages) {
                isShowingImages = false
                updateTabUI()
            }
        }
        tabImage.setOnClickListener {
            if (!isShowingImages) {
                isShowingImages = true
                updateTabUI()
            }
        }
    }

    private fun updateTabUI() {
        if (!isShowingImages) {
            tabColor.setBackgroundResource(R.drawable.bg_button_blue)
            imgTabColor.setColorFilter(Color.WHITE)
            txtTabColor.setTextColor(Color.WHITE)
            gridColors.visibility = View.VISIBLE
            tabImage.setBackgroundResource(R.drawable.bg_button_gray)
            imgTabImage.setColorFilter(Color.parseColor("#999999"))
            txtTabImage.setTextColor(Color.parseColor("#999999"))
            gridImages.visibility = View.GONE
        } else {
            tabColor.setBackgroundResource(R.drawable.bg_button_gray)
            imgTabColor.setColorFilter(Color.parseColor("#999999"))
            txtTabColor.setTextColor(Color.parseColor("#999999"))
            gridColors.visibility = View.GONE
            tabImage.setBackgroundResource(R.drawable.bg_button_blue)
            imgTabImage.setColorFilter(Color.WHITE)
            txtTabImage.setTextColor(Color.WHITE)
            gridImages.visibility = View.VISIBLE
        }
    }

    private fun populateColors() {
        gridColors.removeAllViews()
        for (color in colors) gridColors.addView(createThemeItem(color, false))
    }

    private fun populateImages() {
        gridImages.removeAllViews()
        for (resId in images) gridImages.addView(createThemeItem(resId, true))
    }

    private fun createThemeItem(value: Int, isImage: Boolean): View {
        val itemView = LayoutInflater.from(requireContext()).inflate(R.layout.item_theme, gridColors, false)
        val imgBackground: ImageView = itemView.findViewById(R.id.imgThemeBackground)
        if (isImage) imgBackground.setImageResource(value) else imgBackground.setBackgroundColor(value)
        itemView.setOnClickListener {
            val intent = Intent(requireContext(), ThemePreviewActivity::class.java)
            intent.putExtra(ThemePreviewActivity.EXTRA_IS_IMAGE, isImage)
            intent.putExtra(ThemePreviewActivity.EXTRA_THEME_VALUE, value)
            activity?.startActivityForResult(intent, MainActivity.REQUEST_THEME)
        }
        val params = itemView.layoutParams as GridLayout.LayoutParams
        val margin = dpToPx(4)
        params.setMargins(margin, margin, margin, margin)
        params.width = 0
        params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
        itemView.layoutParams = params
        return itemView
    }

    private fun dpToPx(dp: Int): Int = (dp * resources.displayMetrics.density).toInt()
}
