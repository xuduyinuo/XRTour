package com.xrtour.recommendation;

import com.xrtour.vo.DistanceTipVO;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class DistanceCalculator {
    private static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceCalculator() {
    }

    public static DistanceTipVO between(Long fromResourceId,
                                        String fromLongitude,
                                        String fromLatitude,
                                        Long toResourceId,
                                        String toLongitude,
                                        String toLatitude) {
        DistanceTipVO tip = new DistanceTipVO();
        tip.setFromResourceId(fromResourceId);
        tip.setToResourceId(toResourceId);
        Double distance = distanceKm(fromLongitude, fromLatitude, toLongitude, toLatitude);
        tip.setDistanceKm(distance);
        tip.setLevel(levelForKm(distance));
        tip.setTip(textForLevel(tip.getLevel()));
        return tip;
    }

    public static Double distanceKm(String fromLongitude, String fromLatitude, String toLongitude, String toLatitude) {
        try {
            if (!StringUtils.hasText(fromLongitude) || !StringUtils.hasText(fromLatitude)
                    || !StringUtils.hasText(toLongitude) || !StringUtils.hasText(toLatitude)) {
                return null;
            }
            double lon1 = Math.toRadians(Double.parseDouble(fromLongitude));
            double lat1 = Math.toRadians(Double.parseDouble(fromLatitude));
            double lon2 = Math.toRadians(Double.parseDouble(toLongitude));
            double lat2 = Math.toRadians(Double.parseDouble(toLatitude));
            double latDelta = lat2 - lat1;
            double lonDelta = lon2 - lon1;
            double a = Math.pow(Math.sin(latDelta / 2), 2)
                    + Math.cos(lat1) * Math.cos(lat2) * Math.pow(Math.sin(lonDelta / 2), 2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
            return BigDecimal.valueOf(EARTH_RADIUS_KM * c).setScale(1, RoundingMode.HALF_UP).doubleValue();
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    public static String levelForKm(Double distanceKm) {
        if (distanceKm == null) {
            return "未知";
        }
        if (distanceKm <= 3) {
            return "较近";
        }
        if (distanceKm <= 10) {
            return "适中";
        }
        return "较远";
    }

    public static String textForLevel(String level) {
        return switch (level) {
            case "较近" -> "较近，适合连续游览";
            case "适中" -> "适中，建议预留交通时间";
            case "较远" -> "较远，建议自驾或团队交通";
            default -> "距离信息暂不可用";
        };
    }
}
