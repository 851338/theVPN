package com.vpn.unlimitedvpn.proxy.presentations.components.dialogs

import android.content.Context
import android.view.LayoutInflater
import com.vpn.unlimitedvpn.proxy.base.BaseDialog
import com.vpn.unlimitedvpn.proxy.databinding.DialogLoadingBinding

class LoadingDialog(context: Context) : BaseDialog<DialogLoadingBinding>(context, false) {
    override fun initView() {

    }

    override fun initClickListener() {

    }

    override fun setViewBinding(
        inflater: LayoutInflater,
    ): DialogLoadingBinding {
        return DialogLoadingBinding.inflate(inflater)
    }
}