package com.vpn.unlimitedvpn.proxy.firebase.ads

object RemoteName {
    const val BANNER_SPLASH = "banner_splash"
    const val INTER_SPLASH = "inter_splash"
    const val NATIVE_LANG = "native_language"
    const val NATIVE_LANG_2 = "native_language_2"
    const val NATIVE_INTRO = "native_intro"
    const val NATIVE_INTRO_2 = "native_intro_2"
    const val INTER_INTRO = "inter_intro"
    const val NATIVE_INTRO_FULL = "native_intro_full"
    const val NATIVE_INTRO_FULL_2 = "native_intro_full_2"
    const val NATIVE_INTRO_FULL1 = "native_intro_full1"
    const val NATIVE_INTRO_FULL1_2 = "native_intro_full1_2"
    const val NATIVE_PERMISSION = "native_per"
    const val NATIVE_WB = "native_wb"
    const val NATIVE_ALL = "native_all"
    const val NATIVE_CLICK = "native_click"
    const val INTER_ALL = "inter_all"
    const val RESUME_WB = "resume_wb"
    const val BANNER_SETTING = "banner_setting"

    const val REWARDED_SERVER = "rewarded_server"
    const val REWARDED_DISCONNECT = "rewarded_disconnect"
    const val REWARDED_ALL = "rewarded_all"

    const val INTERVAL_RELOAD_NATIVE  = "interval_reload_native"
    const val INTERVAL_INTER_ALL = "interval_inter_all"
    const val COLLAPSE_RELOAD_INTERVAL = "collapse_reload_interval"

    val TURN_OFF_CONFIGS = mutableListOf(
        BANNER_SPLASH,
        NATIVE_INTRO,
        INTER_INTRO,
        NATIVE_INTRO_2,
        NATIVE_INTRO_FULL,
        NATIVE_INTRO_FULL_2,
        NATIVE_INTRO_FULL1,
        NATIVE_INTRO_FULL,
        NATIVE_INTRO_FULL1_2,
        NATIVE_LANG,
        NATIVE_LANG_2,
        NATIVE_ALL,
        RESUME_WB,
        INTER_ALL,
        NATIVE_PERMISSION,
        NATIVE_WB,
        NATIVE_CLICK,
        REWARDED_SERVER,
        REWARDED_DISCONNECT,
        REWARDED_ALL,
    )
}