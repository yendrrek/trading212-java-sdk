package com.trading212.sdk.internal;

import java.util.List;
import java.util.Map;

record ApiResponse<T>(
    int statusCode, T body, RateLimitInfo rateLimitInfo, Map<String, List<String>> headers) {}
