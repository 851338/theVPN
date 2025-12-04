package com.vpn.unlimitedvpn.proxy.presentations.components.dialogs

import com.vpn.unlimitedvpn.proxy.base.BaseDialogFragment
import com.vpn.unlimitedvpn.proxy.databinding.DialogRewardBinding
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.visible

class RewardDialog(
    private val isUseButtonRewardAll: Boolean = false,
    private val onWatchVideo: () -> Unit,
    private val onUnlockAll: () -> Unit
): BaseDialogFragment<DialogRewardBinding>(DialogRewardBinding::inflate) {
    override fun setupView() {
        binding.apply {
            if (isUseButtonRewardAll) {
                llUnlockAll.visible()
            } else {
                llUnlockAll.gone()
            }
            llWatchVideo.tap {
                dismiss()
                onWatchVideo()
            }
            llUnlockAll.tap {
                dismiss()
                onUnlockAll()
            }
        }
    }

    override fun initData() {
    }

    override fun dataCollect() {
    }
}