package com.trading212.sdk.internal;

import java.time.Duration;
import java.time.Instant;

record RateLimitInfo(int limit, int remaining, int used, Duration period, Instant resetAt) {}
