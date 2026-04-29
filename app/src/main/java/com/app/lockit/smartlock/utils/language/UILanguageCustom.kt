package com.app.lockit.smartlock.utils.language

import android.content.Context
import android.content.SharedPreferences
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.RelativeLayout
import com.app.lockit.smartlock.R
import com.app.lockit.smartlock.databinding.LayoutLanguageCustomBinding
import com.app.lockit.smartlock.model.LanguageModel
import java.util.ArrayList

class UILanguageCustom : RelativeLayout, LanguageCustomAdapter.OnItemClickListener {
    private lateinit var adapterEng: LanguageCustomAdapter
    private lateinit var adapterPor: LanguageCustomAdapter
    private lateinit var adapterHindi: LanguageCustomAdapter

    private var isVisibleHindi = false
    private var isVisibleEng = false
    private var isVisiblePor = false
    private val ctx: Context
    private val dataEng: ArrayList<LanguageModel> = ArrayList()
    private val dataPor: ArrayList<LanguageModel> = ArrayList()
    private val dataHindi: ArrayList<LanguageModel> = ArrayList()
    private var onItemClickListener: OnItemClickListener? = null
    private lateinit var binding: LayoutLanguageCustomBinding
    private var isItemLanguageSelected = false

    constructor(context: Context) : super(context) {
        ctx = context
        initView()
    }

    constructor(context: Context, attrs: AttributeSet) : super(context, attrs) {
        ctx = context
        initView()
    }

    private fun initView() {
        binding = LayoutLanguageCustomBinding.inflate(LayoutInflater.from(ctx), this, true)
        binding.languageES.ivAvatar.setImageResource(R.drawable.flag_es)
        binding.languageES.tvTitle.text = "Spanish"
        binding.languageHindi.ivAvatar.setImageResource(R.drawable.flag_hi)
        binding.languageHindi.tvTitle.text = "Hindi"
        binding.languageFR.tvTitle.text = "French"
        binding.languageFR.ivAvatar.setImageResource(R.drawable.flag_fr)
        binding.languagePor.tvTitle.text = "Portuguese"
        binding.languagePor.ivAvatar.setImageResource(R.drawable.flag_portugese)
        binding.languagePor.imgCountries.setImageResource(R.drawable.img_por)

        adapterEng = LanguageCustomAdapter(dataEng)
        adapterEng.setOnItemClickListener(this)
        binding.rcvLanguageCollap1.adapter = adapterEng
        adapterHindi = LanguageCustomAdapter(dataHindi)
        adapterHindi.setOnItemClickListener(this)
        binding.rcvLanguageCollap2.adapter = adapterHindi
        adapterPor = LanguageCustomAdapter(dataPor)
        adapterPor.setOnItemClickListener(this)
        binding.rcvLanguageCollap3.adapter = adapterPor

        binding.languageHindi.imgCountries.visibility = GONE
        binding.languageHindi.animHand.visibility = GONE
        binding.languagePor.animHand.visibility = GONE

        binding.languageES.llNotColap.setOnClickListener {
            binding.languageES.imgSelected.setImageResource(R.drawable.ic_checked_language)
            binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
            adapterPor.unselectAll()
            adapterEng.unselectAll()
            adapterHindi.unselectAll()
            isItemLanguageSelected = true
            saveSelectedLanguage(TYPE_FIXED_SPANISH, -1)
            onItemClickListener?.onItemClickListener(0, isItemLanguageSelected)
            binding.languageEnglishCollapse.animHand.visibility = GONE
        }

        binding.languageFR.llNotColap.setOnClickListener {
            binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
            binding.languageFR.imgSelected.setImageResource(R.drawable.ic_checked_language)
            adapterPor.unselectAll()
            adapterEng.unselectAll()
            adapterHindi.unselectAll()
            isItemLanguageSelected = true
            saveSelectedLanguage(TYPE_FIXED_FRENCH, -1)
            onItemClickListener?.onItemClickListener(0, isItemLanguageSelected)
            binding.languageEnglishCollapse.animHand.visibility = GONE
        }

        binding.languageHindi.itemCollap.setOnClickListener {
            isVisibleHindi = !isVisibleHindi
            binding.rcvLanguageCollap2.visibility = if (isVisibleHindi) View.VISIBLE else View.GONE
            onItemClickListener?.onItemClickListener(0, isItemLanguageSelected)
            binding.languageEnglishCollapse.animHand.visibility = GONE
        }

        binding.languageEnglishCollapse.itemCollap.setOnClickListener {
            isVisibleEng = !isVisibleEng
            binding.rcvLanguageCollap1.visibility = if (isVisibleEng) View.VISIBLE else View.GONE
            onItemClickListener?.onItemClickListener(0, isItemLanguageSelected)
            binding.languageEnglishCollapse.animHand.visibility = GONE
        }

        binding.languagePor.itemCollap.setOnClickListener {
            isVisiblePor = !isVisiblePor
            binding.rcvLanguageCollap3.visibility = if (isVisiblePor) View.VISIBLE else View.GONE
            onItemClickListener?.onItemClickListener(0, isItemLanguageSelected)
            binding.languageEnglishCollapse.animHand.visibility = GONE
        }

        loadSavedLanguage()
    }

    fun upDateData(
        dataEng1: ArrayList<LanguageModel>?,
        hindi: ArrayList<LanguageModel>?,
        dataPor1: ArrayList<LanguageModel>?
    ) {
        dataPor.clear()
        dataHindi.clear()
        dataEng.clear()
        if (dataPor1 != null && dataPor1.isNotEmpty()) dataPor.addAll(dataPor1)
        if (hindi != null && hindi.isNotEmpty()) dataHindi.addAll(hindi)
        if (dataEng1 != null && dataEng1.isNotEmpty()) dataEng.addAll(dataEng1)
        adapterPor.notifyDataSetChanged()
        adapterHindi.notifyDataSetChanged()
        adapterEng.notifyDataSetChanged()
        loadSavedLanguage()
    }

    fun setOnItemClickListener(onItemClickListener: OnItemClickListener?) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onItemNewClick(position: Int, itemTabModel: LanguageModel) {
        isItemLanguageSelected = true
        val type =
            when {
                dataEng.contains(itemTabModel) -> TYPE_ENGLISH
                dataHindi.contains(itemTabModel) -> TYPE_HINDI
                dataPor.contains(itemTabModel) -> TYPE_PORTUGUESE
                else -> -1
            }
        saveSelectedLanguage(type, position)
        onItemClickListener?.onItemClickListener(position, isItemLanguageSelected)
        binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
        binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
    }

    override fun onPreviousPosition(pos: Int) {
        onItemClickListener?.onPreviousPosition(pos)
    }

    private fun saveSelectedLanguage(type: Int, position: Int) {
        val prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val editor: SharedPreferences.Editor = prefs.edit()
        editor.putInt(KEY_SELECTED_LANGUAGE_TYPE, type)
        editor.putInt(KEY_SELECTED_LANGUAGE_POSITION, position)
        editor.apply()
    }

    private fun loadSavedLanguage() {
        val prefs = ctx.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val type = prefs.getInt(KEY_SELECTED_LANGUAGE_TYPE, -1)
        val position = prefs.getInt(KEY_SELECTED_LANGUAGE_POSITION, -1)
        if (type != -1) {
            isItemLanguageSelected = true
            when (type) {
                TYPE_FIXED_SPANISH -> {
                    binding.languageES.imgSelected.setImageResource(R.drawable.ic_checked_language)
                    binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    adapterPor.unselectAll()
                    adapterEng.unselectAll()
                    adapterHindi.unselectAll()
                }

                TYPE_FIXED_FRENCH -> {
                    binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    binding.languageFR.imgSelected.setImageResource(R.drawable.ic_checked_language)
                    adapterPor.unselectAll()
                    adapterEng.unselectAll()
                    adapterHindi.unselectAll()
                }

                TYPE_ENGLISH -> {
                    binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    adapterEng.selectPosition(position)
                    adapterPor.unselectAll()
                    adapterHindi.unselectAll()
                    if (!isVisibleEng) {
                        isVisibleEng = true
                        binding.rcvLanguageCollap1.visibility = View.VISIBLE
                    }
                }

                TYPE_HINDI -> {
                    binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    adapterHindi.selectPosition(position)
                    adapterEng.unselectAll()
                    adapterPor.unselectAll()
                    if (!isVisibleHindi) {
                        isVisibleHindi = true
                        binding.rcvLanguageCollap2.visibility = View.VISIBLE
                    }
                }

                TYPE_PORTUGUESE -> {
                    binding.languageES.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    binding.languageFR.imgSelected.setImageResource(R.drawable.ic_unchecked_language)
                    adapterPor.selectPosition(position)
                    adapterEng.unselectAll()
                    adapterHindi.unselectAll()
                    if (!isVisiblePor) {
                        isVisiblePor = true
                        binding.rcvLanguageCollap3.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    interface OnItemClickListener {
        fun onItemClickListener(position: Int, isItemLanguageSelected: Boolean)
        fun onPreviousPosition(pos: Int)
    }

    companion object {
        private const val PREF_NAME = "language_preferences"
        private const val KEY_SELECTED_LANGUAGE_TYPE = "selected_language_type"
        private const val KEY_SELECTED_LANGUAGE_POSITION = "selected_language_position"
        private const val TYPE_FIXED_SPANISH = 1
        private const val TYPE_FIXED_FRENCH = 2
        private const val TYPE_ENGLISH = 3
        private const val TYPE_HINDI = 4
        private const val TYPE_PORTUGUESE = 5
    }
}
