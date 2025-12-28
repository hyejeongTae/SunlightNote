package com.sunlightnote.global.util;

/**
 * 위도/경도 좌표 간 거리 계산 유틸리티
 * Haversine 공식을 사용하여 두 지점 간의 대원 거리를 계산합니다.
 */
public class DistanceCalculator {

    private static final double EARTH_RADIUS_KM = 6371.0; // 지구 반지름 (km)

    /**
     * Haversine 공식으로 두 좌표 간 거리 계산
     * 
     * @param lat1 첫 번째 지점의 위도
     * @param lon1 첫 번째 지점의 경도
     * @param lat2 두 번째 지점의 위도
     * @param lon2 두 번째 지점의 경도
     * @return 두 지점 간의 거리 (킬로미터)
     */
    public static double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2) * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));

        return EARTH_RADIUS_KM * c;
    }

    /**
     * 거리가 지정된 범위 내에 있는지 확인
     * 
     * @param distanceKm 거리 (킬로미터)
     * @param minKm      최소 거리 (킬로미터)
     * @param maxKm      최대 거리 (킬로미터)
     * @return 범위 내에 있으면 true, 아니면 false
     */
    public static boolean isWithinRange(double distanceKm, double minKm, double maxKm) {
        return distanceKm >= minKm && distanceKm <= maxKm;
    }

    /**
     * 미터를 킬로미터로 변환
     * 
     * @param meters 미터 단위 거리
     * @return 킬로미터 단위 거리
     */
    public static double metersToKilometers(double meters) {
        return meters / 1000.0;
    }

    /**
     * 킬로미터를 미터로 변환
     * 
     * @param kilometers 킬로미터 단위 거리
     * @return 미터 단위 거리
     */
    public static double kilometersToMeters(double kilometers) {
        return kilometers * 1000.0;
    }

    /**
     * 문자열로 된 거리(m)를 킬로미터로 변환
     * Kakao API의 distance 필드는 문자열 형태로 제공됨
     * 
     * @param distanceStr 거리 문자열 (예: "1234")
     * @return 킬로미터 단위 거리, 파싱 실패 시 0.0
     */
    public static double parseDistanceStringToKm(String distanceStr) {
        try {
            double meters = Double.parseDouble(distanceStr);
            return metersToKilometers(meters);
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}
