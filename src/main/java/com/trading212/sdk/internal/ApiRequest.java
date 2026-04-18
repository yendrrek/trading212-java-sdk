package com.trading212.sdk.internal;

import java.util.Map;

record ApiRequest(String method, String path, Map<String, String> queryParams, Object body) {}
