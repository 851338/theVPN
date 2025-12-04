package de.blinkt.openvpn;

import android.content.Context;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;

import java.io.IOException;
import java.io.StringReader;

import de.blinkt.openvpn.core.ConfigParser;
import de.blinkt.openvpn.core.ProfileManager;
import de.blinkt.openvpn.core.VPNLaunchHelper;

public class OpenVpnApi {

    private static final String  TAG = "OpenVpnApi";
    public static void startVpn(Context context, String inlineConfig, String sCountry, String userName, String pw) throws RemoteException {
        if (TextUtils.isEmpty(inlineConfig)) {
            throw new RemoteException("config is empty");
        } else {
            startVpnInternal(context, inlineConfig, sCountry, userName, pw);
        }
    }

    static void startVpnInternal(Context context, String inlineConfig, String sCountry, String userName, String pw) throws RemoteException {
        ConfigParser cp = new ConfigParser();
        try {
            // Parse
            cp.parseConfig(new StringReader(inlineConfig));
            VpnProfile vp = cp.convertProfile();

            Log.d(TAG, "startVpnInternal: Parsed profile OK. name=" + sCountry
                    + " proto=" + vp.mUseUdp + " mIPv4Address=" + vp.mIPv4Address+ " mIPv6Address=" + vp.mIPv6Address + " mServerPort=" + vp.mServerPort);

            vp.mName = sCountry;

            int check = vp.checkProfile(context);
            if (check != R.string.no_error_found) {
                String msg = context.getString(check);
                Log.e(TAG, "startVpnInternal: checkProfile failed: " + msg);
                throw new RemoteException(msg);
            }

            vp.mProfileCreator = context.getPackageName();
            vp.mUsername = userName;
            vp.mPassword = pw;

            ProfileManager.setTemporaryProfile(context, vp);
            VPNLaunchHelper.startOpenVpn(vp, context);

        } catch (IOException | ConfigParser.ConfigParseError e) {
            Log.e(TAG, "startVpnInternal: parse error: " + e.getMessage(), e);
            throw new RemoteException(e.getMessage());
        }
    }
}
