package com.authservice.util;

import java.time.LocalDateTime;

public record OtpEntry(String mobile,String otp, LocalDateTime expiry) {
}
