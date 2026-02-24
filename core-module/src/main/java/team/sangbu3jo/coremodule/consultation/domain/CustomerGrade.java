package team.sangbu3jo.coremodule.consultation.domain;

/**
 * 고객 등급. DB customers.grade (한글 값 저장 시 CustomerGradeConverter 사용)
 */
public enum CustomerGrade {
    NORMAL,    // 일반
    SILVER,   // 실버
    GOLD,     // 골드
    DIAMOND,  // 다이아몬드
    VIP,      // VIP
    VVIP      // VVIP
}
