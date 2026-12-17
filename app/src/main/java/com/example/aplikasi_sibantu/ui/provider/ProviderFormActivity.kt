package com.example.aplikasi_sibantu.ui.provider

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.OpenableColumns
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.auth.UserAccount
import com.example.aplikasi_sibantu.data.provider.ProviderSubmitResult
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepository
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.data.remote.model.ProviderOwnProfileDto
import com.example.aplikasi_sibantu.databinding.ActivityProviderFormBinding
import kotlinx.coroutines.launch

class ProviderFormActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProviderFormBinding
    private lateinit var serverProviderStatusRepository: ServerProviderStatusRepository
    private lateinit var currentUser: UserAccount

    private var selectedGender: String? = null
    // Disimpan hanya di memori untuk pratinjau & unggah; tidak pernah disimpan permanen di HP
    private var selectedKtpUri: Uri? = null
    private var selectedSupportingDocUri: Uri? = null
    private var isResubmission = false
    private var isSubmitting = false

    private val ktpPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri: Uri? ->
        if (uri != null) {
            selectedKtpUri = uri
            binding.ivKtpPreview.setImageURI(uri)
            binding.layoutKtpPlaceholder.visibility = View.GONE
            binding.layoutKtpPreview.visibility = View.VISIBLE
            binding.boxKtpUpload.setBackgroundResource(R.drawable.bg_dashed_box_teal)
            binding.tvKtpError.visibility = View.GONE
        }
    }

    private val supportingDocLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            val fileName = resolveDisplayName(uri) ?: "Dokumen dipilih"
            selectedSupportingDocUri = uri
            binding.tvSupportingDocTitle.text = fileName
            binding.tvSupportingDocSubtitle.text = getString(R.string.provider_supporting_change)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        val user = AuthRepositoryProvider.get(this).getCurrentUser()
        if (user == null) {
            finish()
            return
        }
        currentUser = user
        serverProviderStatusRepository = ServerProviderStatusRepositoryProvider.get(this)
        isResubmission = intent.getBooleanExtra(EXTRA_ALLOW_RESUBMIT, false)

        binding = ActivityProviderFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applySystemBarInsets()
        bindAccountData()
        setupGenderOptions()
        setupDistrictDropdown()
        setupDocumentPickers()
        setupFieldWatchers()
        setupActions()
        verifyServerStatusBeforeForm()
    }

    /**
     * Cek status penyedia langsung dari API:
     * - Pending -> arahkan ke layar Menunggu Verifikasi (cegah kirim ganda).
     * - Approved -> arahkan ke Dashboard Penyedia.
     * - Rejected -> izinkan kirim ulang formulir dan isi otomatis data sebelumnya.
     */
    private fun verifyServerStatusBeforeForm() {
        lifecycleScope.launch {
            when (val status = serverProviderStatusRepository.fetchLiveStatus()) {
                is ServerProviderStatusResult.Pending -> {
                    val districtLabel = formatDistrictForUi(status.profile.district)
                    openSubmittedScreen(currentUser.fullName, districtLabel)
                }
                is ServerProviderStatusResult.Approved -> {
                    startActivity(Intent(this@ProviderFormActivity, ProviderMainActivity::class.java))
                    finish()
                }
                is ServerProviderStatusResult.Rejected -> {
                    isResubmission = true
                    prefillRejectedProfile(status.profile)
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    Toast.makeText(this@ProviderFormActivity, status.message, Toast.LENGTH_LONG).show()
                    finish()
                }
                else -> Unit
            }
        }
    }

    private fun prefillRejectedProfile(profile: ProviderOwnProfileDto) {
        if (selectedGender == null && !profile.gender.isNullOrBlank()) {
            selectGender(profile.gender)
        }
        if (binding.actvDistrict.text.isNullOrBlank() && !profile.district.isNullOrBlank()) {
            binding.actvDistrict.setText(formatDistrictForUi(profile.district), false)
        }
        if (binding.etVillage.text.isNullOrBlank() && !profile.village.isNullOrBlank()) {
            binding.etVillage.setText(profile.village)
        }
        if (binding.etAddress.text.isNullOrBlank() && !profile.address.isNullOrBlank()) {
            binding.etAddress.setText(profile.address)
        }
        if (binding.etExperience.text.isNullOrBlank() && !profile.workExperience.isNullOrBlank()) {
            binding.etExperience.setText(profile.workExperience)
        }
    }

    private fun applySystemBarInsets() {
        val baseTopPadding = binding.topBar.paddingTop
        val baseFooterBottom = binding.layoutFooterSubmit.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(binding.rootProviderForm) { _, insets ->
            val statusBarTop = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
            val navBarBottom = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom
            val imeBottom = insets.getInsets(WindowInsetsCompat.Type.ime()).bottom

            binding.topBar.setPadding(
                binding.topBar.paddingLeft,
                baseTopPadding + statusBarTop,
                binding.topBar.paddingRight,
                binding.topBar.paddingBottom,
            )
            binding.layoutFooterSubmit.setPadding(
                binding.layoutFooterSubmit.paddingLeft,
                binding.layoutFooterSubmit.paddingTop,
                binding.layoutFooterSubmit.paddingRight,
                baseFooterBottom + maxOf(navBarBottom, imeBottom),
            )
            insets
        }
    }

    private fun bindAccountData() {
        binding.tvAccountName.text = currentUser.fullName
        binding.tvAccountEmail.text = currentUser.email
        binding.tvAccountPhone.text = currentUser.phone.ifBlank { "-" }
    }

    private fun setupGenderOptions() {
        binding.optionMale.setOnClickListener {
            selectGender(GENDER_MALE)
        }
        binding.optionFemale.setOnClickListener {
            selectGender(GENDER_FEMALE)
        }
    }

    private fun selectGender(gender: String) {
        selectedGender = gender
        val isMale = gender == GENDER_MALE

        binding.optionMale.setBackgroundResource(
            if (isMale) R.drawable.bg_gender_selected else R.drawable.bg_gender_unselected,
        )
        binding.ivRadioMale.setImageResource(
            if (isMale) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked,
        )

        binding.optionFemale.setBackgroundResource(
            if (!isMale) R.drawable.bg_gender_selected else R.drawable.bg_gender_unselected,
        )
        binding.ivRadioFemale.setImageResource(
            if (!isMale) R.drawable.ic_radio_checked else R.drawable.ic_radio_unchecked,
        )

        binding.tvGenderError.visibility = View.GONE
    }

    private fun setupDistrictDropdown() {
        // Wilayah awal resmi sesuai PRD: Kecamatan Bengkalis dan Kecamatan Bantan
        val districts = listOf(
            getString(R.string.provider_district_bengkalis),
            getString(R.string.provider_district_bantan),
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, districts)
        binding.actvDistrict.setAdapter(adapter)

        val openDropdown = View.OnClickListener {
            binding.actvDistrict.showDropDown()
        }
        binding.boxDistrict.setOnClickListener(openDropdown)
        binding.actvDistrict.setOnClickListener(openDropdown)

        binding.actvDistrict.setOnItemClickListener { _, _, _, _ ->
            binding.boxDistrict.setBackgroundResource(R.drawable.bg_field_outlined)
            binding.tvDistrictError.visibility = View.GONE
        }
    }

    private fun setupDocumentPickers() {
        binding.boxKtpUpload.setOnClickListener {
            if (!isSubmitting) ktpPickerLauncher.launch("image/*")
        }
        binding.tvChangeKtp.setOnClickListener {
            if (!isSubmitting) ktpPickerLauncher.launch("image/*")
        }

        binding.boxSupportingDoc.setOnClickListener {
            if (!isSubmitting) supportingDocLauncher.launch(arrayOf("application/pdf", "image/*"))
        }
    }

    private fun setupFieldWatchers() {
        binding.etVillage.doAfterTextChanged {
            binding.etVillage.setBackgroundResource(R.drawable.bg_field_outlined)
            binding.tvVillageError.visibility = View.GONE
        }
        binding.etAddress.doAfterTextChanged {
            binding.etAddress.setBackgroundResource(R.drawable.bg_field_outlined)
            binding.tvAddressError.visibility = View.GONE
        }
        binding.cbTerms.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.tvTermsError.visibility = View.GONE
            }
        }
        binding.tvTermsLabel.setOnClickListener {
            binding.cbTerms.isChecked = !binding.cbTerms.isChecked
        }
    }

    private fun setupActions() {
        binding.btnBack.setOnClickListener { finish() }
        binding.btnSubmit.setOnClickListener { submitForm() }
    }

    private fun submitForm() {
        if (isSubmitting) return

        val gender = selectedGender
        val district = binding.actvDistrict.text?.toString()?.trim().orEmpty()
        val village = binding.etVillage.text?.toString()?.trim().orEmpty()
        val address = binding.etAddress.text?.toString()?.trim().orEmpty()
        val experience = binding.etExperience.text?.toString()?.trim().orEmpty()
        val ktpUri = selectedKtpUri
        val termsAccepted = binding.cbTerms.isChecked

        var firstErrorView: View? = null

        if (gender == null) {
            binding.tvGenderError.text = getString(R.string.error_gender_required)
            binding.tvGenderError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.layoutGenderRow
        }

        if (district.isEmpty()) {
            binding.boxDistrict.setBackgroundResource(R.drawable.bg_input_soft_error)
            binding.tvDistrictError.text = getString(R.string.error_district_required)
            binding.tvDistrictError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.boxDistrict
        }

        if (village.isEmpty()) {
            binding.etVillage.setBackgroundResource(R.drawable.bg_input_soft_error)
            binding.tvVillageError.text = getString(R.string.error_village_required)
            binding.tvVillageError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.etVillage
        }

        if (address.isEmpty()) {
            binding.etAddress.setBackgroundResource(R.drawable.bg_input_soft_error)
            binding.tvAddressError.text = getString(R.string.error_address_required)
            binding.tvAddressError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.etAddress
        }

        if (ktpUri == null && !isResubmission) {
            binding.boxKtpUpload.setBackgroundResource(R.drawable.bg_dashed_box_error)
            binding.tvKtpError.text = getString(R.string.error_ktp_required)
            binding.tvKtpError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.boxKtpUpload
        }

        if (!termsAccepted) {
            binding.tvTermsError.text = getString(R.string.error_terms_required)
            binding.tvTermsError.visibility = View.VISIBLE
            firstErrorView = firstErrorView ?: binding.cardTerms
        }

        if (firstErrorView != null) {
            scrollToView(firstErrorView)
            return
        }

        setSubmitting(true)

        lifecycleScope.launch {
            val result = serverProviderStatusRepository.submitProviderProfile(
                gender = gender!!,
                districtLabel = district,
                village = village,
                address = address,
                workExperience = experience,
                ktpUri = ktpUri,
                supportingDocUri = selectedSupportingDocUri,
                termsAccepted = termsAccepted,
            )
            setSubmitting(false)

            when (result) {
                is ProviderSubmitResult.Success -> {
                    // Kosongkan referensi pratinjau KTP di memori segera setelah dikirim ke server
                    selectedKtpUri = null
                    selectedSupportingDocUri = null
                    Toast.makeText(this@ProviderFormActivity, result.message, Toast.LENGTH_SHORT).show()
                    openSubmittedScreen(
                        fullName = currentUser.fullName,
                        district = formatDistrictForUi(result.profile.district ?: district),
                    )
                }
                is ProviderSubmitResult.Error -> {
                    var focusedView: View? = null
                    result.fieldErrors["gender"]?.let {
                        binding.tvGenderError.text = it
                        binding.tvGenderError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.layoutGenderRow
                    }
                    result.fieldErrors["district"]?.let {
                        binding.boxDistrict.setBackgroundResource(R.drawable.bg_input_soft_error)
                        binding.tvDistrictError.text = it
                        binding.tvDistrictError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.boxDistrict
                    }
                    result.fieldErrors["village"]?.let {
                        binding.etVillage.setBackgroundResource(R.drawable.bg_input_soft_error)
                        binding.tvVillageError.text = it
                        binding.tvVillageError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.etVillage
                    }
                    result.fieldErrors["address"]?.let {
                        binding.etAddress.setBackgroundResource(R.drawable.bg_input_soft_error)
                        binding.tvAddressError.text = it
                        binding.tvAddressError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.etAddress
                    }
                    result.fieldErrors["ktp_photo"]?.let {
                        binding.boxKtpUpload.setBackgroundResource(R.drawable.bg_dashed_box_error)
                        binding.tvKtpError.text = it
                        binding.tvKtpError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.boxKtpUpload
                    }
                    result.fieldErrors["terms_accepted"]?.let {
                        binding.tvTermsError.text = it
                        binding.tvTermsError.visibility = View.VISIBLE
                        focusedView = focusedView ?: binding.cardTerms
                    }

                    if (focusedView != null) {
                        scrollToView(focusedView!!)
                    }
                    Toast.makeText(this@ProviderFormActivity, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setSubmitting(loading: Boolean) {
        isSubmitting = loading
        binding.btnSubmit.isEnabled = !loading
        binding.btnSubmit.text = getString(
            if (loading) R.string.provider_submit_loading else R.string.provider_submit_button,
        )
        binding.etVillage.isEnabled = !loading
        binding.etAddress.isEnabled = !loading
        binding.etExperience.isEnabled = !loading
        binding.cbTerms.isEnabled = !loading
    }

    private fun formatDistrictForUi(rawDistrict: String?): String {
        val cleaned = rawDistrict?.trim()?.takeIf { it.isNotEmpty() }
            ?: return getString(R.string.provider_district_bengkalis)
        return if (cleaned.startsWith("Kec.", ignoreCase = true)) cleaned else "Kec. $cleaned"
    }

    private fun openSubmittedScreen(fullName: String, district: String) {
        val intent = Intent(this, ProviderSubmittedActivity::class.java).apply {
            putExtra(ProviderSubmittedActivity.EXTRA_FULL_NAME, fullName)
            putExtra(ProviderSubmittedActivity.EXTRA_DISTRICT, district)
        }
        startActivity(intent)
        finish()
    }

    private fun scrollToView(target: View) {
        binding.scrollForm.post {
            binding.scrollForm.smoothScrollTo(0, target.top)
        }
    }

    private fun resolveDisplayName(uri: Uri): String? {
        return runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (nameIdx >= 0) cursor.getString(nameIdx) else null
                    } else {
                        null
                    }
                }
        }.getOrNull()
    }

    companion object {
        const val EXTRA_ALLOW_RESUBMIT = "extra_allow_resubmit"
        private const val GENDER_MALE = "male"
        private const val GENDER_FEMALE = "female"
    }
}
