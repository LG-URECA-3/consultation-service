package team.sangbu3jo.apimodule.consultation.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class WaitingQueueRemoveResponseDto {

    private Long consultationId;
    private boolean removed;
    private long waitingCount;
}