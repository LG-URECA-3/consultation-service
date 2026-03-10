package team.sangbu3jo.adminmodule.consultation.controller;

import java.time.Instant;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;
import team.sangbu3jo.adminmodule.consultation.dto.AdminConsultationPageResponseDto;
import team.sangbu3jo.adminmodule.consultation.enums.ConsultationTabType;
import team.sangbu3jo.adminmodule.consultation.service.AdminConsultationQueryService;
import team.sangbu3jo.adminmodule.support.api.ApiResponse;

@RestController
@RequiredArgsConstructor
@RequestMapping("/admin/v1/consultations")
public class AdminConsultationController {

    private final AdminConsultationQueryService adminConsultationQueryService;

    @GetMapping
    public ApiResponse<AdminConsultationPageResponseDto> getConsultations(
            @RequestParam(name = "tab", defaultValue = "ALL") ConsultationTabType tab,
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(name = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size,
            @RequestHeader(name = "X-USER-ID", required = false) Long userId
    ) {
        Pageable pageable = PageRequest.of(page, size);

        return ApiResponse.ok(
                adminConsultationQueryService.search(tab, userId, keyword, startDate, endDate, pageable)
        );
    }
}