package com.skm.multipdfviewer.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.text.HtmlCompat
import androidx.core.view.WindowCompat
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.skm.multipdfviewer.R
import com.skm.multipdfviewer.databinding.ActivityOnboardingBinding
import com.skm.multipdfviewer.databinding.ItemOnboardingBinding
import com.skm.multipdfviewer.utils.AppPrefs

class OnboardingActivity : BaseActivity() {

    private lateinit var binding: ActivityOnboardingBinding

    data class OnboardingPage(
        val imageRes: Int,
        val title: String,
        @StringRes val descriptionRes: Int
    )

    private var pages = ArrayList<OnboardingPage>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // If already shown once, go straight to NewMainActivity
        if (AppPrefs.isOnboardingCompleted(this)) {
            openMainAndFinish()
            return
        }

        // Draw illustration behind the top status bar
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityOnboardingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        pages.add(
            OnboardingPage(
                imageRes = R.drawable.onboard_1,
                title = resources.getString(R.string.onboard_one_title),
                descriptionRes = R.string.onboard_one
            ))

        pages.add(
            OnboardingPage(
                imageRes = R.drawable.onboard_2,
                title = resources.getString(R.string.onboard_two_title),
                descriptionRes = R.string.onboard_two
            )
        )

        binding.viewPager.adapter = OnboardingAdapter(pages)
        setupIndicators()
        updatePageUI(0)

        binding.viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                updatePageUI(position)
            }
        })

        binding.btnSkip.setOnClickListener {
            completeOnboarding()
        }

        binding.btnNext.setOnClickListener {
            if (binding.viewPager.currentItem + 1 < pages.size) {
                binding.viewPager.currentItem += 1
            } else {
                completeOnboarding()
            }
        }

        binding.btnGetStarted.setOnClickListener {
            completeOnboarding()
        }
    }

    private fun setupIndicators() {
        binding.layoutIndicators.removeAllViews()
        val marginPx = (4 * resources.displayMetrics.density).toInt()

        for (i in pages.indices) {
            val dot = ImageView(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(marginPx, 0, marginPx, 0)
                }
            }
            binding.layoutIndicators.addView(dot)
        }
    }

    private fun updatePageUI(position: Int) {
        for (i in 0 until binding.layoutIndicators.childCount) {
            val dot = binding.layoutIndicators.getChildAt(i) as ImageView
            val drawableRes = if (i == position) {
                R.drawable.bg_indicator_active
            } else {
                R.drawable.bg_indicator_inactive
            }
            dot.setImageDrawable(ContextCompat.getDrawable(this, drawableRes))
        }

        val isLastPage = position == pages.lastIndex
        binding.layoutSkipNext.visibility = if (isLastPage) View.GONE else View.VISIBLE
        binding.btnGetStarted.visibility = if (isLastPage) View.VISIBLE else View.GONE
    }

    private fun completeOnboarding() {
        AppPrefs.setOnboardingCompleted(this@OnboardingActivity,
            true)
        openMainAndFinish()
    }

    private fun openMainAndFinish() {
        startActivity(Intent(this, NewMainActivity::class.java))
        finish()
    }

    private class OnboardingAdapter(
        private val items: List<OnboardingPage>
    ) : RecyclerView.Adapter<OnboardingAdapter.PageViewHolder>() {

        inner class PageViewHolder(val itemBinding: ItemOnboardingBinding) :
            RecyclerView.ViewHolder(itemBinding.root)

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PageViewHolder {
            val itemBinding = ItemOnboardingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
            return PageViewHolder(itemBinding)
        }

        override fun onBindViewHolder(holder: PageViewHolder, position: Int) {
            val item = items[position]
            with(holder.itemBinding) {
                ivOnboarding.setImageResource(item.imageRes)
                tvTitle.text = item.title
                val rawHtml = root.context.getString(item.descriptionRes)
                tvDescription.text = HtmlCompat.fromHtml(rawHtml, HtmlCompat.FROM_HTML_MODE_LEGACY)
            }
        }

        override fun getItemCount(): Int = items.size
    }
}
