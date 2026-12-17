package com.example.aplikasi_sibantu.ui.about

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aplikasi_sibantu.BuildConfig
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.databinding.ActivityAboutBinding

/**
 * Halaman "Tentang SiBantu" sesuai docs/desain/33_tentang_sibantu.png.
 * Satu Activity bersama yang dibuka dari Profil Pencari dan Profil Penyedia.
 */
class AboutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAboutBinding
    private var lastClickElapsedMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityAboutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        bindVersion()
        setupFeatureList()
        setupTeamList()
        setupActions()
    }

    private fun applySystemBarInsets() {
        val baseHeaderTop = binding.headerContent.paddingTop
        val baseScrollBottom = binding.scrollAbout.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.scrollAbout) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom

            binding.headerContent.setPadding(
                binding.headerContent.paddingLeft,
                baseHeaderTop + statusBarTop,
                binding.headerContent.paddingRight,
                binding.headerContent.paddingBottom,
            )
            binding.scrollAbout.setPadding(
                binding.scrollAbout.paddingLeft,
                binding.scrollAbout.paddingTop,
                binding.scrollAbout.paddingRight,
                baseScrollBottom + navBarBottom,
            )
            insets
        }
        ViewCompat.requestApplyInsets(binding.scrollAbout)
    }

    private fun bindVersion() {
        binding.tvAboutVersion.text =
            getString(R.string.about_version_format, BuildConfig.VERSION_NAME)
    }

    private fun setupFeatureList() {
        val features = listOf(
            AboutFeatureItem(
                iconRes = R.drawable.ic_about_dual_role,
                iconBgRes = R.drawable.bg_about_icon_mint,
                titleRes = R.string.about_feature_1_title,
                descRes = R.string.about_feature_1_desc,
            ),
            AboutFeatureItem(
                iconRes = R.drawable.ic_about_search_filter,
                iconBgRes = R.drawable.bg_about_icon_peach,
                titleRes = R.string.about_feature_2_title,
                descRes = R.string.about_feature_2_desc,
            ),
            AboutFeatureItem(
                iconRes = R.drawable.ic_about_chat_tracking,
                iconBgRes = R.drawable.bg_about_icon_sky,
                titleRes = R.string.about_feature_3_title,
                descRes = R.string.about_feature_3_desc,
            ),
            AboutFeatureItem(
                iconRes = R.drawable.ic_about_escrow,
                iconBgRes = R.drawable.bg_about_icon_sun,
                titleRes = R.string.about_feature_4_title,
                descRes = R.string.about_feature_4_desc,
            ),
            AboutFeatureItem(
                iconRes = R.drawable.ic_about_verification,
                iconBgRes = R.drawable.bg_about_icon_mint,
                titleRes = R.string.about_feature_5_title,
                descRes = R.string.about_feature_5_desc,
            ),
        )

        binding.rvAboutFeatures.layoutManager = LinearLayoutManager(this)
        binding.rvAboutFeatures.adapter = AboutFeatureAdapter(features)
    }

    private fun setupTeamList() {
        val members = listOf(
            AboutTeamMemberItem(
                photoRes = R.drawable.img_tim_nayla,
                nameRes = R.string.about_team_1_name,
                roleRes = R.string.about_team_1_role,
                nimRes = R.string.about_team_1_nim,
                emailRes = R.string.about_team_1_email,
                roleBgRes = R.drawable.bg_about_badge_mint,
                accentColorRes = R.color.sibantu_primary_deep,
                avatarRingColorRes = R.color.sibantu_mint,
            ),
            AboutTeamMemberItem(
                photoRes = R.drawable.img_tim_rafida,
                nameRes = R.string.about_team_2_name,
                roleRes = R.string.about_team_2_role,
                nimRes = R.string.about_team_2_nim,
                emailRes = R.string.about_team_2_email,
                roleBgRes = R.drawable.bg_about_badge_peach,
                accentColorRes = R.color.sibantu_accent_text,
                avatarRingColorRes = R.color.sibantu_accent_soft,
            ),
            AboutTeamMemberItem(
                photoRes = R.drawable.img_tim_dahlia,
                nameRes = R.string.about_team_3_name,
                roleRes = R.string.about_team_3_role,
                nimRes = R.string.about_team_3_nim,
                emailRes = R.string.about_team_3_email,
                roleBgRes = R.drawable.bg_about_badge_sky,
                accentColorRes = R.color.sibantu_info,
                avatarRingColorRes = R.color.sibantu_sky,
            ),
        )

        binding.rvAboutTeam.layoutManager = LinearLayoutManager(this)
        binding.rvAboutTeam.adapter = AboutTeamAdapter(members)
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.cardSocialInstagram.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            openSocialLink(
                platformName = getString(R.string.about_social_instagram_label),
                rawUrl = getString(R.string.about_social_instagram_url),
            )
        }

        binding.cardSocialTiktok.setOnClickListener {
            if (!allowDebouncedClick()) return@setOnClickListener
            openSocialLink(
                platformName = getString(R.string.about_social_tiktok_label),
                rawUrl = getString(R.string.about_social_tiktok_url),
            )
        }
    }

    private fun openSocialLink(platformName: String, rawUrl: String) {
        val url = rawUrl.trim()
        if (url.isEmpty()) {
            Toast.makeText(
                this,
                getString(R.string.about_social_link_unavailable, platformName),
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addCategory(Intent.CATEGORY_BROWSABLE)
            }
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                getString(R.string.about_social_open_error, platformName),
                Toast.LENGTH_LONG,
            ).show()
        } catch (_: Exception) {
            Toast.makeText(
                this,
                getString(R.string.about_social_open_error, platformName),
                Toast.LENGTH_LONG,
            ).show()
        }
    }

    private fun allowDebouncedClick(): Boolean {
        val now = SystemClock.elapsedRealtime()
        if (now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) return false
        lastClickElapsedMs = now
        return true
    }

    companion object {
        private const val CLICK_DEBOUNCE_MS = 500L

        fun createIntent(context: Context): Intent =
            Intent(context, AboutActivity::class.java)
    }
}
