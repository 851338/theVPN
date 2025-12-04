package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language_start_new

import android.view.View
import android.view.ViewGroup
import com.vpn.unlimitedvpn.proxy.R
import com.vpn.unlimitedvpn.proxy.base.BaseAdapter
import com.vpn.unlimitedvpn.proxy.base.BaseViewHolder
import com.vpn.unlimitedvpn.proxy.databinding.ItemLanguageNewBinding
import com.vpn.unlimitedvpn.proxy.domain.model.LanguageParentModel
import com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language_start_new.LanguageStartNewAdapter.LanguageStartNewVH
import com.vpn.unlimitedvpn.proxy.widget.gone
import com.vpn.unlimitedvpn.proxy.widget.layoutInflate
import com.vpn.unlimitedvpn.proxy.widget.tap
import com.vpn.unlimitedvpn.proxy.widget.visible

class LanguageStartNewAdapter(
    private val onSelectLanguage: (String, String) -> Unit,
    private val onExpand: (LanguageParentModel) -> Unit,
): BaseAdapter<LanguageParentModel, LanguageStartNewVH>() {

    override fun createViewHolder(
        viewType: Int,
        parent: ViewGroup,
    ): LanguageStartNewVH = LanguageStartNewVH(ItemLanguageNewBinding.inflate(parent.layoutInflate(), parent, false))

    override fun layoutResource(position: Int): Int = R.layout.item_language_new

    override fun areItemsTheSame(
        oldItem: LanguageParentModel,
        newItem: LanguageParentModel,
    ): Boolean = oldItem.languageName == newItem.languageName

    override fun areContentsTheSame(
        oldItem: LanguageParentModel,
        newItem: LanguageParentModel,
    ): Boolean = oldItem == newItem

    inner class LanguageStartNewVH(binding: ItemLanguageNewBinding): BaseViewHolder<LanguageParentModel, ItemLanguageNewBinding>(binding = binding) {
        override fun bindData(data: LanguageParentModel) {
            super.bindData(data)
            binding.apply {
                if (data.isExpand) {
                    binding.recyclerView.visibility = View.VISIBLE
                    binding.imgDropdown.setImageResource(R.drawable.ic_arrow_down)
                    binding.rlLayoutParent.setBackgroundResource(R.drawable.bg_item_language_select)
                } else {
                    binding.recyclerView.visibility = View.GONE
                    binding.imgDropdown.setImageResource(R.drawable.ic_arrow_right)
                    binding.rlLayoutParent.setBackgroundResource(R.drawable.bg_item_language)
                }

                binding.recyclerView.adapter = LanguageSubAdapter {
                    onSelectLanguage(it.languageName, it.isoLanguage)
                }.apply { submitList(data.listLanguageSubModel) }

                binding.rbLanguage.isChecked = data.isCheck
                binding.rbLanguage.tap {
                    onSelectLanguage(data.languageName, data.isoLanguage)
                }

                binding.imgAvatar.setImageResource(data.image)
                binding.tvTitle.text = data.languageName

                if (data.listLanguageSubModel.isEmpty()) {
                    binding.imgDropdown.gone()
                    binding.rbLanguage.visible()
                } else {
                    binding.imgDropdown.visible()
                    binding.rbLanguage.gone()
                }
            }
        }

        override fun onItemClickListener(data: LanguageParentModel) {
            super.onItemClickListener(data)
            if (data.listLanguageSubModel.isEmpty()) {
                onSelectLanguage(data.languageName, data.isoLanguage)
            } else {
                onExpand(data)
            }
        }
    }
}