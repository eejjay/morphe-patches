/*
 * Copyright 2026 Morphe.
 * Port of the YouTube Music cast route fix:
 * https://github.com/MorpheApp/morphe-patches/pull/3899
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import android.content.Context;
import android.media.MediaRoute2Info;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;
import app.morphe.extension.shared.patches.GmsCoreSupportPatch;
import app.morphe.extension.youtube.settings.Settings;

/**
 * Fixes for casting through a GmsCore with Cast support.
 */
@SuppressWarnings("unused")
public final class CastFixesPatch {

    /**
     * MediaRouter2 route ids start with the provider component.
     */
    private static final String PLAY_SERVICES_ROUTE_ID_PREFIX = "com.google.android.gms/";

    /**
     * Injection point, replaces {@link GmsCoreSupportPatch#hasCastControllerService(Context)}.
     * <p>
     * Skips initializing the Cast SDK when GmsCore has no Cast controller service, or when only
     * the Cast devices without ads should be listed. Without the Cast SDK the regular Cast devices
     * are not listed; the "(no ads)" devices do not use it.
     */
    public static boolean initializeCastSdk(Context context) {
        try {
            if (Settings.CAST_AD_FREE_CAST_MENU.get() && Settings.CAST_AD_FREE_ONLY.get()) {
                Logger.printDebug(() -> "Skipping Cast SDK initialization: only Cast devices without ads");
                return false;
            }
        } catch (Exception ex) {
            Logger.printException(() -> "initializeCastSdk failure", ex);
        }
        return GmsCoreSupportPatch.hasCastControllerService(context);
    }

    /**
     * Injection point.
     * <p>
     * On a device that also has the real Play services, its MediaRouter2 provider lists every
     * Cast device a second time. Those routes cannot be used by the patched app, so they are
     * removed from the app's media router.
     */
    @RequiresApi(Build.VERSION_CODES.R)
    public static List<MediaRoute2Info> filterRoutes(List<MediaRoute2Info> routes) {
        try {
            if (routes == null) return null;
            List<MediaRoute2Info> filtered = new ArrayList<>(routes.size());
            for (MediaRoute2Info route : routes) {
                if (route == null || !route.getId().startsWith(PLAY_SERVICES_ROUTE_ID_PREFIX)) {
                    filtered.add(route);
                }
            }
            return filtered;
        } catch (Exception ex) {
            Logger.printException(() -> "filterRoutes failure", ex);
            return routes;
        }
    }
}
