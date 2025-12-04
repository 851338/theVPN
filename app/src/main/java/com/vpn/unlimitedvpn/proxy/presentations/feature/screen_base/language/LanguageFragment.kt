package com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language

import androidx.fragment.app.viewModels
import com.vpn.unlimitedvpn.proxy.base.BaseFragment
import com.vpn.unlimitedvpn.proxy.databinding.FragmentLanguageBinding
import com.vpn.unlimitedvpn.proxy.presentations.feature.container.ContainerActivity
import com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language_start_new.LanguageStartNewAdapter
import com.vpn.unlimitedvpn.proxy.presentations.feature.screen_base.language_start_new.LanguageStartNewViewModel
import com.vpn.unlimitedvpn.proxy.utils.SystemUtils
import com.vpn.unlimitedvpn.proxy.widget.finishAffinity
import com.vpn.unlimitedvpn.proxy.widget.launchActivity
import com.vpn.unlimitedvpn.proxy.widget.launchAndRepeatWhenStarted
import com.vpn.unlimitedvpn.proxy.widget.tap
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LanguageFragment : BaseFragment<FragmentLanguageBinding>(FragmentLanguageBinding::inflate) {
    private lateinit var adapter: LanguageStartNewAdapter
    private val viewModel : LanguageStartNewViewModel by viewModels()

    override fun initData() {
        viewModel.initLanguagesSetting()
    }

    override fun setupView() {
        adapter = LanguageStartNewAdapter(
            onSelectLanguage = { languageName, languageCode ->
                SystemUtils.saveLocale(requireContext(), languageCode)
                SystemUtils.setPreLanguageName(requireContext(), languageName)
                launchActivity(ContainerActivity::class.java)
                finishAffinity()
            },
            onExpand = {
                viewModel.handleExpand(it)
            }
        )

        binding.recyclerView.adapter = adapter
        binding.ivBack.tap {
            popBackStack()
        }
    }

    override fun dataCollect() {
        launchAndRepeatWhenStarted( {
            viewModel.uiStateStore.collectLatest {
                adapter.submitList(it.listLanguage)
            }
        } )
    }
}