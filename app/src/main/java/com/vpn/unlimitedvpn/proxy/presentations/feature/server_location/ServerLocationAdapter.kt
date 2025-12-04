package com.vpn.unlimitedvpn.proxy.presentations.feature.server_location

import android.view.ViewGroup
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseAdapter
import com.vpn.unlimitedvpn.proxy.base.BaseViewHolder
import com.vpn.unlimitedvpn.proxy.databinding.ItemServerLocationBinding
import com.vpn.unlimitedvpn.proxy.domain.model.GroupVpnGateServer
import com.vpn.unlimitedvpn.proxy.domain.model.VpnGateServerDomain
import com.vpn.unlimitedvpn.proxy.presentations.feature.server_location.ServerLocationAdapter.ServerLocationViewHolder
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.layoutInflate
import com.vpn.unlimitedvpn.proxy.widget.loadImage
import com.vpn.unlimitedvpn.proxy.widget.visible

class ServerLocationAdapter(
    private val onClickExpand: (GroupVpnGateServer) -> Unit,
    private val onClickServer: (VpnGateServerDomain) -> Unit,
): BaseAdapter<GroupVpnGateServer, ServerLocationViewHolder>() {
    override fun createViewHolder(
        viewType: Int,
        parent: ViewGroup,
    ): ServerLocationViewHolder = ServerLocationViewHolder(ItemServerLocationBinding.inflate(parent.layoutInflate(), parent, false))

    override fun layoutResource(position: Int): Int = 0

    override fun areItemsTheSame(
        oldItem: GroupVpnGateServer,
        newItem: GroupVpnGateServer,
    ): Boolean = oldItem.hostName == newItem.hostName

    override fun areContentsTheSame(
        oldItem: GroupVpnGateServer,
        newItem: GroupVpnGateServer,
    ): Boolean = oldItem == newItem

    inner class ServerLocationViewHolder(binding: ItemServerLocationBinding): BaseViewHolder<GroupVpnGateServer, ItemServerLocationBinding>(binding) {
        override fun bindData(data: GroupVpnGateServer) {
            super.bindData(data)
            binding.apply {
                loadImage(ivFlag, data.flagUrl)
                tvName.text = data.hostName
                ivSelect.setImageResource(if (data.isSelected) R.drawable.rd_location_select else R.drawable.rd_location)

                if (data.isExpand) {
                    ivExpand.rotation = 0f
                    rvListServer.visible()
                    rvListServer.adapter = SubLocationAdapter {
                        onClickServer(it)
                    }.apply {
                        submitList(data.listVpnGateServer)
                    }
                } else {
                    ivExpand.rotation = 180f
                    rvListServer.gone()
                    rvListServer.adapter = null
                }
            }
        }

        override fun onItemClickListener(data: GroupVpnGateServer) {
            super.onItemClickListener(data)
            onClickExpand(data)
        }
    }
}