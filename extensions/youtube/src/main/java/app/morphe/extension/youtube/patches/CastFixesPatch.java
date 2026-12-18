/*
 * Copyright 2026 Morphe.
 * Port of the YouTube Music cast route fix:
 * https://github.com/MorpheApp/morphe-patches/pull/3899
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 */

package app.morphe.extension.youtube.patches;

import android.media.MediaRoute2Info;
import android.os.Build;

import androidx.annotation.RequiresApi;

import java.util.ArrayList;
import java.util.List;

import app.morphe.extension.shared.Logger;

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
