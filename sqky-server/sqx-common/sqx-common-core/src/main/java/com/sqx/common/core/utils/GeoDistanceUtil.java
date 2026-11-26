package com.sqx.common.core.utils;

/**
 * 地理距离计算（Haversine 球面距离）
 */
public final class GeoDistanceUtil {

    private static final double EARTH_RADIUS_M = 6371000.0;

    private GeoDistanceUtil() {
    }

    /**
     * 计算两点间距离（米，四舍五入）
     */
    public static long distanceMeters(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return Math.round(EARTH_RADIUS_M * c);
    }

    /**
     * 格式化距离文案
     */
    public static String formatDistance(long meters) {
        if (meters < 1000) {
            return meters + "米";
        }
        return String.format("%.1f公里", meters / 1000.0);
    }

    public static boolean isValidCoordinate(Double lat, Double lng) {
        return lat != null && lng != null
                && lat >= -90 && lat <= 90
                && lng >= -180 && lng <= 180;
    }
}
