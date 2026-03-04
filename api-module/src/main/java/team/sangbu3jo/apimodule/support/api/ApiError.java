package team.sangbu3jo.apimodule.support.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Map;

@Getter
@AllArgsConstructor
public class ApiError {
  
    private String code;
    private String message;
    private Map<String, Object> details;
}