package com.trading212.sdk.internal;

import com.fasterxml.jackson.core.type.TypeReference;

public interface HttpExecutor {
  <T> ApiResponse<T> execute(ApiRequest request, TypeReference<T> responseType);
}
