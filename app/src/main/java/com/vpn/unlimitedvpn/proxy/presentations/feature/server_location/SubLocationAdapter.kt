package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import android.annotation.SuppressLint
import android.view.ViewGroup
import androidx.core.view.isGone
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseAdapter
import com.vpn.unlimitedvpn.proxy.base.BaseViewHolder
import com.vpn.unlimitedvpn.proxy.databinding.ItemSubServerLocationBinding
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.SubLocationAdapter.SubLocationViewHolder
import com.vpn.unlimitedvpn.proxy.widget.layoutInflate
import com.vpn.unlimitedvpn.proxy.widget.loadImage

class SubLocationAdapter(
    private val onClickServer: (VpnGateServerDomain) -> Unit,
): BaseAdapter<VpnGateServerDomain,SubLocationViewHolder>() {
    override fun createViewHolder(
        viewType: Int,
        parent: ViewGroup,
    ): SubLocationViewHolder = SubLocationViewHolder(ItemSubServerLocationBinding.inflate(parent.layoutInflate(), parent, false))

    override fun layoutResource(position: Int): Int = 0

    override fun areItemsTheSame(
        oldItem: VpnGateServerDomain,
        newItem: VpnGateServerDomain,
    ): Boolean = oldItem.ip == newItem.ip

    override fun areContentsTheSame(
        oldItem: VpnGateServerDomain,
        newItem: VpnGateServerDomain,
    ): Boolean = oldItem == newItem

    inner class SubLocationViewHolder(binding: ItemSubServerLocationBinding): BaseViewHolder<VpnGateServerDomain, ItemSubServerLocationBinding>(binding) {
        @SuppressLint("SetTextI18n")
        override fun bindData(data: VpnGateServerDomain) {
            super.bindData(data)
            binding.apply {
                loadImage(ivFlag, data.flagUrl)
                ivReward.isGone = data.isViewedReward
                tvName.text = data.countryLong
                tvIpAndPing.text = "${data.ip} - ${data.ping}ms"
                ivSelect.setImageResource(if (data.isSelected) R.drawable.rd_location_select else R.drawable.rd_location)
            }
        }

        override fun onItemClickListener(data: VpnGateServerDomain) {
            super.onItemClickListener(data)
            onClickServer(data)
        }
    }
}