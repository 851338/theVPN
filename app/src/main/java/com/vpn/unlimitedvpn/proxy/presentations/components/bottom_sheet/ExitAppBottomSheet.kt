package com.vpn.unlimitedvpn.proxy.presentations.components.bottom_sheet

import com.vpn.unlimitedvpn.proxy.base.BaseBottomSheetDialog
import com.vpn.unlimitedvpn.proxy.databinding.BottomSheetExitAppBinding
import com.vpn.unlimitedvpn.proxy.widget.tap

class ExitAppBottomSheet(
    private val onExit: () -> Unit
): BaseBottomSheetDialog<BottomSheetExitAppBinding>(BottomSheetExitAppBinding::inflate) {
    override fun setupView() {
        binding.tvCancel.tap {
            dismiss()
        }
        binding.tvExit.tap {
            onExit()
        }
    }

    override fun initData() {

    }

    override fun dataCollect() {

    }
}