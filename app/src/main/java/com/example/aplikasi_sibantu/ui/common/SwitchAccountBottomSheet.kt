package com.example.aplikasi_sibantu.ui.common

import android.app.Dialog
import android.content.DialogInterface
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusRepositoryProvider
import com.example.aplikasi_sibantu.data.provider.ServerProviderStatusResult
import com.example.aplikasi_sibantu.databinding.BottomSheetSwitchAccountBinding
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import kotlinx.coroutines.launch

/**
 * BottomSheetDialogFragment satu pintu yang dipakai ulang untuk konfirmasi perpindahan mode:
 * - [Direction.TO_USER]: Mode Penyedia -> Mode Pengguna (sesuai docs/desain/20_konfirmasi_beralih.png)
 * - [Direction.TO_PROVIDER]: Mode Pengguna -> Mode Penyedia (arah dibalik + verifikasi live ke API)
 *
 * Latar belakang digelapkan pada semua versi Android dan diburamkan khusus Android 12+ (API 31+).
 * Batal, tombol kembali, dan tarik ke bawah menutup sheet dan selalu menghapus blur.
 */
class SwitchAccountBottomSheet : BottomSheetDialogFragment() {

    enum class Direction {
        TO_USER,
        TO_PROVIDER,
    }

    private var _binding: BottomSheetSwitchAccountBinding? = null
    private val binding get() = _binding!!

    private var direction: Direction = Direction.TO_USER
    private var isProcessingConfirm = false
    private var lastClickElapsedMs = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val rawDirection = arguments?.getString(ARG_DIRECTION)
        direction = runCatching { Direction.valueOf(rawDirection.orEmpty()) }
            .getOrDefault(Direction.TO_USER)
        isCancelable = true
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState) as BottomSheetDialog
        dialog.window?.setDimAmount(BACKDROP_DIM_AMOUNT)
        dialog.setOnShowListener {
            val bottomSheet = dialog.findViewById<View>(
                com.google.android.material.R.id.design_bottom_sheet,
            )
            bottomSheet?.setBackgroundColor(Color.TRANSPARENT)
            if (bottomSheet != null) {
                val behavior = BottomSheetBehavior.from(bottomSheet)
                behavior.state = BottomSheetBehavior.STATE_EXPANDED
                behavior.skipCollapsed = true
                behavior.isHideable = true
            }
        }
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = BottomSheetSwitchAccountBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        applyBackdropBlur()
        bindDirectionUi()
        setupActions()
    }

    private fun bindDirectionUi() {
        val primaryDeepTint = ColorStateList.valueOf(
            ContextCompat.getColor(requireContext(), R.color.sibantu_primary_deep),
        )

        when (direction) {
            Direction.TO_USER -> {
                binding.tvSwitchTitle.text = getString(R.string.provider_switch_title)
                binding.tvSwitchDesc.text = getString(R.string.provider_switch_desc)

                binding.ivCurrentRoleIcon.setImageResource(R.drawable.ic_storefront)
                binding.ivCurrentRoleIcon.imageTintList = null
                binding.tvCurrentRoleName.text = getString(R.string.provider_switch_current_role)

                binding.tvTargetRoleName.text = getString(R.string.provider_switch_target_role)
                binding.ivTargetRoleIcon.setImageResource(R.drawable.ic_person)
                binding.ivTargetRoleIcon.imageTintList = primaryDeepTint

                binding.btnConfirmSwitch.text = getString(R.string.provider_switch_confirm)
                binding.btnConfirmSwitch.contentDescription = getString(R.string.provider_switch_confirm)
            }
            Direction.TO_PROVIDER -> {
                binding.tvSwitchTitle.text = getString(R.string.seeker_switch_sheet_title)
                binding.tvSwitchDesc.text = getString(R.string.seeker_switch_sheet_desc)

                binding.ivCurrentRoleIcon.setImageResource(R.drawable.ic_person)
                binding.ivCurrentRoleIcon.imageTintList = primaryDeepTint
                binding.tvCurrentRoleName.text = getString(R.string.provider_switch_target_role)

                binding.tvTargetRoleName.text = getString(R.string.provider_switch_current_role)
                binding.ivTargetRoleIcon.setImageResource(R.drawable.ic_storefront)
                binding.ivTargetRoleIcon.imageTintList = null

                binding.btnConfirmSwitch.text = getString(R.string.seeker_switch_sheet_confirm)
                binding.btnConfirmSwitch.contentDescription =
                    getString(R.string.seeker_switch_sheet_confirm)
            }
        }
        binding.btnCancelSwitch.contentDescription = getString(R.string.provider_switch_cancel)
    }

    private fun setupActions() {
        binding.btnCancelSwitch.setOnClickListener {
            if (!isProcessingConfirm) {
                dismissAllowingStateLoss()
            }
        }

        binding.btnConfirmSwitch.setOnClickListener {
            val now = SystemClock.elapsedRealtime()
            if (isProcessingConfirm || now - lastClickElapsedMs < CLICK_DEBOUNCE_MS) {
                return@setOnClickListener
            }
            lastClickElapsedMs = now

            when (direction) {
                Direction.TO_USER -> {
                    isProcessingConfirm = true
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY_SWITCH,
                        bundleOf(
                            RESULT_DIRECTION to Direction.TO_USER.name,
                            RESULT_CONFIRMED to true,
                        ),
                    )
                    dismissAllowingStateLoss()
                }
                Direction.TO_PROVIDER -> verifyLiveStatusAndConfirmProviderSwitch()
            }
        }
    }

    /**
     * Aturan akses wajib: sebelum membuka Dashboard Penyedia, selalu verifikasi ulang status
     * langsung dari API (GET /api/provider/profile). Jika tidak Disetujui, batalkan perpindahan
     * dan tampilkan pesan status terbaru.
     */
    private fun verifyLiveStatusAndConfirmProviderSwitch() {
        isProcessingConfirm = true
        isCancelable = false
        binding.btnConfirmSwitch.isEnabled = false
        binding.btnCancelSwitch.isEnabled = false
        binding.btnConfirmSwitch.text = getString(R.string.seeker_switch_sheet_verifying)
        binding.layoutSwitchVerifying.visibility = View.VISIBLE

        val appContext = requireContext().applicationContext
        viewLifecycleOwner.lifecycleScope.launch {
            val result = ServerProviderStatusRepositoryProvider.get(appContext).fetchLiveStatus()
            isProcessingConfirm = false
            isCancelable = true
            if (_binding == null || !isAdded) return@launch

            binding.layoutSwitchVerifying.visibility = View.GONE
            binding.btnConfirmSwitch.isEnabled = true
            binding.btnCancelSwitch.isEnabled = true
            binding.btnConfirmSwitch.text = getString(R.string.seeker_switch_sheet_confirm)

            when (result) {
                is ServerProviderStatusResult.Approved -> {
                    parentFragmentManager.setFragmentResult(
                        REQUEST_KEY_SWITCH,
                        bundleOf(
                            RESULT_DIRECTION to Direction.TO_PROVIDER.name,
                            RESULT_CONFIRMED to true,
                        ),
                    )
                    dismissAllowingStateLoss()
                }
                is ServerProviderStatusResult.Pending -> {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.seeker_switch_denied_pending),
                        Toast.LENGTH_LONG,
                    ).show()
                    notifyStatusChangedAndDismiss()
                }
                is ServerProviderStatusResult.Rejected -> {
                    val reason = result.profile.rejectionReason?.trim().orEmpty()
                    val msg = if (reason.isNotEmpty()) {
                        getString(R.string.seeker_switch_denied_rejected_reason, reason)
                    } else {
                        getString(R.string.seeker_switch_denied_rejected)
                    }
                    Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show()
                    notifyStatusChangedAndDismiss()
                }
                ServerProviderStatusResult.NotRegistered -> {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.seeker_switch_denied_unregistered),
                        Toast.LENGTH_LONG,
                    ).show()
                    notifyStatusChangedAndDismiss()
                }
                is ServerProviderStatusResult.Unauthorized -> {
                    Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show()
                    notifyStatusChangedAndDismiss()
                }
                is ServerProviderStatusResult.Error -> {
                    Toast.makeText(
                        requireContext(),
                        getString(R.string.seeker_switch_denied_error, result.message),
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }
        }
    }

    private fun notifyStatusChangedAndDismiss() {
        parentFragmentManager.setFragmentResult(
            REQUEST_KEY_SWITCH,
            bundleOf(
                RESULT_DIRECTION to Direction.TO_PROVIDER.name,
                RESULT_CONFIRMED to false,
            ),
        )
        dismissAllowingStateLoss()
    }

    private fun applyBackdropBlur() {
        val decorView = activity?.window?.decorView
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && decorView != null) {
            decorView.setRenderEffect(
                RenderEffect.createBlurEffect(BLUR_RADIUS_PX, BLUR_RADIUS_PX, Shader.TileMode.CLAMP),
            )
        }
    }

    private fun clearBackdropBlur() {
        val decorView = activity?.window?.decorView
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && decorView != null) {
            decorView.setRenderEffect(null)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        clearBackdropBlur()
        super.onDismiss(dialog)
    }

    override fun onDestroyView() {
        clearBackdropBlur()
        super.onDestroyView()
        _binding = null
    }

    companion object {
        const val TAG = "SwitchAccountBottomSheet"
        const val REQUEST_KEY_SWITCH = "request_key_switch_account"
        const val RESULT_DIRECTION = "result_switch_direction"
        const val RESULT_CONFIRMED = "result_switch_confirmed"

        private const val ARG_DIRECTION = "arg_switch_direction"
        private const val BACKDROP_DIM_AMOUNT = 0.52f
        private const val BLUR_RADIUS_PX = 16f
        private const val CLICK_DEBOUNCE_MS = 600L

        fun newInstance(direction: Direction): SwitchAccountBottomSheet {
            return SwitchAccountBottomSheet().apply {
                arguments = bundleOf(ARG_DIRECTION to direction.name)
            }
        }
    }
}
