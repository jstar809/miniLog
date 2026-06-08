package com.asdf.minilog.dto;

import lombok.Builder;
import lombok.Data;
import lombok.NonNull;

@Builder
@Data
public class AuthencationResponceDto {

    @NonNull String jwt;
}
