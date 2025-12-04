package com.vpn.unlimitedvpn.proxy.presentations.components.dialogs

import com.vpn.unlimitedvpn.proxy.base.BaseDialogFragment
import com.vpn.unlimitedvpn.proxy.databinding.DialogWarningPermissionBinding
import com.vpn.unlimitedvpn.proxy.widget.goToSetting
import com.vpn.unlimitedvpn.proxy.widget.tap

class WarningPermissionDialogFragment: BaseDialogFragment<DialogWarningPermissionBinding>(DialogWarningPermissionBinding::inflate) {
    override fun setupView() {
        binding.tvGoToSetting.tap {
           context?.goToSetting(requireActivity())
            dismiss()
        }
    }

    override fun initData() {
    }

    override fun dataCollect() {

    }
}